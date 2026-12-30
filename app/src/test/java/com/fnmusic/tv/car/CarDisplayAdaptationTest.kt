package com.fnmusic.tv.car

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CarDisplayAdaptationTest {
    @Test
    fun `large physical car display is detected even when system density lowers the dp bucket`() {
        assertTrue(
            CarDisplayAdaptation.isLargeDisplay(
                widthPx = 2560,
                heightPx = 1600,
                isCarOrTv = false,
                smallestWidthDp = 569,
            ),
        )
    }

    @Test
    fun `phone sized display stays out of the automatic car density override`() {
        assertFalse(
            CarDisplayAdaptation.isLargeDisplay(
                widthPx = 2560,
                heightPx = 1151,
                isCarOrTv = false,
                smallestWidthDp = 368,
            ),
        )
    }

    @Test
    fun `car ui mode is detected regardless of its smallest width`() {
        assertTrue(
            CarDisplayAdaptation.isLargeDisplay(
                widthPx = 1920,
                heightPx = 720,
                isCarOrTv = true,
                smallestWidthDp = 432,
            ),
        )
    }

    @Test
    fun `explicit density selection is not blocked by the car screen guard`() {
        assertTrue(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_400, false))
        assertTrue(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_320, false))
        assertTrue(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_240, false))
    }

    @Test
    fun `automatic mode still requires a large or car screen`() {
        assertTrue(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_AUTO, true))
        assertFalse(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_AUTO, false))
        assertFalse(CarDisplayAdaptation.shouldApplyDensity(CarAppSettings.DENSITY_SYSTEM, true))
    }
}
