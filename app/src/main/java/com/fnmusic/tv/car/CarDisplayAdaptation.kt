package com.fnmusic.tv.car

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import kotlin.math.min

/**
 * 车机屏幕密度适配。
 *
 * 2025 款领克 03 为 15.4 英寸 2560x1600（16:10）中控屏，系统默认 400 dpi。
 * 部分车机系统会把 density 误报为 160dpi，导致应用按 2560dp 宽排版、字号与控件偏小。
 *
 * 本适配只覆盖当前应用的 Context，不修改系统全局 wm density：
 * - 2560x1600 及以上的大屏车机按 400dpi 排版（领克 03 实测最合适）；
 * - 其余屏幕以 1280x720dp 为基准画布等比计算（1920x1080 -> 240dpi）。
 */
object CarDisplayAdaptation {
    private const val BASE_WIDTH_DP = 1280
    private const val BASE_HEIGHT_DP = 720
    private const val LARGE_SCREEN_WIDTH_PX = 2400
    private const val LARGE_SCREEN_HEIGHT_PX = 1400
    private const val LARGE_SCREEN_DENSITY = 400
    private const val MIN_DENSITY = 160
    private const val MAX_DENSITY = 640
    private const val FALLBACK_DENSITY = 400

    fun apply(context: Context): Context {
        val mode = CarAppSettings.densityMode(context)
        val requiresLargeScreenCheck = mode != CarAppSettings.DENSITY_SYSTEM &&
            mode != CarAppSettings.DENSITY_240 &&
            mode != CarAppSettings.DENSITY_320 &&
            mode != CarAppSettings.DENSITY_400
        if (requiresLargeScreenCheck &&
            !shouldApplyDensity(mode, isLargeScreenOrTv(context))
        ) {
            return context
        }
        val target = targetDensityDpi(context) ?: return context
        val current = context.resources.configuration.densityDpi
        if (current == target) return context
        val configuration = Configuration(context.resources.configuration).apply {
            densityDpi = target
        }
        return context.createConfigurationContext(configuration)
    }

    private fun isLargeScreenOrTv(context: Context): Boolean {
        val config = context.resources.configuration
        val uiModeType = config.uiMode and Configuration.UI_MODE_TYPE_MASK
        val isCarOrTv = uiModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            uiModeType == Configuration.UI_MODE_TYPE_CAR
        val (widthPx, heightPx) = windowBoundsPx(context)
        return isLargeDisplay(
            widthPx = widthPx,
            heightPx = heightPx,
            isCarOrTv = isCarOrTv,
            smallestWidthDp = config.smallestScreenWidthDp,
        )
    }

    internal fun isLargeDisplay(
        widthPx: Int,
        heightPx: Int,
        isCarOrTv: Boolean,
        smallestWidthDp: Int,
    ): Boolean {
        if (isCarOrTv) return true
        // 2560x1600 车机即使系统密度不是 400，也不能被 dp 阈值挡在自动适配之外。
        if (widthPx >= LARGE_SCREEN_WIDTH_PX && heightPx >= LARGE_SCREEN_HEIGHT_PX) return true
        return smallestWidthDp >= 600
    }

    internal fun shouldApplyDensity(mode: Int, isLargeScreen: Boolean): Boolean = when (mode) {
        CarAppSettings.DENSITY_SYSTEM -> false
        CarAppSettings.DENSITY_240,
        CarAppSettings.DENSITY_320,
        CarAppSettings.DENSITY_400,
        -> true
        else -> isLargeScreen
    }

    fun targetDensityDpi(context: Context): Int? = when (CarAppSettings.densityMode(context)) {
        CarAppSettings.DENSITY_SYSTEM -> null
        CarAppSettings.DENSITY_320 -> 320
        CarAppSettings.DENSITY_400 -> 400
        CarAppSettings.DENSITY_240 -> 240
        else -> autoDensityDpi(context)
    }

    fun autoDensityDpi(context: Context): Int {
        val (widthPx, heightPx) = windowBoundsPx(context)
        if (widthPx <= 0 || heightPx <= 0) return FALLBACK_DENSITY
        // 2025 款领克 03（2560x1600）等大屏车机：自动档固定 400 dpi
        if (widthPx >= LARGE_SCREEN_WIDTH_PX && heightPx >= LARGE_SCREEN_HEIGHT_PX) {
            return LARGE_SCREEN_DENSITY
        }
        val scale = min(
            widthPx.toFloat() / BASE_WIDTH_DP.toFloat(),
            heightPx.toFloat() / BASE_HEIGHT_DP.toFloat(),
        )
        return (scale * 160f).toInt().coerceIn(MIN_DENSITY, MAX_DENSITY)
    }

    private fun windowBoundsPx(context: Context): Pair<Int, Int> {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return 0 to 0
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = runCatching { windowManager.currentWindowMetrics.bounds }.getOrNull()
            if (bounds != null) {
                bounds.width() to bounds.height()
            } else {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.getRealMetrics(metrics)
                metrics.widthPixels to metrics.heightPixels
            }
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
    }

    fun densitySummary(context: Context): String {
        val config = context.resources.configuration
        val actual = config.densityDpi
        val system = (context.applicationContext ?: context).resources.configuration.densityDpi
        val (widthPx, _) = windowBoundsPx(context)
        val widthDp = if (widthPx > 0 && actual > 0) {
            (widthPx * 160f / actual).toInt()
        } else {
            config.screenWidthDp
        }
        return "当前实际 $actual dpi / 窗口宽 ${widthDp}dp（系统 $system dpi）"
    }
}
