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
        // 只在车机 / Android TV / 大屏设备覆盖密度；普通手机保持系统密度，
        // 避免把 1080px 手机屏当成 1280dp 车机屏排版导致布局异常。
        if (!isLargeScreenOrTv(context)) return context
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
        val isTv = (config.uiMode and Configuration.UI_MODE_TYPE_MASK) ==
            Configuration.UI_MODE_TYPE_TELEVISION
        if (isTv) return true
        // 车机即使把 density 误报为 160dpi，物理像素 2560x1600 也会让
        // smallestScreenWidthDp 远大于 600dp；普通手机通常小于 600dp。
        return config.smallestScreenWidthDp >= 600
    }

    fun targetDensityDpi(context: Context): Int? = when (CarAppSettings.densityMode(context)) {
        CarAppSettings.DENSITY_SYSTEM -> null
        CarAppSettings.DENSITY_320 -> 320
        CarAppSettings.DENSITY_400 -> 400
        CarAppSettings.DENSITY_240 -> 240
        else -> autoDensityDpi(context)
    }

    fun autoDensityDpi(context: Context): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            ?: return FALLBACK_DENSITY
        val (widthPx, heightPx) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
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

    fun densitySummary(context: Context): String {
        val system = context.resources.configuration.densityDpi
        val target = targetDensityDpi(context)
        return if (target == null) {
            "跟随系统（$system dpi）"
        } else {
            "$target dpi（系统 $system dpi）"
        }
    }
}
