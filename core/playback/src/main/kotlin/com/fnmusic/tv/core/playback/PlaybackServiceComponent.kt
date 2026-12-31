package com.fnmusic.tv.core.playback

import android.app.Service
import android.content.ComponentName
import android.content.Context

/**
 * 播放服务组件解析。
 *
 * 车机版使用唯一的 [PlaybackService] 组件。
 */
object PlaybackServiceComponent {
    @Suppress("UNUSED_PARAMETER")
    fun serviceClass(context: Context): Class<out Service> =
        PlaybackService::class.java

    fun componentName(context: Context): ComponentName =
        ComponentName(context, PlaybackService::class.java)
}
