package com.fnmusic.tv.ui

import com.fnmusic.tv.core.model.playback.PlaybackQuality

internal fun playbackQualityLabel(quality: PlaybackQuality): String = when (quality) {
    PlaybackQuality.Original -> "原码率"
    PlaybackQuality.Standard -> "标准 192K"
    PlaybackQuality.Low -> "省流 96K"
}
