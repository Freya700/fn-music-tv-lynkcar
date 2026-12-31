package com.fnmusic.tv.ui

import androidx.compose.ui.unit.dp
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Test

class NowPlayingBarLayoutTest {
    @Test
    fun `target car right third keeps the controls at 50dp spacing`() {
        val rightAreaWidth = 896.dp / 3f
        val gap = nowPlayingBarControlsGap(rightAreaWidth)
        assertTrue(abs(gap.value - 50f) <= 0.01f)

        val groupWidth = 30.dp * 2 + 36.dp + gap * 2f
        val margin = (rightAreaWidth - groupWidth) / 2f
        assertTrue(abs(margin.value - 51.333f) <= 0.02f)
    }

    @Test
    fun `phone right third keeps 50dp spacing and centers the compact controls`() {
        val rightAreaWidth = (819.2.dp - 128.dp) / 3f
        val gap = nowPlayingBarControlsGap(rightAreaWidth)
        val controlsWidth = 30.dp * 2 + 36.dp
        val groupWidth = controlsWidth + gap * 2f

        assertTrue(abs(gap.value - 50f) <= 0.02f)
        assertTrue(groupWidth + 24.dp <= rightAreaWidth + 0.01.dp)
        assertTrue(abs((rightAreaWidth - groupWidth).value / 2f - 17.2f) <= 0.02f)
    }

    @Test
    fun `wider screens keep 50dp spacing while preserving the right third`() {
        assertTrue(abs(nowPlayingBarControlsGap(896.dp / 3f).value - 50f) <= 0.01f)
        assertTrue(abs(nowPlayingBarControlsGap(1152.dp / 3f).value - 50f) <= 0.01f)
    }

    @Test
    fun `car bottom bar height is about two thirds and content reserve follows`() {
        assertTrue(abs(NowPlayingBarHeight.value - 55f) <= 0.01f)
        assertTrue(abs((NowPlayingBarHeight + NowPlayingBarBottomMargin).value - 69f) <= 0.01f)
        assertTrue(abs(NowPlayingBarCoverSize.value - 40f) <= 0.01f)
    }
}
