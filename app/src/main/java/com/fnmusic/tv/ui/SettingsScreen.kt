package com.fnmusic.tv.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.Text
import com.fnmusic.tv.AuthenticatedAppDependencies
import com.fnmusic.tv.BuildConfig
import com.fnmusic.tv.R
import com.fnmusic.tv.car.CarAppSettings
import com.fnmusic.tv.car.CarAutoStart
import com.fnmusic.tv.car.CarDisplayAdaptation
import com.fnmusic.tv.core.model.PlayerStyle
import com.fnmusic.tv.core.model.preferences.CacheBudget
import com.fnmusic.tv.core.model.preferences.CacheUsage
import com.fnmusic.tv.core.model.preferences.ThemeMode
import com.fnmusic.tv.core.model.playback.PlaybackQuality
import com.fnmusic.tv.core.playback.AudioDiskCache
import com.fnmusic.tv.update.UpdateCheckSource
import com.fnmusic.tv.update.UpdateUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

private val BrandPink = Color(0xFFFF2F8E)

@Composable
internal fun SettingsScreen(container: AuthenticatedAppDependencies) {
    val preferences by container.appPreferences.state.collectAsStateWithLifecycle()
    val updateState by container.updateController.state.collectAsStateWithLifecycle()
    val playback by container.playbackController.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = LocalLibraryRetainedState.current.scope
    val coverStyleFocus = remember { FocusRequester() }
    val posterStyleFocus = remember { FocusRequester() }
    val onlineLyricsFocus = remember { FocusRequester() }
    val cacheFocuses = remember { List(CacheBudget.entries.size) { FocusRequester() } }
    val clearCacheFocus = remember { FocusRequester() }
    val audioCacheFocuses = remember { List(CarAppSettings.AUDIO_CACHE_OPTIONS_MB.size) { FocusRequester() } }
    val bootAutoStartFocus = remember { FocusRequester() }
    val bootAutoPlayFocus = remember { FocusRequester() }
    val densityFocuses = remember { List(5) { FocusRequester() } }
    val themeFocuses = remember { List(ThemeMode.entries.size) { FocusRequester() } }
    val qualityFocuses = remember { List(PlaybackQuality.entries.size) { FocusRequester() } }
    val testBootFocus = remember { FocusRequester() }
    val updateFocus = remember { FocusRequester() }
    var usage by remember { mutableStateOf(CacheUsage(artworkBytes = 0, indexBytes = 0)) }
    var audioUsage by remember { mutableStateOf(0L) }
    var audioCacheMb by remember { mutableStateOf(CarAppSettings.audioCacheBudgetMb(context)) }
    var bootAutoStart by remember { mutableStateOf(CarAppSettings.isBootAutoStartEnabled(context)) }
    var bootAutoPlay by remember { mutableStateOf(CarAppSettings.isBootAutoPlayEnabled(context)) }
    var densityMode by remember { mutableStateOf(CarAppSettings.densityMode(context)) }
    val densityOptions = remember {
        listOf(
            CarAppSettings.DENSITY_AUTO to "自动",
            CarAppSettings.DENSITY_SYSTEM to "系统",
            CarAppSettings.DENSITY_320 to "320",
            CarAppSettings.DENSITY_400 to "400",
            CarAppSettings.DENSITY_240 to "240",
        )
    }

    suspend fun refreshUsage() {
        usage = container.musicRepository.cacheUsage()
        audioUsage = withContext(Dispatchers.IO) { AudioDiskCache.usageBytes(context) }
    }

    LaunchedEffect(Unit) {
        container.musicRepository.applyArtworkBudget()
        refreshUsage()
    }
    LaunchedEffect(playback.qualityError) {
        val message = playback.qualityError ?: return@LaunchedEffect
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        container.playbackController.clearQualityError()
    }
    val selectedThemeIndex = ThemeMode.entries.indexOf(preferences.themeMode)
    val selectedQualityIndex = PlaybackQuality.entries.indexOf(preferences.playbackQuality).coerceAtLeast(0)
    LaunchedEffect(Unit) {
        yield()
        runCatching { themeFocuses.getOrNull(selectedThemeIndex)?.requestFocus() ?: coverStyleFocus.requestFocus() }
    }

    Box(Modifier.fillMaxSize().background(FnColors.Background)) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 84.dp, y = (-132).dp)
                .size(280.dp)
                .background(FnColors.SettingsGlowPrimary, CircleShape),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 70.dp, y = 104.dp)
                .size(230.dp)
                .background(FnColors.SettingsGlowSecondary, CircleShape),
        )

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 40.dp, vertical = 28.dp),
        ) {
            Text("设置", fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("外观", fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(FnColors.SettingsPanel, RoundedCornerShape(9.dp))
                    .border(0.75.dp, FnColors.Border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 22.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().height(80.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "主题模式",
                        color = FnColors.Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.width(144.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEachIndexed { index, mode ->
                                SettingsChoiceButton(
                                    label = themeModeLabel(mode),
                                    selected = preferences.themeMode == mode,
                                    onClick = { container.appPreferences.setThemeMode(mode) },
                                    modifier = Modifier
                                        .width(116.dp)
                                        .focusProperties {
                                            up = FocusRequester.Cancel
                                            down = coverStyleFocus
                                            left = themeFocuses.getOrNull(index - 1) ?: FocusRequester.Cancel
                                            right = themeFocuses.getOrNull(index + 1) ?: FocusRequester.Cancel
                                        }
                                        .focusRequester(themeFocuses[index]),
                                )
                            }
                        }
                        Text(
                            "跟随系统时随车机深浅色自动切换；手动选择立即生效",
                            color = FnColors.Muted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("播放与歌词", fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))

            Column(
                Modifier
                    .fillMaxWidth()
                    .background(FnColors.SettingsPanel, RoundedCornerShape(9.dp))
                    .border(0.75.dp, FnColors.Border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 22.dp),
            ) {
                SettingsRow(label = "播放界面", height = 65.dp) {
                    SettingsChoiceButton(
                        label = "CD 模式",
                        selected = preferences.playerStyle == PlayerStyle.Cover,
                        onClick = { container.appPreferences.setPlayerStyle(PlayerStyle.Cover) },
                        modifier = Modifier
                            .width(123.dp)
                            .focusProperties {
                                left = FocusRequester.Cancel
                                right = posterStyleFocus
                                down = qualityFocuses[selectedQualityIndex]
                            }
                            .focusRequester(coverStyleFocus),
                    )
                    SettingsChoiceButton(
                        label = "大海报模式",
                        selected = preferences.playerStyle == PlayerStyle.Poster,
                        onClick = { container.appPreferences.setPlayerStyle(PlayerStyle.Poster) },
                        modifier = Modifier
                            .width(123.dp)
                            .focusProperties {
                                left = coverStyleFocus
                                right = FocusRequester.Cancel
                                down = qualityFocuses[selectedQualityIndex]
                            }
                            .focusRequester(posterStyleFocus),
                    )
                }
                SettingsDivider()
                SettingsRow(label = "码率", height = 65.dp) {
                    PlaybackQuality.entries.forEachIndexed { index, quality ->
                        SettingsChoiceButton(
                            label = playbackQualityLabel(quality),
                            selected = preferences.playbackQuality == quality,
                            onClick = {
                                container.playbackController.clearQualityError()
                                container.appPreferences.setPlaybackQuality(quality)
                            },
                            modifier = Modifier
                                .width(123.dp)
                                .focusProperties {
                                    up = if (preferences.playerStyle == PlayerStyle.Cover) {
                                        coverStyleFocus
                                    } else {
                                        posterStyleFocus
                                    }
                                    down = onlineLyricsFocus
                                    left = qualityFocuses.getOrNull(index - 1) ?: FocusRequester.Cancel
                                    right = qualityFocuses.getOrNull(index + 1) ?: FocusRequester.Cancel
                                }
                                .focusRequester(qualityFocuses[index]),
                        )
                    }
                }
                SettingsDivider()
                SettingsRow(label = "歌词", height = 65.dp) {
                    SettingsCheckbox(
                        label = "在线歌词匹配",
                        selected = preferences.onlineLyricsMatchingEnabled,
                        onClick = {
                            container.appPreferences.setOnlineLyricsMatchingEnabled(
                                !preferences.onlineLyricsMatchingEnabled,
                            )
                        },
                        modifier = Modifier
                            .focusProperties {
                                up = qualityFocuses[selectedQualityIndex]
                                down = cacheFocuses.first()
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            }
                            .focusRequester(onlineLyricsFocus),
                    )
                }
                SettingsDivider()
                Row(
                    Modifier.fillMaxWidth().height(80.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "封面缓存上限",
                        color = FnColors.Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.width(144.dp),
                    )
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            CacheBudget.entries.forEachIndexed { index, budget ->
                                SettingsChoiceButton(
                                    label = "${budget.megabytes} MB",
                                    selected = preferences.cacheBudget == budget,
                                    onClick = {
                                        scope.launch {
                                            container.appPreferences.setCacheBudget(budget)
                                            container.musicRepository.applyArtworkBudget()
                                            refreshUsage()
                                        }
                                    },
                                    modifier = Modifier
                                        .width(84.dp)
                                        .focusProperties {
                                            up = onlineLyricsFocus
                                            down = audioCacheFocuses.first()
                                            left = cacheFocuses.getOrNull(index - 1)
                                                ?: FocusRequester.Cancel
                                            right = cacheFocuses.getOrNull(index + 1)
                                                ?: clearCacheFocus
                                        }
                                        .focusRequester(cacheFocuses[index]),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            SettingsActionButton(
                                label = "清除全部缓存",
                                onClick = {
                                    scope.launch {
                                        container.authenticatedActions.clearAllEvictableCaches()
                                        refreshUsage()
                                    }
                                },
                                modifier = Modifier
                                    .width(166.dp)
                                    .focusProperties {
                                        up = onlineLyricsFocus
                                        down = audioCacheFocuses.last()
                                        left = cacheFocuses.last()
                                        right = FocusRequester.Cancel
                                    }
                                    .focusRequester(clearCacheFocus),
                            )
                        }
                        Text(
                            "当前 ${formatBytes(usage.totalBytes)}（图片 ${formatBytes(usage.artworkBytes)} / 资料 ${formatBytes(usage.indexBytes)}）",
                            color = FnColors.Muted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                        )
                    }
                }
                SettingsDivider()
                Row(
                    Modifier.fillMaxWidth().height(80.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "音乐缓存上限",
                        color = FnColors.Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.width(144.dp),
                    )
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            CarAppSettings.AUDIO_CACHE_OPTIONS_MB.forEachIndexed { index, megabytes ->
                                SettingsChoiceButton(
                                    label = if (megabytes >= 1024) {
                                        "${megabytes / 1024} GB"
                                    } else {
                                        "$megabytes MB"
                                    },
                                    selected = audioCacheMb == megabytes,
                                    onClick = {
                                        audioCacheMb = megabytes
                                        CarAppSettings.setAudioCacheBudgetMb(context, megabytes)
                                        scope.launch {
                                            withContext(Dispatchers.IO) {
                                                AudioDiskCache.applyBudget(
                                                    context,
                                                    megabytes.toLong() * 1024L * 1024L,
                                                )
                                            }
                                            refreshUsage()
                                        }
                                    },
                                    modifier = Modifier
                                        .width(84.dp)
                                        .focusProperties {
                                            up = cacheFocuses.getOrNull(index) ?: onlineLyricsFocus
                                            down = bootAutoStartFocus
                                            left = audioCacheFocuses.getOrNull(index - 1)
                                                ?: FocusRequester.Cancel
                                            right = audioCacheFocuses.getOrNull(index + 1)
                                                ?: FocusRequester.Cancel
                                        }
                                        .focusRequester(audioCacheFocuses[index]),
                                )
                            }
                        }
                        Text(
                            "当前音乐缓存 ${formatBytes(audioUsage)}（播放过的歌曲自动缓存，超出上限淘汰最久未播放）",
                            color = FnColors.Muted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("车机适配", fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(FnColors.SettingsPanel, RoundedCornerShape(9.dp))
                    .border(0.75.dp, FnColors.Border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 22.dp),
            ) {
                SettingsRow(label = "开机静默启动", height = 62.dp) {
                    SettingsCheckbox(
                        label = if (bootAutoStart) "已开启" else "已关闭",
                        selected = bootAutoStart,
                        onClick = {
                            bootAutoStart = !bootAutoStart
                            CarAppSettings.setBootAutoStartEnabled(context, bootAutoStart)
                        },
                        modifier = Modifier
                            .focusProperties {
                                up = audioCacheFocuses.first()
                                down = bootAutoPlayFocus
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            }
                            .focusRequester(bootAutoStartFocus),
                    )
                }
                SettingsDivider()
                SettingsRow(label = "启动后自动播放", height = 62.dp) {
                    SettingsCheckbox(
                        label = if (bootAutoPlay) "已开启" else "已关闭",
                        selected = bootAutoPlay,
                        onClick = {
                            bootAutoPlay = !bootAutoPlay
                            CarAppSettings.setBootAutoPlayEnabled(context, bootAutoPlay)
                        },
                        modifier = Modifier
                            .focusProperties {
                                up = bootAutoStartFocus
                                down = densityFocuses.first()
                                left = FocusRequester.Cancel
                                right = FocusRequester.Cancel
                            }
                            .focusRequester(bootAutoPlayFocus),
                    )
                }
                SettingsDivider()
                Row(
                    Modifier.fillMaxWidth().height(80.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "屏幕密度",
                        color = FnColors.Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.width(144.dp),
                    )
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            densityOptions.forEachIndexed { index, (mode, label) ->
                                val effectiveLabel = if (mode == CarAppSettings.DENSITY_AUTO) {
                                    "自动 ${CarDisplayAdaptation.autoDensityDpi(context)}"
                                } else {
                                    label
                                }
                                SettingsChoiceButton(
                                    label = effectiveLabel,
                                    selected = densityMode == mode,
                                    onClick = {
                                        densityMode = mode
                                        CarAppSettings.setDensityMode(context, mode)
                                        CarAutoStart.findActivity(context)?.recreate()
                                    },
                                    modifier = Modifier
                                        .width(104.dp)
                                        .focusProperties {
                                            up = bootAutoPlayFocus
                                            down = testBootFocus
                                            left = densityFocuses.getOrNull(index - 1)
                                                ?: FocusRequester.Cancel
                                            right = densityFocuses.getOrNull(index + 1)
                                                ?: testBootFocus
                                        }
                                        .focusRequester(densityFocuses[index]),
                                )
                            }
                            Spacer(Modifier.weight(1f))
                            SettingsActionButton(
                                label = "测试静默播放",
                                onClick = {
                                    bootAutoPlay = true
                                    CarAppSettings.setBootAutoPlayEnabled(context, true)
                                    CarAppSettings.setAutoPlayPending(context, true)
                                    CarAutoStart.scheduleSilentLaunch(context, null, delayMs = 0L)
                                    container.authenticatedActions.triggerBootAutoPlayCheck()
                                },
                                modifier = Modifier
                                    .width(166.dp)
                                    .focusProperties {
                                        up = densityFocuses.last()
                                        down = if (container.updateController.enabled) {
                                            updateFocus
                                        } else {
                                            FocusRequester.Cancel
                                        }
                                        left = densityFocuses.last()
                                        right = FocusRequester.Cancel
                                    }
                                    .focusRequester(testBootFocus),
                            )
                        }
                        Text(
                            "领克 03（2560x1600）自动档为 400 dpi；${CarDisplayAdaptation.densitySummary(context)}",
                            color = FnColors.Muted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("关于", fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .background(FnColors.SettingsPanel, RoundedCornerShape(9.dp))
                    .border(0.75.dp, FnColors.Border, RoundedCornerShape(9.dp))
                    .padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.width(250.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_logo),
                        contentDescription = null,
                        modifier = Modifier.size(46.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            stringResource(R.string.app_name),
                            fontSize = 17.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            stringResource(
                                R.string.app_edition_subtitle,
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE,
                            ),
                            color = FnColors.Muted,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                AboutDivider()
                AboutAuthorBlock(
                    modifier = Modifier.weight(1f),
                    tag = "原版作者",
                    accent = false,
                    author = "Tag mig hånden",
                    github = "github.com/QiaoKes/fn-music-tv",
                )
                AboutDivider()
                AboutAuthorBlock(
                    modifier = Modifier.weight(1f),
                    tag = "领克车机版",
                    accent = true,
                    author = "Hydra",
                    github = "github.com/Freya700/fn-music-tv-lynkcar",
                )
                if (container.updateController.enabled) {
                    AboutDivider()
                    Column(
                        Modifier.width(175.dp).padding(start = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text("软件更新", color = FnColors.Muted, fontSize = 12.sp, lineHeight = 14.sp)
                        SettingsActionButton(
                            label = updateButtonLabel(updateState),
                            leading = "↓",
                            enabled = (updateState as? UpdateUiState.Checking)?.source != UpdateCheckSource.Manual,
                            onClick = container.updateController::checkManually,
                            modifier = Modifier
                                .width(128.dp)
                                .height(36.dp)
                                .focusProperties {
                                    up = testBootFocus
                                    down = FocusRequester.Cancel
                                    left = FocusRequester.Cancel
                                    right = FocusRequester.Cancel
                                }
                                .focusRequester(updateFocus),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(
    label: String,
    height: androidx.compose.ui.unit.Dp,
    content: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(height),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = FnColors.Muted, fontSize = 12.sp, modifier = Modifier.width(144.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            content()
        }
    }
}

@Composable
private fun SettingsDivider() {
    Box(Modifier.fillMaxWidth().height(0.5.dp).background(FnColors.Divider))
}

@Composable
private fun AboutDivider() {
    Box(Modifier.width(0.5.dp).height(82.dp).background(FnColors.Divider))
}

@Composable
private fun AboutAuthorBlock(
    modifier: Modifier,
    tag: String,
    accent: Boolean,
    author: String,
    github: String,
) {
    Column(
        modifier.padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(5.dp)
                    .background(if (accent) BrandPink else Color(0xFF6F777B), CircleShape),
            )
            Text(tag, color = FnColors.Muted, fontSize = 10.sp, lineHeight = 13.sp)
        }
        Text(
            author,
            modifier = Modifier.padding(top = 2.dp),
            fontSize = 14.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            github,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            color = FnColors.Muted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingsChoiceButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        modifier = modifier.height(34.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = if (selected) FnColors.SelectedFill else FnColors.SettingsControl,
            contentColor = FnColors.Text,
            focusedContainerColor = if (selected) FnColors.SelectedFill else FnColors.FocusFill,
            focusedContentColor = FnColors.Text,
            pressedContainerColor = FnColors.FocusFill,
            pressedContentColor = FnColors.Text,
        ),
        border = ButtonDefaults.border(
            border = Border(
                BorderStroke(if (selected) 1.5.dp else 0.5.dp, if (selected) FnColors.Coral else FnColors.SettingsControlBorder),
                shape = shape,
            ),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 0.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(label, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun SettingsActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leading: String? = null,
) {
    val shape = RoundedCornerShape(18.dp)
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(34.dp),
        shape = ButtonDefaults.shape(shape, shape, shape, shape, shape),
        scale = ButtonDefaults.scale(focusedScale = 1.025f),
        colors = ButtonDefaults.colors(
            containerColor = FnColors.SettingsControl,
            contentColor = FnColors.Text,
            focusedContainerColor = FnColors.Coral,
            focusedContentColor = FnColors.OnAccent,
            pressedContainerColor = FnColors.Coral,
            pressedContentColor = FnColors.OnAccent,
            disabledContainerColor = FnColors.ControlStrong,
            disabledContentColor = FnColors.Muted,
        ),
        border = ButtonDefaults.border(
            border = Border(BorderStroke(0.5.dp, FnColors.SettingsControlBorder), shape = shape),
            focusedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
            pressedBorder = Border(BorderStroke(1.5.dp, FnColors.Coral), shape = shape),
        ),
        contentPadding = PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (leading != null) Text(leading, fontSize = 16.sp, lineHeight = 16.sp)
                Text(label, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}

@Composable
internal fun SettingsCheckbox(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .width(166.dp)
            .height(34.dp)
            .onFocusChanged { focused = it.isFocused }
            .background(FnColors.SettingsControl, RoundedCornerShape(5.dp))
            .border(
                if (focused) 1.5.dp else 0.5.dp,
                if (focused) FnColors.Coral else FnColors.SettingsControlBorder,
                RoundedCornerShape(5.dp),
            )
            .toggleable(
                value = selected,
                role = Role.Checkbox,
                onValueChange = { onClick() },
            )
            .semantics { contentDescription = label }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box(
            Modifier
                .size(16.dp)
                .background(if (selected) FnColors.CheckFill else Color.Transparent, RoundedCornerShape(2.dp))
                .border(1.5.dp, if (selected) FnColors.CheckFill else FnColors.Muted, RoundedCornerShape(2.dp)),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Text("✓", color = FnColors.CheckMark, fontSize = 12.sp, lineHeight = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text(label, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

private fun updateButtonLabel(state: UpdateUiState): String = when (state) {
    is UpdateUiState.Checking -> "正在检查…"
    is UpdateUiState.UpToDate -> "已是最新版本"
    is UpdateUiState.Error -> if (state.manifest == null) "检查失败，重试" else "检查更新"
    else -> "检查更新"
}

private fun themeModeLabel(mode: ThemeMode): String = when (mode) {
    ThemeMode.System -> "跟随系统"
    ThemeMode.Light -> "白天"
    ThemeMode.Dark -> "黑夜"
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L * 1024L -> "%.1f GB".format(bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024L * 1024L -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
    else -> "%.1f KB".format(bytes / 1024.0)
}
