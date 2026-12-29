package com.fnmusic.tv.car

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.fnmusic.tv.MainActivity
import com.fnmusic.tv.core.playback.PlaybackServiceComponent

internal object CarAutoStart {
    const val EXTRA_SILENT_BOOT = "com.fnmusic.tv.lynkcar.EXTRA_SILENT_BOOT"
    private const val BOOT_SERVICE_DELAY_MS = 3_000L

    /**
     * 开机静默启动：只拉起后台媒体播放服务，不弹出界面、不抢前台焦点，
     * 让小八桌面 / 原车桌面保持在最上层，通过 MediaSession 与媒体通知展示播放信息。
     */
    fun launchSilently(context: Context) {
        if (!CarAppSettings.isBootAutoStartEnabled(context)) return
        val serviceIntent = Intent(context, PlaybackServiceComponent.serviceClass(context)).apply {
            putExtra(EXTRA_SILENT_BOOT, true)
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }.onFailure {
            // 少数系统对开机后台启动前台服务有限制，退化为短时拉起应用再退回后台
            val activityIntent = Intent(context, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
                putExtra(EXTRA_SILENT_BOOT, true)
            }
            runCatching { context.startActivity(activityIntent) }
        }
    }

    fun scheduleSilentLaunch(
        context: Context,
        pending: BroadcastReceiver.PendingResult? = null,
        delayMs: Long = BOOT_SERVICE_DELAY_MS,
    ) {
        val appContext = context.applicationContext ?: context
        Handler(Looper.getMainLooper()).postDelayed({
            try {
                launchSilently(appContext)
            } finally {
                pending?.finish()
            }
        }, delayMs)
    }

    fun findActivity(context: Context): Activity? {
        var current: Context = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return null
    }
}

class BootAutoStartReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!CarAppSettings.isBootAutoStartEnabled(context)) return
        if (CarAppSettings.isBootAutoPlayEnabled(context)) {
            CarAppSettings.setAutoPlayPending(context, true)
        }
        CarAutoStart.scheduleSilentLaunch(context, goAsync())
    }
}
