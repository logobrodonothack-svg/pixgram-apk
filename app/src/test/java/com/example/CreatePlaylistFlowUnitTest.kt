package com.example

import com.example.data.model.PlaylistItemRecord
import com.example.data.model.PlaylistMediaKind
import com.example.ui.components.CreatePlaylistFlowHelper
import com.example.ui.components.CreatePlaylistPickerFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class CreatePlaylistFlowUnitTest {

    @Test
    fun formatSelectedCount_matchesFilterAndPluralization() {
        assertEquals(
            "0 videos selected",
            CreatePlaylistFlowHelper.formatSelectedCount(0, CreatePlaylistPickerFilter.RECENTLY_WATCHED)
        )
        assertEquals(
            "1 video selected",
            CreatePlaylistFlowHelper.formatSelectedCount(1, CreatePlaylistPickerFilter.VIDEO)
        )
        assertEquals(
            "3 videos selected",
            CreatePlaylistFlowHelper.formatSelectedCount(3, CreatePlaylistPickerFilter.RECENTLY_WATCHED)
        )
        assertEquals(
            "1 Short selected",
            CreatePlaylistFlowHelper.formatSelectedCount(1, CreatePlaylistPickerFilter.SHORT)
        )
        assertEquals(
            "2 stories selected",
            CreatePlaylistFlowHelper.formatSelectedCount(2, CreatePlaylistPickerFilter.STORY)
        )
        assertEquals(
            "1 stream selected",
            CreatePlaylistFlowHelper.formatSelectedCount(1, CreatePlaylistPickerFilter.LIVE)
        )
        assertEquals(
            "2 items selected",
            CreatePlaylistFlowHelper.formatSelectedCount(2, CreatePlaylistPickerFilter.ALL)
        )
    }

    @Test
    fun badgeTextFor_extractsDurationOrFallsBackToKindLabel() {
        val timedVideo = PlaylistItemRecord(
            id = "v1",
            mediaKind = PlaylistMediaKind.VIDEO,
            title = "Speedrun",
            authorHandle = "creator",
            dateLabel = "02:05 • 4 days ago"
        )
        assertEquals("02:05", CreatePlaylistFlowHelper.badgeTextFor(timedVideo))

        val liveItem = PlaylistItemRecord(
            id = "l1",
            mediaKind = PlaylistMediaKind.LIVE,
            title = "Live Session",
            authorHandle = "creator",
            dateLabel = "Go Live"
        )
        assertEquals("LIVE", CreatePlaylistFlowHelper.badgeTextFor(liveItem))

        val photoItem = PlaylistItemRecord(
            id = "p1",
            mediaKind = PlaylistMediaKind.PHOTO,
            title = "Sunset",
            authorHandle = "creator"
        )
        assertEquals("Photo", CreatePlaylistFlowHelper.badgeTextFor(photoItem))
    }

    @Test
    fun resolveInitialKinds_seedsFromSelectedItemsOrDefaultsToAllFive() {
        assertEquals(
            PlaylistMediaKind.entries,
            CreatePlaylistFlowHelper.resolveInitialKinds(emptyList())
        )
        val picked = listOf(
            PlaylistItemRecord("s1", PlaylistMediaKind.STORY, "Story 1", "creator"),
            PlaylistItemRecord("l1", PlaylistMediaKind.LIVE, "Live 1", "creator")
        )
        assertEquals(
            listOf(PlaylistMediaKind.LIVE, PlaylistMediaKind.STORY),
            CreatePlaylistFlowHelper.resolveInitialKinds(picked)
        )
    }
}
