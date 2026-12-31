package com.fnmusic.tv.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.Text
import com.fnmusic.tv.AuthenticatedAppDependencies
import com.fnmusic.tv.NowPlayingResourceState
import com.fnmusic.tv.core.data.repository.CurrentLyrics
import com.fnmusic.tv.core.lyrics.lyricText
import com.fnmusic.tv.core.model.AppError
import com.fnmusic.tv.core.model.AppException
import com.fnmusic.tv.core.model.Artist
import com.fnmusic.tv.core.model.CoverVariant
import com.fnmusic.tv.core.model.Track
import com.fnmusic.tv.core.playback.PlaybackUiState
import com.mocharealm.accompanist.lyrics.core.model.SyncedLyrics
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.yield

private val SearchInputTextStyle = TextStyle(
    fontSize = 17.sp,
    lineHeight = 22.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchArtistTitleTextStyle = TextStyle(
    fontSize = 16.sp,
    lineHeight = 21.sp,
    fontWeight = FontWeight.Bold,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchArtistMetaTextStyle = TextStyle(
    fontSize = 11.sp,
    lineHeight = 15.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchArtistActionTextStyle = TextStyle(
    fontSize = 12.sp,
    lineHeight = 16.sp,
    fontWeight = FontWeight.SemiBold,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchResultTitleTextStyle = TextStyle(
    fontSize = 14.sp,
    lineHeight = 18.sp,
    fontWeight = FontWeight.SemiBold,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchResultAlbumTextStyle = TextStyle(
    fontSize = 10.5.sp,
    lineHeight = 13.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchResultArtistTextStyle = TextStyle(
    fontSize = 12.sp,
    lineHeight = 16.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchResultBadgeTextStyle = TextStyle(
    fontSize = 9.sp,
    lineHeight = 11.sp,
    fontWeight = FontWeight.SemiBold,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

private val SearchResultDurationTextStyle = TextStyle(
    fontSize = 11.sp,
    lineHeight = 14.sp,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

internal fun nowPlayingStatusLabel(playback: PlaybackUiState): String = when {
    !playback.hasMedia -> "未在播放"
    playback.isPlaying -> "正在播放"
    else -> "已暂停"
}

private enum class BarGlyphKind {
    Sequence,
    Shuffle,
    SingleRepeat,
    Previous,
    Next,
    Play,
    Pause,
    Search,
}

@Composable
private fun BarGlyph(
    kind: BarGlyphKind,
    modifier: Modifier,
) {
    val color = LocalContentColor.current
    Canvas(modifier) {
        val stroke = 1.7.dp.toPx()
        fun line(startX: Float, startY: Float, endX: Float, endY: Float) {
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(size.width * startX, size.height * startY),
                end = androidx.compose.ui.geometry.Offset(size.width * endX, size.height * endY),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        fun arrow(tipX: Float, tipY: Float, direction: Int) {
            line(tipX - 0.17f * direction, tipY - 0.14f, tipX, tipY)
            line(tipX - 0.17f * direction, tipY + 0.14f, tipX, tipY)
        }
        fun filledTriangle(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) {
            val path = Path().apply {
                moveTo(size.width * x1, size.height * y1)
                lineTo(size.width * x2, size.height * y2)
                lineTo(size.width * x3, size.height * y3)
                close()
            }
            drawPath(path, color)
        }
        when (kind) {
            BarGlyphKind.Search -> {
                drawCircle(
                    color = color,
                    radius = size.minDimension * 0.27f,
                    center = androidx.compose.ui.geometry.Offset(size.width * 0.43f, size.height * 0.43f),
                    style = Stroke(width = stroke),
                )
                line(0.63f, 0.63f, 0.88f, 0.88f)
            }
            BarGlyphKind.Previous -> {
                line(0.30f, 0.30f, 0.30f, 0.70f)
                filledTriangle(0.74f, 0.28f, 0.74f, 0.72f, 0.38f, 0.50f)
            }
            BarGlyphKind.Next -> {
                line(0.70f, 0.30f, 0.70f, 0.70f)
                filledTriangle(0.26f, 0.28f, 0.26f, 0.72f, 0.62f, 0.50f)
            }
            BarGlyphKind.Play -> filledTriangle(0.34f, 0.25f, 0.34f, 0.75f, 0.78f, 0.50f)
            BarGlyphKind.Pause -> {
                line(0.39f, 0.28f, 0.39f, 0.72f)
                line(0.61f, 0.28f, 0.61f, 0.72f)
            }
            BarGlyphKind.Sequence -> {
                line(0.14f, 0.29f, 0.64f, 0.29f)
                line(0.14f, 0.50f, 0.84f, 0.50f)
                line(0.14f, 0.71f, 0.64f, 0.71f)
                line(0.71f, 0.50f, 0.89f, 0.50f)
                arrow(0.89f, 0.50f, 1)
            }
            BarGlyphKind.Shuffle -> {
                line(0.14f, 0.29f, 0.30f, 0.29f)
                line(0.30f, 0.29f, 0.71f, 0.71f)
                line(0.71f, 0.71f, 0.86f, 0.71f)
                arrow(0.88f, 0.71f, 1)
                line(0.14f, 0.71f, 0.30f, 0.71f)
                line(0.30f, 0.71f, 0.71f, 0.29f)
                line(0.71f, 0.29f, 0.86f, 0.29f)
                arrow(0.88f, 0.29f, 1)
            }
            BarGlyphKind.SingleRepeat -> {
                line(0.20f, 0.32f, 0.80f, 0.32f)
                line(0.80f, 0.32f, 0.66f, 0.19f)
                line(0.80f, 0.32f, 0.66f, 0.45f)
                line(0.80f, 0.68f, 0.20f, 0.68f)
                line(0.20f, 0.68f, 0.34f, 0.55f)
                line(0.20f, 0.68f, 0.34f, 0.81f)
                line(0.48f, 0.44f, 0.56f, 0.39f)
                line(0.56f, 0.39f, 0.56f, 0.61f)
            }
        }
    }
}

@Composable
private fun BarIconButton(
    glyph: BarGlyphKind,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
) {
    val shape = CircleShape
    val size = if (primary) 36.dp else 30.dp
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.06f),
        colors = ButtonDefaults.colors(
            containerColor = if (primary) FnColors.Text else Color.Transparent,
            contentColor = if (primary) FnColors.Background else FnColors.TextSecondary,
            focusedContainerColor = if (primary) FnColors.Text else FnColors.FocusFill,
            focusedContentColor = if (primary) FnColors.Background else FnColors.AccentText,
            pressedContainerColor = if (primary) FnColors.Text else FnColors.FocusFill,
            pressedContentColor = if (primary) FnColors.Background else FnColors.AccentText,
            disabledContainerColor = if (primary) FnColors.ControlStrong else Color.Transparent,
            disabledContentColor = FnColors.Muted,
        ),
        border = ButtonDefaults.border(
            border = Border(
                BorderStroke(
                    if (primary) 0.dp else 0.5.dp,
                    if (primary) Color.Transparent else FnColors.BarBorder,
                ),
                shape = shape,
            ),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        BarGlyph(glyph, Modifier.size(if (primary) 18.dp else 17.dp))
    }
}

@Composable
internal fun SearchEntryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    val shape = CircleShape
    Box(
        modifier = modifier
            .size(42.dp)
            .onFocusChanged { focused = it.isFocused }
            .clip(shape)
            .background(if (focused) FnColors.ControlStrong else FnColors.Capsule, shape)
            .border(
                if (focused) 1.2.dp else 0.5.dp,
                if (focused) FnColors.Coral else FnColors.CapsuleBorder,
                shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "搜索" },
        contentAlignment = Alignment.Center,
    ) {
        BarGlyph(BarGlyphKind.Search, Modifier.size(19.dp))
    }
}

@Composable
private fun BarCoverPlaceholder(
    label: String,
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(8.dp),
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
) {
    Box(
        modifier.background(FnColors.EmptyArt, shape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            color = FnColors.EmptyArtIcon,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun NowPlayingCover(
    container: AuthenticatedAppDependencies,
    playback: PlaybackUiState,
    modifier: Modifier,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(8.dp),
    fontSize: androidx.compose.ui.unit.TextUnit = 18.sp,
) {
    val coverId = playback.coverId
    if (playback.hasMedia && coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Compact,
            modifier = modifier,
            shape = shape,
            contentScale = ContentScale.Crop,
            placeholderContent = {
                BarCoverPlaceholder(
                    label = musicArtworkLabel(playback.title),
                    modifier = Modifier.fillMaxSize(),
                    shape = shape,
                    fontSize = fontSize,
                )
            },
        )
    } else {
        BarCoverPlaceholder(
            label = if (playback.hasMedia) musicArtworkLabel(playback.title) else "♪",
            modifier = modifier,
            shape = shape,
            fontSize = fontSize,
        )
    }
}

private fun musicArtworkLabel(title: String): String {
    val trimmed = title.trim()
    return if (trimmed.isEmpty() || trimmed.first().code < 128) "♪" else trimmed.first().toString()
}

// 车机版底栏高度：原 82dp 收窄约三分之一至 55dp（约原高度的 2/3）。
internal val NowPlayingBarHeight = 55.dp
internal val NowPlayingBarBottomMargin = 14.dp
internal val NowPlayingBarCoverSize = 40.dp

@Composable
internal fun NowPlayingBar(
    container: AuthenticatedAppDependencies,
    playback: PlaybackUiState,
    modifier: Modifier = Modifier,
    onOpenPlayer: () -> Unit,
) {
    val progress by container.playbackController.progress.collectAsStateWithLifecycle()
    val nowPlayingPresentation by container.nowPlayingPresenter.state.collectAsStateWithLifecycle()
    val presentation = projectPlayerPresentation(playback.nowPlayingIdentity, nowPlayingPresentation)
    val hasMedia = playback.hasMedia
    val statusLabel = nowPlayingStatusLabel(playback)
    val barShape = RoundedCornerShape(14.dp)
    val statusDotColor = if (hasMedia && playback.isPlaying) FnColors.Coral else FnColors.Muted

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(NowPlayingBarHeight)
            .clip(barShape)
            .background(FnColors.BarBackground)
            .border(0.75.dp, FnColors.BarBorder, barShape),
    ) {
        // 按整条底栏的 2:1 分区，三键等大并居中于可见右 1/3。
        // 间距在目标宽度下为 50dp，窄屏按可用宽度收缩。
        val rightAreaWidth = maxWidth / 3f
        val controlsGap = nowPlayingBarControlsGap(rightAreaWidth)
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(2f)
                    .fillMaxHeight()
                    .padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clickable(role = Role.Button, onClick = onOpenPlayer)
                        .semantics { contentDescription = "进入播放页" },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NowPlayingCover(
                        container = container,
                        playback = playback,
                        modifier = Modifier.size(NowPlayingBarCoverSize),
                        shape = RoundedCornerShape(8.dp),
                        fontSize = 22.sp,
                    )
                    Column(
                        Modifier.width(156.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(3.5.dp).background(statusDotColor, CircleShape))
                            Spacer(Modifier.width(3.5.dp))
                            Text(
                                statusLabel,
                                color = FnColors.Muted,
                                fontSize = 8.5.sp,
                                lineHeight = 10.sp,
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.height(1.dp))
                        Text(
                            if (hasMedia) playback.title.ifBlank { "正在播放" } else "选择歌曲开始播放",
                            fontSize = 13.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            if (hasMedia) playback.artist.ifBlank { "未知歌手" } else "从搜索或曲库开始",
                            color = FnColors.Muted,
                            fontSize = 10.5.sp,
                            lineHeight = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Box(Modifier.width(1.dp).height(38.dp).background(FnColors.Divider))
                BarLyrics(
                    lyrics = presentation.lyrics,
                    positionMs = progress.positionMs,
                    hasMedia = hasMedia,
                    modifier = Modifier.weight(1f),
                )
                Box(Modifier.width(1.dp).height(38.dp).background(FnColors.Divider))
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                horizontalArrangement = Arrangement.spacedBy(controlsGap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BarIconButton(
                    glyph = BarGlyphKind.Previous,
                    contentDescription = "上一首",
                    enabled = hasMedia && playback.canPrevious,
                    onClick = container.playbackController::previous,
                )
                BarIconButton(
                    glyph = if (playback.isPlaying) BarGlyphKind.Pause else BarGlyphKind.Play,
                    contentDescription = if (playback.isPlaying) "暂停" else "播放",
                    enabled = hasMedia,
                    primary = true,
                    onClick = container.playbackController::playPause,
                )
                BarIconButton(
                    glyph = BarGlyphKind.Next,
                    contentDescription = "下一首",
                    enabled = hasMedia && playback.canNext,
                    onClick = container.playbackController::next,
                )
            }
        }
    }
}

internal fun nowPlayingBarControlsGap(rightAreaWidth: Dp): Dp {
    val controlsWidth = 30.dp * 2 + 36.dp
    val minimumSideMargin = 12.dp
    val availableForGaps = rightAreaWidth - controlsWidth - minimumSideMargin * 2
    return (availableForGaps / 2f).coerceIn(0.dp, 50.dp)
}

private data class BarLyricLine(val startMs: Long, val text: String)

private fun syncedLyricLines(lyrics: SyncedLyrics): List<BarLyricLine> =
    lyrics.lines
        .mapNotNull { line ->
            val text = line.lyricText().trim()
            if (text.isEmpty()) null else BarLyricLine(
                startMs = line.start.toLong().coerceAtLeast(0L),
                text = text,
            )
        }
        .sortedBy(BarLyricLine::startMs)

@Composable
private fun BarLyrics(
    lyrics: NowPlayingResourceState<CurrentLyrics>,
    positionMs: Long,
    hasMedia: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier.fillMaxHeight().padding(start = 1.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (!hasMedia) {
            BarLyricPlaceholder("暂无歌词")
            return@Box
        }
        when (lyrics) {
            NowPlayingResourceState.Loading -> BarLyricPlaceholder("歌词加载中")
            is NowPlayingResourceState.RetryableFailure -> BarLyricPlaceholder("歌词暂时无法加载")
            NowPlayingResourceState.Absent -> BarLyricPlaceholder("暂无歌词")
            is NowPlayingResourceState.Ready -> {
                val synced = lyrics.value.syncedLyrics
                if (synced != null) {
                    val lines = remember(synced) { syncedLyricLines(synced) }
                    if (lines.isEmpty()) {
                        BarLyricPlaceholder("暂无歌词")
                    } else {
                        val activeIndex = lines.indexOfLast { it.startMs <= positionMs }.coerceAtLeast(0)
                        AnimatedContent(
                            targetState = activeIndex,
                            transitionSpec = {
                                (slideInVertically { it / 2 } + fadeIn()) togetherWith
                                    (slideOutVertically { -it / 2 } + fadeOut())
                            },
                            label = "now-playing-bar-lyrics",
                        ) { index ->
                            BarLyricCurrent(lines.getOrNull(index)?.text ?: lines.last().text)
                        }
                    }
                } else {
                    val staticLine = remember(lyrics.value.document.content) {
                        lyrics.value.document.content
                            .lineSequence()
                            .map(String::trim)
                            .firstOrNull(String::isNotEmpty)
                    }
                    if (staticLine == null) {
                        BarLyricPlaceholder("暂无歌词")
                    } else {
                        BarLyricCurrent(staticLine)
                    }
                }
            }
        }
    }
}

@Composable
private fun BarLyricCurrent(text: String) {
    Text(
        text,
        color = FnColors.AccentText,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun BarLyricPlaceholder(text: String) {
    Text(
        text,
        color = FnColors.TextSecondary,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

internal enum class SearchMatchField(val badge: String) {
    Title("歌名匹配"),
    Artist("歌手匹配"),
    Fallback("匹配"),
}

internal fun searchMatchField(track: Track, query: String): SearchMatchField {
    val value = query.trim()
    if (value.isEmpty()) return SearchMatchField.Fallback
    return when {
        track.title.contains(value, ignoreCase = true) -> SearchMatchField.Title
        track.artistName?.contains(value, ignoreCase = true) == true -> SearchMatchField.Artist
        else -> SearchMatchField.Fallback
    }
}

internal fun searchResultCountLabel(artistCount: Int, trackCount: Int): String {
    val parts = buildList {
        if (artistCount > 0) add("$artistCount 位歌手")
        if (trackCount > 0) add("$trackCount 首歌")
    }
    return if (parts.isEmpty()) "" else "找到 ${parts.joinToString(" · ")}"
}

internal fun searchArtistMeta(artist: Artist): String {
    val parts = buildList {
        artist.trackCount?.let { add("$it 首歌曲") }
        artist.albumCount?.takeIf { it > 0 }?.let { add("$it 张专辑") }
    }
    return parts.joinToString(" · ").ifEmpty { "全部音乐" }
}

@Composable
private fun highlightedSearchText(
    text: String,
    query: String,
): AnnotatedString {
    val value = query.trim()
    val index = if (value.isEmpty()) -1 else text.indexOf(value, ignoreCase = true)
    if (index < 0) return AnnotatedString(text, spanStyles = emptyList())
    return buildAnnotatedString {
        append(text.substring(0, index))
        pushStyle(SpanStyle(color = FnColors.AccentText, fontWeight = FontWeight.SemiBold, background = Color.Transparent))
        append(text.substring(index, index + value.length))
        pop()
        append(text.substring(index + value.length))
    }
}

private sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Success(
        val artists: List<Artist>,
        val tracks: List<Track>,
    ) : SearchUiState
    data class Failure(val error: AppError) : SearchUiState
}

@Composable
internal fun SearchOverlay(
    container: AuthenticatedAppDependencies,
    playback: PlaybackUiState,
    onClose: () -> Unit,
    onArtist: (Artist) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val inputFocus = remember { FocusRequester() }
    var query by rememberSaveable { mutableStateOf("") }
    var retryToken by remember { mutableIntStateOf(0) }
    var state by remember { mutableStateOf<SearchUiState>(SearchUiState.Idle) }
    var actionRunning by remember { mutableStateOf(false) }
    var scrimDismissReady by remember { mutableStateOf(false) }

    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) {
        yield()
        delay(80)
        runCatching { inputFocus.requestFocus() }
        delay(80)
        keyboard?.show()
        delay(40)
        scrimDismissReady = true
    }
    LaunchedEffect(query.trim(), retryToken) {
        val keyword = query.trim()
        if (keyword.isEmpty()) {
            state = SearchUiState.Idle
            return@LaunchedEffect
        }
        delay(250)
        state = SearchUiState.Loading
        try {
            val result = container.musicRepository.search(keyword)
            state = SearchUiState.Success(result.artists, result.tracks)
        } catch (cause: CancellationException) {
            throw cause
        } catch (cause: Exception) {
            state = SearchUiState.Failure((cause as? AppException)?.error ?: AppError.Unknown(cause.message))
        }
    }

    fun playSearchResult(track: Track, tracks: List<Track>) {
        if (actionRunning || !isTrackPlayable(track)) return
        val playable = tracks.filter(::isTrackPlayable)
        val queue = container.musicRepository.prepareQueue(playable)
        val index = queue.indexOfFirst { it.track.guid == track.guid }
        if (queue.isEmpty() || index < 0) {
            Toast.makeText(context, "当前歌曲暂不可播放", Toast.LENGTH_SHORT).show()
            return
        }
        actionRunning = true
        scope.launch {
            try {
                val transition = runCatching {
                    container.playbackController.playQueue(tracks = queue, startIndex = index)
                }.getOrNull()
                if (transition == null) {
                    Toast.makeText(context, "当前歌曲暂不可播放", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                runCatching { transition.awaitCommitted() }
                    .onFailure { Toast.makeText(context, "播放失败，请重试", Toast.LENGTH_SHORT).show() }
            } finally {
                actionRunning = false
            }
        }
    }

    val shape = RoundedCornerShape(16.dp)
    val successState = state as? SearchUiState.Success
    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(10f)
            .background(FnColors.Scrim)
            .pointerInput(scrimDismissReady) {
                detectTapGestures(
                    onTap = { if (scrimDismissReady) onClose() },
                )
            },
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 38.dp)
                .fillMaxWidth(0.742f)
                .widthIn(max = 760.dp)
                .height(498.dp)
                .shadow(22.dp, shape)
                .clip(shape)
                .background(FnColors.Surface)
                .border(1.dp, FnColors.Border, shape)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { })
                }
                .padding(start = 22.dp, top = 18.dp, end = 22.dp, bottom = 16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().height(28.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("搜索", fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                SearchCircleButton(
                    onClick = onClose,
                    contentDescription = "关闭搜索",
                    modifier = Modifier.size(34.dp),
                ) {
                    Text("×", color = FnColors.Text, fontSize = 22.sp, lineHeight = 22.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(25.dp))
                    .background(FnColors.Control)
                    .border(1.5.dp, FnColors.Coral, RoundedCornerShape(25.dp))
                    .padding(start = 16.dp, end = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                BarGlyph(
                    BarGlyphKind.Search,
                    Modifier.size(19.dp),
                )
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f).fillMaxHeight().focusRequester(inputFocus),
                    textStyle = SearchInputTextStyle.copy(color = FnColors.Text),
                    cursorBrush = SolidColor(FnColors.Coral),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
                    decorationBox = { innerTextField ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text(
                                    "搜索歌曲或歌手",
                                    style = SearchInputTextStyle.copy(color = FnColors.Muted),
                                    maxLines = 1,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                if (query.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(27.dp)
                            .clip(CircleShape)
                            .clickable { query = "" }
                            .semantics { contentDescription = "清空搜索" },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "×",
                            color = FnColors.Muted,
                            fontSize = 19.sp,
                            lineHeight = 19.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().height(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(Modifier.size(6.dp).background(FnColors.Teal, CircleShape))
                    Text(
                        "自动匹配 · 歌名 / 歌手",
                        color = FnColors.Muted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
                if (successState != null) {
                    val summary = searchResultCountLabel(successState.artists.size, successState.tracks.size)
                    if (summary.isNotEmpty()) {
                        Text(
                            summary,
                            color = FnColors.Muted,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth().weight(1f)) {
                when (val current = state) {
                    SearchUiState.Idle -> SearchHint("输入歌名或歌手名")
                    SearchUiState.Loading -> SearchHint("正在搜索")
                    is SearchUiState.Failure -> Column(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            "搜索失败：${appErrorMessage(current.error)}",
                            color = FnColors.Muted,
                            fontSize = 14.sp,
                        )
                        Spacer(Modifier.height(10.dp))
                        SearchRetryButton { retryToken++ }
                    }
                    is SearchUiState.Success -> {
                        if (current.artists.isEmpty() && current.tracks.isEmpty()) {
                            SearchHint("未找到匹配歌曲或歌手")
                        } else {
                            LazyColumn(Modifier.fillMaxSize()) {
                                if (current.artists.isNotEmpty()) {
                                    item(key = "search-artist-label") {
                                        Column {
                                            SearchSectionLabel("歌手")
                                            Spacer(Modifier.height(6.dp))
                                        }
                                    }
                                    itemsIndexed(
                                        current.artists,
                                        key = { _, artist -> "artist:${artist.guid.value}" },
                                    ) { _, artist ->
                                        SearchArtistRow(
                                            container = container,
                                            artist = artist,
                                            modifier = Modifier.padding(bottom = 8.dp),
                                            onClick = { onArtist(artist) },
                                        )
                                    }
                                }
                                if (current.tracks.isNotEmpty()) {
                                    item(key = "search-track-label") {
                                        Column {
                                            SearchSectionLabel("歌曲", trailing = "${current.tracks.size} 首")
                                            Spacer(Modifier.height(2.dp))
                                        }
                                    }
                                    itemsIndexed(
                                        current.tracks,
                                        key = { _, track -> "track:${track.guid.value}" },
                                    ) { _, track ->
                                        SearchResultRow(
                                            container = container,
                                            track = track,
                                            query = query,
                                            isCurrent = playback.hasMedia && playback.mediaId == track.guid.value,
                                            enabled = isTrackPlayable(track),
                                            onClick = { playSearchResult(track, current.tracks) },
                                        )
                                    }
                                } else if (current.artists.isNotEmpty()) {
                                    item(key = "search-no-tracks") {
                                        Text(
                                            "未找到匹配歌曲",
                                            color = FnColors.Muted,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(start = 10.dp, top = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHint(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = FnColors.Muted, fontSize = 14.sp)
    }
}

@Composable
private fun SearchSectionLabel(
    label: String,
    trailing: String? = null,
) {
    Row(
        Modifier.fillMaxWidth().height(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            color = FnColors.TextSecondary,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            Text(
                trailing,
                color = FnColors.Muted,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
    }
}

@Composable
private fun SearchArtistRow(
    container: AuthenticatedAppDependencies,
    artist: Artist,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .semantics { contentDescription = "歌手 ${artist.name}" },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.SurfaceRaised,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(1.dp, FnColors.Border), shape = shape),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SearchArtistAvatar(container = container, artist = artist)
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    artist.name,
                    color = FnColors.Text,
                    style = SearchArtistTitleTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    searchArtistMeta(artist),
                    color = FnColors.Muted,
                    style = SearchArtistMetaTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "查看歌手 ›",
                    color = FnColors.AccentText,
                    style = SearchArtistActionTextStyle,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SearchArtistAvatar(
    container: AuthenticatedAppDependencies,
    artist: Artist,
) {
    val fallback: @Composable () -> Unit = {
        Box(
            Modifier.size(44.dp).background(FnColors.EmptyArt, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                artist.name.trim().take(1).ifBlank { "音" }.uppercase(),
                color = FnColors.EmptyArtIcon,
                fontSize = 22.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
    val coverId = artist.coverId
    if (coverId != null) {
        RemoteArtwork(
            container = container,
            coverId = coverId,
            variant = CoverVariant.Compact,
            modifier = Modifier.size(44.dp),
            shape = CircleShape,
            contentScale = ContentScale.Crop,
            placeholderContent = fallback,
        )
    } else {
        fallback()
    }
}

@Composable
private fun SearchCircleButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val shape = CircleShape
    Button(
        onClick = onClick,
        modifier = modifier.semantics { this.contentDescription = contentDescription },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.06f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Control,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.AccentText,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.AccentText,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.Border), shape = shape),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        content()
    }
}

@Composable
private fun SearchRetryButton(onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        modifier = Modifier.height(34.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.Control,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.AccentText,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.AccentText,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.Border), shape = shape),
            focusedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.2.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
    ) {
        Text("重试", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SearchResultRow(
    container: AuthenticatedAppDependencies,
    track: Track,
    query: String,
    isCurrent: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(5.dp)
    val match = searchMatchField(track, query)
    val titleColor = if (isCurrent) FnColors.AccentText else FnColors.Text
    val sublineColor = if (isCurrent) FnColors.AccentText else FnColors.Muted
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .semantics { contentDescription = "${track.title} ${track.artistName.orEmpty()}".trim() },
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1f),
        colors = ButtonDefaults.colors(
            containerColor = if (isCurrent) FnColors.FocusFill else Color.Transparent,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
            disabledContainerColor = if (isCurrent) FnColors.FocusFill else Color.Transparent,
            disabledContentColor = FnColors.Muted,
        ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            val coverId = track.coverId
            if (coverId != null) {
                RemoteArtwork(
                    container = container,
                    coverId = coverId,
                    variant = CoverVariant.Compact,
                    modifier = Modifier.size(34.dp),
                    shape = RoundedCornerShape(5.dp),
                    contentScale = ContentScale.Crop,
                    placeholderContent = {
                        BarCoverPlaceholder(
                            label = musicArtworkLabel(track.title),
                            modifier = Modifier.fillMaxSize(),
                            shape = RoundedCornerShape(5.dp),
                            fontSize = 12.sp,
                        )
                    },
                )
            } else {
                BarCoverPlaceholder(
                    label = musicArtworkLabel(track.title),
                    modifier = Modifier.size(34.dp),
                    shape = RoundedCornerShape(5.dp),
                    fontSize = 12.sp,
                )
            }
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    highlightedSearchText(track.title, query),
                    color = titleColor,
                    style = SearchResultTitleTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    highlightedSearchText(track.albumName.orEmpty(), query),
                    color = sublineColor,
                    style = SearchResultAlbumTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.width(130.dp).fillMaxHeight(),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    highlightedSearchText(track.artistName.orEmpty(), query),
                    color = FnColors.TextSecondary,
                    style = SearchResultArtistTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                Modifier.fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isCurrent) FnColors.Surface else FnColors.Control)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                ) {
                    Text(
                        match.badge,
                        color = if (isCurrent) FnColors.AccentText else FnColors.Muted,
                        style = SearchResultBadgeTextStyle,
                    )
                }
            }
            Box(
                Modifier.width(42.dp).fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Text(
                    formatDuration(track.durationMs ?: 0),
                    color = FnColors.Muted,
                    style = SearchResultDurationTextStyle,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
        }
    }
}
