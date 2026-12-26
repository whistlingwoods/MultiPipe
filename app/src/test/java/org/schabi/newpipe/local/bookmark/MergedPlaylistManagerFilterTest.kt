package org.schabi.newpipe.local.bookmark

import org.junit.Assert.assertEquals
import org.junit.Test
import org.schabi.newpipe.database.playlist.PlaylistLocalItem
import org.schabi.newpipe.database.playlist.PlaylistMetadataEntry

class MergedPlaylistManagerFilterTest {

    @Test
    fun blankQueryReturnsEveryPlaylist() {
        val playlists = listOf(playlist("Alpha", 0), playlist("Beta", 1))

        assertEquals(playlists, MergedPlaylistManager.filter(playlists, ""))
        assertEquals(playlists, MergedPlaylistManager.filter(playlists, "   "))
        assertEquals(playlists, MergedPlaylistManager.filter(playlists, null))
    }

    @Test
    fun matchesPartOfTheNameIgnoringCase() {
        val playlists = listOf(playlist("Core de Noir", 0), playlist("Fancy Footwork", 1))

        val result = MergedPlaylistManager.filter(playlists, "NOIR")

        assertEquals(listOf("Core de Noir"), result.map { it.orderingName })
    }

    @Test
    fun trimsTheQueryBeforeMatching() {
        val playlists = listOf(playlist("Core de Noir", 0), playlist("Fancy Footwork", 1))

        val result = MergedPlaylistManager.filter(playlists, "  core  ")

        assertEquals(listOf("Core de Noir"), result.map { it.orderingName })
    }

    @Test
    fun keepsTheGivenOrder() {
        val playlists = listOf(playlist("aaa", 0), playlist("aba", 1), playlist("bbb", 2))

        val result = MergedPlaylistManager.filter(playlists, "a")

        assertEquals(listOf("aaa", "aba"), result.map { it.orderingName })
    }

    @Test
    fun noMatchIsAnEmptyList() {
        val playlists = listOf(playlist("Alpha", 0))

        assertEquals(emptyList<PlaylistLocalItem>(), MergedPlaylistManager.filter(playlists, "zzz"))
    }

    private fun playlist(name: String, index: Long) = PlaylistMetadataEntry(
        uid = index,
        orderingName = name,
        thumbnailUrl = null,
        displayIndex = index,
        isThumbnailPermanent = false,
        thumbnailStreamId = null,
        streamCount = 0
    )
}
