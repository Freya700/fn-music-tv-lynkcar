package com.fnmusic.tv.core.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ShuffleOrder.DefaultShuffleOrder
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import java.io.File
import java.util.ArrayList

internal const val FORWARD_BUFFER_DURATION_MS = 50_000
internal const val BACK_BUFFER_DURATION_MS = 15_000
private const val LEGACY_AUDIO_CACHE_DIRECTORY = "media"
private const val TAG = "PlaybackService"
private const val MEDIA_SESSION_ID = "com.fnmusic.tv.lynkcar.playback"
private const val LIBRARY_ROOT_ID = "root"
private const val LIBRARY_ROOT_TITLE = "回声台"
private const val MAX_LIBRARY_CHILDREN = 100
private const val NOTIFICATION_CHANNEL_ID = "fn_playback_silent"

internal fun validatedShuffleIndices(
    canonicalIds: List<String>,
    requestedIds: List<String>,
): IntArray? {
    if (
        requestedIds.size != canonicalIds.size ||
        requestedIds.any(String::isBlank) ||
        canonicalIds.any(String::isBlank) ||
        requestedIds.distinct().size != requestedIds.size ||
        canonicalIds.distinct().size != canonicalIds.size ||
        requestedIds.toSet() != canonicalIds.toSet()
    ) {
        return null
    }
    val indexById = canonicalIds.withIndex().associate { (index, id) -> id to index }
    return requestedIds.map { id -> indexById.getValue(id) }.toIntArray()
}

@androidx.annotation.OptIn(UnstableApi::class)
internal fun createPlaybackLoadControl(): DefaultLoadControl = DefaultLoadControl.Builder()
    .setBufferDurationsMs(
        FORWARD_BUFFER_DURATION_MS,
        FORWARD_BUFFER_DURATION_MS,
        DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_MS,
        DefaultLoadControl.DEFAULT_BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
    )
    .setBackBuffer(BACK_BUFFER_DURATION_MS, false)
    .build()

@androidx.annotation.OptIn(UnstableApi::class)
internal fun createPlaybackRenderersFactory(context: Context): DefaultRenderersFactory =
    DefaultRenderersFactory(context)
        .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

@androidx.annotation.OptIn(UnstableApi::class)
internal fun createPlaybackHttpDataSourceFactory(): DefaultHttpDataSource.Factory =
    DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(false)
        .setUserAgent("FnMusicTV/0.1")

/**
 * 在 HTTP 数据源外再包一层磁盘缓存：播放过的歌曲写入 `cacheDir/audio_cache`，
 * 再次播放同一 URI 时直接读本地。缓存初始化失败时退回纯网络播放，不影响可用性。
 */
@androidx.annotation.OptIn(UnstableApi::class)
internal fun createPlaybackDataSourceFactory(
    context: Context,
    upstream: DataSource.Factory,
): DataSource.Factory {
    val cache = AudioDiskCache.open(context) ?: return upstream
    return CacheDataSource.Factory()
        .setCache(cache)
        .setUpstreamDataSourceFactory(upstream)
        .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
}

internal fun playbackRequestHeaders(token: String, accessCode: String?, relayMode: Boolean): Map<String, String> =
    buildMap {
        put("Authorization", token)
        if (relayMode) put("Cookie", "music-token=$token; mode=relay")
        if (!accessCode.isNullOrBlank()) {
            put("x-access-code", accessCode)
            put("x-access-source", "app")
        }
    }

internal fun deleteLegacyAudioCache(cacheDirectory: File): Boolean = runCatching {
    val canonicalCacheDirectory = cacheDirectory.canonicalFile
    val legacyCache = File(canonicalCacheDirectory, LEGACY_AUDIO_CACHE_DIRECTORY)
    if (!legacyCache.exists()) {
        legacyCache.delete()
        return@runCatching true
    }
    if (legacyCache.canonicalFile != legacyCache.absoluteFile) {
        return@runCatching legacyCache.delete()
    }
    legacyCache.deleteRecursively()
}.getOrDefault(false)

@androidx.annotation.OptIn(UnstableApi::class)
open class PlaybackService : MediaLibraryService() {
    private var player: ExoPlayer? = null
    private var mediaLibrarySession: MediaLibrarySession? = null

    override fun onCreate() {
        super.onCreate()
        configureSilentNotificationChannel()
        setMediaNotificationProvider(
            DefaultMediaNotificationProvider.Builder(this)
                .setChannelId(NOTIFICATION_CHANNEL_ID)
                .setChannelName(R.string.playback_channel_name)
                .build(),
        )
        if (!deleteLegacyAudioCache(cacheDir)) {
            Log.w(TAG, "Unable to delete legacy audio cache")
        }
        val audioAttributes = AudioAttributes.Builder()
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .setUsage(C.USAGE_MEDIA)
            .build()
        val httpFactory = createPlaybackHttpDataSourceFactory()
        val dataSourceFactory = createPlaybackDataSourceFactory(this, httpFactory)
        val exoPlayer = ExoPlayer.Builder(this, createPlaybackRenderersFactory(this))
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setLoadControl(createPlaybackLoadControl())
            .build().apply {
            setAudioAttributes(audioAttributes, true)
            setHandleAudioBecomingNoisy(true)
        }
        player = exoPlayer
        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            RoutingPlayer(exoPlayer),
            object : MediaLibrarySession.Callback {
                override fun onConnect(session: MediaSession, controller: MediaSession.ControllerInfo): MediaSession.ConnectionResult {
                    val available = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                        .add(PlaybackCommands.ConfigureAuthCommand)
                        .add(PlaybackCommands.ClearAuthCommand)
                        .add(PlaybackCommands.SetShuffleOrderCommand)
                        .build()
                    return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                        .setAvailableSessionCommands(available)
                        .build()
                }

                override fun onCustomCommand(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    customCommand: SessionCommand,
                    args: android.os.Bundle,
                ): ListenableFuture<SessionResult> {
                    if (customCommand.customAction == PlaybackCommands.ClearAuth) {
                        httpFactory.setDefaultRequestProperties(emptyMap())
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                    if (customCommand.customAction == PlaybackCommands.ConfigureAuth) {
                        val token = args.getString(PlaybackCommands.Token)
                        val namespace = args.getString(PlaybackCommands.CacheNamespace)
                        if (token.isNullOrBlank() || namespace.isNullOrBlank()) {
                            return Futures.immediateFuture(SessionResult(SessionError.ERROR_BAD_VALUE))
                        }
                        val relayMode = args.getBoolean(PlaybackCommands.RelayMode, false)
                        val accessCode = args.getString(PlaybackCommands.AccessCode)
                        val headers = playbackRequestHeaders(token, accessCode, relayMode)
                        httpFactory.setDefaultRequestProperties(headers)
                        return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                    }
                    if (customCommand.customAction == PlaybackCommands.SetShuffleOrder) {
                        val requested = args.getStringArrayList(PlaybackCommands.MediaIds).orEmpty()
                        val revision = args.getLong(PlaybackCommands.SnapshotRevision, -1L)
                        val canonical = List(exoPlayer.mediaItemCount) { index ->
                            exoPlayer.getMediaItemAt(index).mediaId
                        }
                        val order = validatedShuffleIndices(canonical, requested)
                        if (revision < 0L || order == null) {
                            return Futures.immediateFuture(SessionResult(SessionError.ERROR_BAD_VALUE))
                        }
                        exoPlayer.setShuffleOrder(DefaultShuffleOrder(order, revision))
                        val acknowledgement = android.os.Bundle().apply {
                            putLong(PlaybackCommands.SnapshotRevision, revision)
                            putStringArrayList(PlaybackCommands.MediaIds, ArrayList(requested))
                        }
                        return Futures.immediateFuture(
                            SessionResult(SessionResult.RESULT_SUCCESS, acknowledgement),
                        )
                    }
                    return Futures.immediateFuture(SessionResult(SessionError.ERROR_NOT_SUPPORTED))
                }

                override fun onGetLibraryRoot(
                    session: MediaLibrarySession,
                    controller: MediaSession.ControllerInfo,
                    params: LibraryParams?,
                ): ListenableFuture<LibraryResult<MediaItem>> {
                    val root = MediaItem.Builder()
                        .setMediaId(LIBRARY_ROOT_ID)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(LIBRARY_ROOT_TITLE)
                                .setIsBrowsable(true)
                                .setIsPlayable(false)
                                .build(),
                        )
                        .build()
                    return Futures.immediateFuture(LibraryResult.ofItem(root, params))
                }

                override fun onGetChildren(
                    session: MediaLibrarySession,
                    controller: MediaSession.ControllerInfo,
                    parentId: String,
                    page: Int,
                    pageSize: Int,
                    params: LibraryParams?,
                ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
                    if (parentId != LIBRARY_ROOT_ID || page < 0 || pageSize <= 0) {
                        return Futures.immediateFuture(LibraryResult.ofError(SessionError.ERROR_BAD_VALUE))
                    }
                    val count = exoPlayer.mediaItemCount.coerceAtMost(MAX_LIBRARY_CHILDREN)
                    val start = (page * pageSize).coerceIn(0, count)
                    val end = (start + pageSize).coerceAtMost(count)
                    val items = (start until end).map { index ->
                        val item = exoPlayer.getMediaItemAt(index)
                        item.buildUpon()
                            .setMediaMetadata(
                                item.mediaMetadata.buildUpon()
                                    .setIsBrowsable(false)
                                    .setIsPlayable(true)
                                    .build(),
                            )
                            .build()
                    }
                    return Futures.immediateFuture(LibraryResult.ofItemList(items, params))
                }
            },
        )
            .setId(MEDIA_SESSION_ID)
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = mediaLibrarySession

    /**
     * 车机开机静默播放时，系统媒体通知在桌面顶部弹出横幅很打扰。
     * 这里使用重要性最低的静默通知渠道，保留前台服务与 MediaStyle 通知（媒体卡片、方向盘控制仍可用），
     * 但不发声、不震动、不弹横幅。
     */
    private fun configureSilentNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(NOTIFICATION_CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            getString(R.string.playback_channel_name),
            NotificationManager.IMPORTANCE_MIN,
        ).apply {
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
            enableLights(false)
            lockscreenVisibility = Notification.VISIBILITY_SECRET
        }
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        mediaLibrarySession?.release()
        mediaLibrarySession = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
