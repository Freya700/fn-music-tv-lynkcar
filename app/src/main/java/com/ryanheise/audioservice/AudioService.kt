package com.ryanheise.audioservice

import com.fnmusic.tv.core.playback.PlaybackService

/**
 * 仅用于小八桌面兼容包（包名 com.trim.music）：
 * 以官方飞牛音乐依赖的 audio_service 服务类名对外暴露播放服务，
 * 让小八/车机按该组件名绑定时命中的是我们的同一个播放会话。
 */
class AudioService : PlaybackService()
