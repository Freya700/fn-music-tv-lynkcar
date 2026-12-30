package com.fnmusic.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.tv.material3.LocalContentColor
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.darkColorScheme
import androidx.tv.material3.lightColorScheme

internal data class FnPalette(
    val dark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceRaised: Color,
    val settingsPanel: Color,
    val control: Color,
    val settingsControl: Color,
    val controlStrong: Color,
    val settingsControlBorder: Color,
    val border: Color,
    val borderStrong: Color,
    val text: Color,
    val textSecondary: Color,
    val muted: Color,
    val tabMuted: Color,
    val coral: Color,
    val accentText: Color,
    val onAccent: Color,
    val focusFill: Color,
    val selectedFill: Color,
    val teal: Color,
    val warning: Color,
    val checkFill: Color,
    val checkMark: Color,
    val divider: Color,
    val dividerStrong: Color,
    val segmentBorder: Color,
    val tabContainer: Color,
    val capsule: Color,
    val capsuleBorder: Color,
    val moreBorder: Color,
    val roamStart: Color,
    val roamEnd: Color,
    val roamBorder: Color,
    val favoriteStart: Color,
    val favoriteEnd: Color,
    val favoriteBorder: Color,
    val featureIconBackground: Color,
    val featureIconBorder: Color,
    val featureIcon: Color,
    val barBackground: Color,
    val barBorder: Color,
    val emptyArt: Color,
    val emptyArtIcon: Color,
    val settingsGlowPrimary: Color,
    val settingsGlowSecondary: Color,
    val playerBackdropStart: Color,
    val playerBackdropEnd: Color,
    val playerLyricMuted: Color,
    val playerLyricNormal: Color,
    val playerProgressTrack: Color,
    val playerProgressThumb: Color,
    val playerPlayBackground: Color,
    val playerPlayForeground: Color,
    val playerArmPivot: Color,
    val playerArmLine: Color,
    val playerArmTip: Color,
    val deckShadow: Color,
    val modalShadow: Color,
    val scrim: Color,
)

internal val DarkFnPalette = FnPalette(
    dark = true,
    background = Color(0xFF101214),
    surface = Color(0xFF171A1E),
    surfaceRaised = Color(0xFF1C2124),
    settingsPanel = Color(0xFF151A19),
    control = Color(0xFF232827),
    settingsControl = Color(0xFF292D31),
    controlStrong = Color(0xFF343A38),
    settingsControlBorder = Color(0xFF454B4D),
    border = Color(0xFF303735),
    borderStrong = Color(0xFF454C49),
    text = Color(0xFFF4F2EC),
    textSecondary = Color(0xFFC5CDCB),
    muted = Color(0xFFA9ADB4),
    tabMuted = Color(0xFFADB0B6),
    coral = Color(0xFFFF7657),
    accentText = Color(0xFFFF7657),
    onAccent = Color(0xFF101214),
    focusFill = lerp(Color(0xFFFF7657), Color(0xFF171A1E), 0.42f),
    selectedFill = Color(0xFF4B3936),
    teal = Color(0xFF55C5A5),
    warning = Color(0xFFE8C36A),
    checkFill = Color(0xFFE8C36A),
    checkMark = Color(0xFF17201E),
    divider = Color(0xFF2A302F),
    dividerStrong = Color(0x1FFFFFFF),
    segmentBorder = Color(0x1FFFFFFF),
    tabContainer = Color(0xFF171B1D),
    capsule = Color(0xFF232827),
    capsuleBorder = Color(0xFF454C49),
    moreBorder = Color(0x24FFFFFF),
    roamStart = Color(0xFF15251E),
    roamEnd = Color(0xFF101815),
    roamBorder = Color(0xFF1E332B),
    favoriteStart = Color(0xFF211512),
    favoriteEnd = Color(0xFF151010),
    favoriteBorder = Color(0xFF35231E),
    featureIconBackground = Color(0x8C070C0A),
    featureIconBorder = Color(0x1FFFFFFF),
    featureIcon = Color(0xFFE9EFEB),
    barBackground = Color(0xFF1B2023),
    barBorder = Color(0xFF343C39),
    emptyArt = Color(0xFF26332F),
    emptyArtIcon = Color(0xFF79C9B2),
    settingsGlowPrimary = Color(0xFF141719),
    settingsGlowSecondary = Color(0xFF131617),
    playerBackdropStart = Color(0xFF1D2925),
    playerBackdropEnd = Color(0xFF0C0D0E),
    playerLyricMuted = Color(0xFF7C837F),
    playerLyricNormal = Color(0xFFD8DAD5),
    playerProgressTrack = Color(0x29FFFFFF),
    playerProgressThumb = Color(0xFFF4F2EC),
    playerPlayBackground = Color(0xFFF4F2EC),
    playerPlayForeground = Color(0xFF101214),
    playerArmPivot = Color(0xFFE5E8E3),
    playerArmLine = Color(0xFFD9DDD8),
    playerArmTip = Color(0xFF8CA39E),
    deckShadow = Color(0x47000000),
    modalShadow = Color(0x80000000),
    scrim = Color(0x94020304),
)

internal val LightFnPalette = FnPalette(
    dark = false,
    background = Color(0xFFF6F2EA),
    surface = Color(0xFFFFFCF6),
    surfaceRaised = Color(0xFFFFFDF8),
    settingsPanel = Color(0xFFFFFCF6),
    control = Color(0xFFEDE7DB),
    settingsControl = Color(0xFFEDE7DB),
    controlStrong = Color(0xFFE4DBCB),
    settingsControlBorder = Color(0xFFC8BDA9),
    border = Color(0xFFDDD4C4),
    borderStrong = Color(0xFFC8BDA9),
    text = Color(0xFF1D2226),
    textSecondary = Color(0xFF434B52),
    muted = Color(0xFF5E656B),
    tabMuted = Color(0xFF5E656B),
    coral = Color(0xFFC5482C),
    accentText = Color(0xFFA63C24),
    onAccent = Color(0xFFFFFFFF),
    focusFill = Color(0xFFF5DDD4),
    selectedFill = Color(0xFFF5DDD4),
    teal = Color(0xFF176B5A),
    warning = Color(0xFF8A5E06),
    checkFill = Color(0xFF8A5E06),
    checkMark = Color(0xFFFFFFFF),
    divider = Color(0xFFE5DCCD),
    dividerStrong = Color(0xFFDDD4C4),
    segmentBorder = Color(0xFFD9CEBD),
    tabContainer = Color(0xFFEDE7DB),
    capsule = Color(0xFFEDE7DB),
    capsuleBorder = Color(0xFFC8BDA9),
    moreBorder = Color(0xFFC8BDA9),
    roamStart = Color(0xFFE7F0E9),
    roamEnd = Color(0xFFDDEBE2),
    roamBorder = Color(0xFFCADDD1),
    favoriteStart = Color(0xFFF9E6DD),
    favoriteEnd = Color(0xFFF5DDD2),
    favoriteBorder = Color(0xFFEBCFC3),
    featureIconBackground = Color(0xC7FFFDF8),
    featureIconBorder = Color(0xFFC8BDA9),
    featureIcon = Color(0xFF1D2226),
    barBackground = Color(0xFFFFFDF8),
    barBorder = Color(0xFFD7CDBD),
    emptyArt = Color(0xFFE6DED0),
    emptyArtIcon = Color(0xFF176B5A),
    settingsGlowPrimary = Color(0xFFEFE7DA),
    settingsGlowSecondary = Color(0xFFECE3D3),
    playerBackdropStart = Color(0xFFF4ECDF),
    playerBackdropEnd = Color(0xFFF8F3EA),
    playerLyricMuted = Color(0xFF665C50),
    playerLyricNormal = Color(0xFF3D3A34),
    playerProgressTrack = Color(0xFFD8CEBE),
    playerProgressThumb = Color(0xFFFFFDF8),
    playerPlayBackground = Color(0xFF1D2226),
    playerPlayForeground = Color(0xFFFFFFFF),
    playerArmPivot = Color(0xFF5C5145),
    playerArmLine = Color(0xFF8B7E6C),
    playerArmTip = Color(0xFF667A74),
    deckShadow = Color(0x22835A31),
    modalShadow = Color(0x38835A31),
    scrim = Color(0x4D31261B),
)

/**
 * 颜色以快照状态保存在对象里，现有大量 UI 仍直接用 FnColors.X。
 * 主题切换时只更新这一份调色板，不销毁页面状态、播放队列或 remember 状态。
 */
internal object FnColors {
    private val current = mutableStateOf(DarkFnPalette)

    internal fun applyTheme(dark: Boolean) {
        val target = if (dark) DarkFnPalette else LightFnPalette
        if (current.value !== target) current.value = target
    }

    internal val palette: FnPalette get() = current.value
    val isDark: Boolean get() = current.value.dark
    val Background: Color get() = current.value.background
    val Surface: Color get() = current.value.surface
    val SurfaceRaised: Color get() = current.value.surfaceRaised
    val SettingsPanel: Color get() = current.value.settingsPanel
    val Control: Color get() = current.value.control
    val SettingsControl: Color get() = current.value.settingsControl
    val ControlStrong: Color get() = current.value.controlStrong
    val SettingsControlBorder: Color get() = current.value.settingsControlBorder
    val Border: Color get() = current.value.border
    val BorderStrong: Color get() = current.value.borderStrong
    val Text: Color get() = current.value.text
    val TextSecondary: Color get() = current.value.textSecondary
    val Muted: Color get() = current.value.muted
    val TabMuted: Color get() = current.value.tabMuted
    val Coral: Color get() = current.value.coral
    val AccentText: Color get() = current.value.accentText
    val OnAccent: Color get() = current.value.onAccent
    val FocusFill: Color get() = current.value.focusFill
    val SelectedFill: Color get() = current.value.selectedFill
    val Teal: Color get() = current.value.teal
    val Warning: Color get() = current.value.warning
    val CheckFill: Color get() = current.value.checkFill
    val CheckMark: Color get() = current.value.checkMark
    val Divider: Color get() = current.value.divider
    val DividerStrong: Color get() = current.value.dividerStrong
    val SegmentBorder: Color get() = current.value.segmentBorder
    val TabContainer: Color get() = current.value.tabContainer
    val Capsule: Color get() = current.value.capsule
    val CapsuleBorder: Color get() = current.value.capsuleBorder
    val MoreBorder: Color get() = current.value.moreBorder
    val RoamStart: Color get() = current.value.roamStart
    val RoamEnd: Color get() = current.value.roamEnd
    val RoamBorder: Color get() = current.value.roamBorder
    val FavoriteStart: Color get() = current.value.favoriteStart
    val FavoriteEnd: Color get() = current.value.favoriteEnd
    val FavoriteBorder: Color get() = current.value.favoriteBorder
    val FeatureIconBackground: Color get() = current.value.featureIconBackground
    val FeatureIconBorder: Color get() = current.value.featureIconBorder
    val FeatureIcon: Color get() = current.value.featureIcon
    val BarBackground: Color get() = current.value.barBackground
    val BarBorder: Color get() = current.value.barBorder
    val EmptyArt: Color get() = current.value.emptyArt
    val EmptyArtIcon: Color get() = current.value.emptyArtIcon
    val SettingsGlowPrimary: Color get() = current.value.settingsGlowPrimary
    val SettingsGlowSecondary: Color get() = current.value.settingsGlowSecondary
    val PlayerBackdropStart: Color get() = current.value.playerBackdropStart
    val PlayerBackdropEnd: Color get() = current.value.playerBackdropEnd
    val PlayerLyricMuted: Color get() = current.value.playerLyricMuted
    val PlayerLyricNormal: Color get() = current.value.playerLyricNormal
    val PlayerProgressTrack: Color get() = current.value.playerProgressTrack
    val PlayerProgressThumb: Color get() = current.value.playerProgressThumb
    val PlayerPlayBackground: Color get() = current.value.playerPlayBackground
    val PlayerPlayForeground: Color get() = current.value.playerPlayForeground
    val PlayerArmPivot: Color get() = current.value.playerArmPivot
    val PlayerArmLine: Color get() = current.value.playerArmLine
    val PlayerArmTip: Color get() = current.value.playerArmTip
    val DeckShadow: Color get() = current.value.deckShadow
    val ModalShadow: Color get() = current.value.modalShadow
    val Scrim: Color get() = current.value.scrim
}

@Composable
fun FnMusicTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    SideEffect { FnColors.applyTheme(darkTheme) }
    val palette = if (darkTheme) DarkFnPalette else LightFnPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.coral,
            secondary = palette.teal,
            background = palette.background,
            surface = palette.surface,
            onPrimary = palette.onAccent,
            onSecondary = palette.onAccent,
            onBackground = palette.text,
            onSurface = palette.text,
        )
    } else {
        lightColorScheme(
            primary = palette.coral,
            secondary = palette.teal,
            background = palette.background,
            surface = palette.surface,
            onPrimary = palette.onAccent,
            onSecondary = palette.onAccent,
            onBackground = palette.text,
            onSurface = palette.text,
        )
    }
    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalContentColor provides palette.text, content = content)
    }
}
