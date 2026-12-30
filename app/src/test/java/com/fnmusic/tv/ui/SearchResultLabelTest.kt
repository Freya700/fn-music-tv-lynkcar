package com.fnmusic.tv.ui

import com.fnmusic.tv.core.model.Artist
import com.fnmusic.tv.core.model.CollectionGuid
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchResultLabelTest {
    private fun artist(trackCount: Int? = null, albumCount: Int? = null) = Artist(
        guid = CollectionGuid("artist-1"),
        name = "方大同",
        coverId = null,
        trackCount = trackCount,
        albumCount = albumCount,
    )

    @Test fun `result summary includes artist and song counts`() {
        assertEquals("找到 1 位歌手 · 6 首歌", searchResultCountLabel(artistCount = 1, trackCount = 6))
        assertEquals("找到 2 位歌手", searchResultCountLabel(artistCount = 2, trackCount = 0))
        assertEquals("找到 6 首歌", searchResultCountLabel(artistCount = 0, trackCount = 6))
        assertEquals("", searchResultCountLabel(artistCount = 0, trackCount = 0))
    }

    @Test fun `artist meta shows track and album counts when available`() {
        assertEquals("6 首歌曲 · 2 张专辑", searchArtistMeta(artist(trackCount = 6, albumCount = 2)))
        assertEquals("6 首歌曲", searchArtistMeta(artist(trackCount = 6, albumCount = null)))
        assertEquals("全部音乐", searchArtistMeta(artist()))
    }
}
