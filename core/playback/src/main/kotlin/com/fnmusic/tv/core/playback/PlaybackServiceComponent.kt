package com.fnmusic.tv.core.playback

import android.app.Service
import android.content.ComponentName
import android.content.Context

/**
 * 播放服务组件解析。
 *
 * 独立包（com.fnmusic.tv.lynkcar）使用 [PlaybackService]。
 * 小八桌面兼容包（applicationId = com.trim.music）中，官方飞牛音乐使用的是
 * audio_service 的 com.ryanheise.audioservice.AudioService，部分桌面/车机插件会按
 * 该组件名绑定或拉起，因此兼容包把播放服务以同名类声明，应用内也连到同一组件。
 */
object PlaybackServiceComponent {
    const val XIAOBA_PACKAGE = "com.trim.music"
    private const val XIAOBA_SERVICE_CLASS = "com.ryanheise.audioservice.AudioService"

    @Suppress("UNCHECKED_CAST")
    fun serviceClass(context: Context): Class<out Service> =
        if (context.packageName == XIAOBA_PACKAGE) {
            runCatching {
                Class.forName(XIAOBA_SERVICE_CLASS).asSubclass(Service::class.java)
            }.getOrDefault(PlaybackService::class.java)
        } else {
            PlaybackService::class.java
        }

    fun componentName(context: Context): ComponentName =
        ComponentName(context, serviceClass(context))
}
