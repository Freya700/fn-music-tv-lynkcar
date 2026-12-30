package com.fnmusic.tv.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test fun `dark palette keeps every display text token legible`() {
        val palette = DarkFnPalette
        assertTrue(contrastRatio(palette.text, palette.background) >= 7.0f)
        assertTrue(contrastRatio(palette.muted, palette.background) >= 4.5f)
        assertTrue(contrastRatio(palette.warning, palette.background) >= 4.5f)
        assertTrue(contrastRatio(palette.text, palette.focusFill) >= 4.5f)
        assertTrue(contrastRatio(palette.onAccent, palette.coral) >= 4.5f)
    }

    @Test fun `light palette keeps primary and muted copy readable`() {
        val palette = LightFnPalette
        assertTrue(contrastRatio(palette.text, palette.background) >= 7.0f)
        assertTrue(contrastRatio(palette.muted, palette.background) >= 4.5f)
        assertTrue(contrastRatio(palette.muted, palette.surface) >= 4.5f)
        assertTrue(contrastRatio(palette.accentText, palette.background) >= 4.5f)
        assertTrue(contrastRatio(palette.onAccent, palette.coral) >= 4.5f)
        assertTrue(contrastRatio(palette.text, palette.focusFill) >= 4.5f)
        assertTrue(contrastRatio(palette.warning, palette.background) >= 4.5f)
    }

    private fun contrastRatio(foreground: Color, background: Color): Float {
        val lighter = maxOf(foreground.luminance(), background.luminance())
        val darker = minOf(foreground.luminance(), background.luminance())
        return (lighter + 0.05f) / (darker + 0.05f)
    }
}
