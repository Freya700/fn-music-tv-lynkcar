package com.fnmusic.tv.car

import android.content.Context

/**
 * 车机定制版的全局设置（与账号命名空间无关，安装后即生效）。
 */
object CarAppSettings {
    private const val PREF_NAME = "car_app_preferences"

    const val DENSITY_AUTO = 0
    const val DENSITY_SYSTEM = 1
    const val DENSITY_320 = 2
    const val DENSITY_400 = 3
    const val DENSITY_240 = 4

    /** 密度默认值迁移版本：2 起默认档改为「自动」，自动档按分辨率计算结果为 400。 */
    private const val DENSITY_SCHEMA = 2
    const val AUDIO_CACHE_DEFAULT_MB = 1024
    val AUDIO_CACHE_OPTIONS_MB = listOf(500, 1024, 2048, 5120)

    private const val KEY_BOOT_AUTO_START = "boot_auto_start"
    private const val KEY_BOOT_AUTO_PLAY = "boot_auto_play"
    private const val KEY_DENSITY_MODE = "density_mode"
    private const val KEY_DENSITY_SCHEMA = "density_schema"
    private const val KEY_AUDIO_CACHE_MB = "audio_cache_budget_mb"
    private const val KEY_AUTO_PLAY_PENDING = "auto_play_pending"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun isBootAutoStartEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_BOOT_AUTO_START, true)

    fun setBootAutoStartEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_BOOT_AUTO_START, enabled).apply()
    }

    fun isBootAutoPlayEnabled(context: Context): Boolean =
        preferences(context).getBoolean(KEY_BOOT_AUTO_PLAY, true)

    fun setBootAutoPlayEnabled(context: Context, enabled: Boolean) {
        preferences(context).edit().putBoolean(KEY_BOOT_AUTO_PLAY, enabled).apply()
    }

    fun densityMode(context: Context): Int {
        val prefs = preferences(context)
        if (prefs.getInt(KEY_DENSITY_SCHEMA, 0) < DENSITY_SCHEMA) {
            // 旧版本保存的密度档位（默认 400 / 系统 400 或之前错误算出的 320）一次性重置为「自动」
            prefs.edit()
                .putInt(KEY_DENSITY_MODE, DENSITY_AUTO)
                .putInt(KEY_DENSITY_SCHEMA, DENSITY_SCHEMA)
                .apply()
            return DENSITY_AUTO
        }
        return prefs.getInt(KEY_DENSITY_MODE, DENSITY_AUTO)
    }

    fun setDensityMode(context: Context, mode: Int) {
        preferences(context).edit()
            .putInt(KEY_DENSITY_MODE, mode)
            .putInt(KEY_DENSITY_SCHEMA, DENSITY_SCHEMA)
            .apply()
    }

    /** 音乐（音频流）磁盘缓存上限，单位 MB；默认 1024（1 GB）。 */
    fun audioCacheBudgetMb(context: Context): Int {
        val value = preferences(context).getInt(KEY_AUDIO_CACHE_MB, AUDIO_CACHE_DEFAULT_MB)
        return if (value in AUDIO_CACHE_OPTIONS_MB) value else AUDIO_CACHE_DEFAULT_MB
    }

    fun setAudioCacheBudgetMb(context: Context, megabytes: Int) {
        preferences(context).edit().putInt(KEY_AUDIO_CACHE_MB, megabytes).apply()
    }

    fun audioCacheBudgetBytes(context: Context): Long =
        audioCacheBudgetMb(context).toLong() * 1024L * 1024L

    fun setAutoPlayPending(context: Context, pending: Boolean) {
        if (pending) {
            preferences(context).edit().putBoolean(KEY_AUTO_PLAY_PENDING, true).apply()
        } else {
            preferences(context).edit().remove(KEY_AUTO_PLAY_PENDING).apply()
        }
    }

    fun hasAutoPlayPending(context: Context): Boolean =
        preferences(context).getBoolean(KEY_AUTO_PLAY_PENDING, false)

    fun consumeAutoPlayPending(context: Context): Boolean {
        val prefs = preferences(context)
        if (!prefs.getBoolean(KEY_AUTO_PLAY_PENDING, false)) return false
        prefs.edit().remove(KEY_AUTO_PLAY_PENDING).apply()
        return true
    }
}
