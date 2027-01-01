package com.fnmusic.tv

import android.app.Application
import com.fnmusic.tv.car.CarAppSettings
import com.fnmusic.tv.car.CrashLogger
import com.fnmusic.tv.core.data.repository.SessionRepository
import com.fnmusic.tv.core.data.repository.MusicRepository
import com.fnmusic.tv.core.data.preferences.AppPreferences
import com.fnmusic.tv.core.model.playback.PlaybackQuality
import com.fnmusic.tv.core.playback.AudioDiskCache
import com.fnmusic.tv.core.playback.PlaybackController
import com.fnmusic.tv.core.data.local.LocalStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.fnmusic.tv.update.UpdateCoordinator

class TvMusicApplication : Application() {
    internal val container: AppContainer by lazy { AppContainer(this) }

    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(this)
        AudioDiskCache.configure(this, CarAppSettings.audioCacheBudgetBytes(this))
        container.startPlaybackRuntime()
    }
}

internal class AppContainer(private val application: Application) : AppUiDependencies {
    private val localStore = LocalStore(application)
    override val sessionRepository = SessionRepository(application)
    override val appPreferences = AppPreferences(application, localStore)
    override val musicRepository = MusicRepository(application, sessionRepository, appPreferences, localStore)
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    override val updateController: UpdateCoordinator = UpdateCoordinator(application, applicationScope)
    internal val updateCoordinator: UpdateCoordinator get() = updateController
    override val artworkBitmapCache = ArtworkBitmapCache(
        scope = applicationScope,
        loader = { coverId, variant ->
            musicRepository.artwork(coverId, variant)?.let { bytes ->
                decodeArtwork(bytes, variant.width ?: 1_200)
            }
        },
    )
    override val playbackController = PlaybackController(
        application,
        LocalPlaybackSessionStore(localStore),
        RepositoryPlaybackContentSource(musicRepository),
        onPlaybackQualityUnavailable = { rejectedQuality ->
            if (appPreferences.state.value.playbackQuality == rejectedQuality) {
                appPreferences.setPlaybackQuality(PlaybackQuality.Original)
            }
        },
    )
    override val nowPlayingPresenter = NowPlayingPresenter(
        playbackController,
        musicRepository,
        appPreferences,
        applicationScope,
    )
    private val coordinator = AuthenticatedAppCoordinator(
        application = application,
        sessionRepository = sessionRepository,
        musicRepository = musicRepository,
        appPreferences = appPreferences,
        playbackController = playbackController,
        artworkBitmapCache = artworkBitmapCache,
        nowPlayingPresenter = nowPlayingPresenter,
        applicationScope = applicationScope,
    )
    override val authenticatedActions: AuthenticatedAppActions = coordinator
    private var playbackRuntimeStarted = false

    fun startPlaybackRuntime() {
        if (!playbackRuntimeStarted) {
            playbackRuntimeStarted = true
            applicationScope.launch {
                appPreferences.state
                    .map { it.playbackQuality }
                    .distinctUntilChanged()
                    .collect(playbackController::setPlaybackQuality)
            }
        }
        coordinator.start()
    }

    suspend fun shutdownForExit() {
        updateCoordinator.shutdownForExit()
        coordinator.shutdownForExit()
    }
}
