package com.fnmusic.tv.ui

import com.fnmusic.tv.core.model.Track
import com.fnmusic.tv.core.model.TrackGuid
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchMatchFieldTest {
    private fun track(title: String, artist: String?, album: String?) = Track(
        guid = TrackGuid("track-1"),
        title = title,
        artistName = artist,
        albumName = album,
        coverId = null,
        durationMs = 180_000L,
        isCue = false,
    )

    @Test fun `a song title fragment is labelled as a title match`() {
        assertEquals(
            SearchMatchField.Title,
            searchMatchField(track("小小虫", "方大同", "橙月"), "小虫"),
        )
    }

    @Test fun `an artist fragment is labelled as an artist match`() {
        assertEquals(
            SearchMatchField.Artist,
            searchMatchField(track("小小虫", "方大同", "橙月"), "方大同"),
        )
    }

    @Test fun `album name text is no longer a search match category`() {
        assertEquals(
            SearchMatchField.Fallback,
            searchMatchField(track("小小虫", "方大同", "橙月"), "橙月"),
        )
    }

    @Test fun `search matches latin text without case sensitivity`() {
        assertEquals(
            SearchMatchField.Title,
            searchMatchField(track("Love Song", "方大同", "橙月"), "love"),
        )
    }

    @Test fun `fuzzy server matches still have a fallback label`() {
        assertEquals(
            SearchMatchField.Fallback,
            searchMatchField(track("橙月", "方大同", "橙月"), "不存在"),
        )
    }
}
