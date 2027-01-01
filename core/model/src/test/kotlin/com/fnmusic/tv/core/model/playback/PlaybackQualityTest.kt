package com.fnmusic.tv.core.model.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackQualityTest {
    @Test
    fun `original quality keeps direct playback and manual tiers use opus bitrates`() {
        assertNull(PlaybackQuality.Original.transcodeCodec)
        assertNull(PlaybackQuality.Original.transcodeBitrateKbps)
        assertEquals("opus", PlaybackQuality.Standard.transcodeCodec)
        assertEquals(192, PlaybackQuality.Standard.transcodeBitrateKbps)
        assertEquals("opus", PlaybackQuality.Low.transcodeCodec)
        assertEquals(96, PlaybackQuality.Low.transcodeBitrateKbps)
    }

    @Test
    fun `quality cycles original standard low and back`() {
        assertEquals(PlaybackQuality.Standard, PlaybackQuality.Original.next())
        assertEquals(PlaybackQuality.Low, PlaybackQuality.Standard.next())
        assertEquals(PlaybackQuality.Original, PlaybackQuality.Low.next())
    }
}
