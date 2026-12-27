package com.example

import com.example.data.model.LiveAudience
import com.example.data.model.LiveBroadcastHelper
import com.example.data.model.LiveBroadcastMode
import com.example.data.model.LiveBroadcastSummary
import com.example.data.model.PlaylistItemRecord
import com.example.data.model.PlaylistMediaKind
import com.example.data.model.PostItem
import com.example.data.model.UserPlaylistRecord
import com.example.data.model.toFeedPost
import com.example.data.model.toPlaylistItemRecord
import com.example.data.model.toPlaylistMediaKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveBroadcastUnitTest {

    @Test
    fun formatDuration_formatsMinutesSecondsAndHours() {
        assertEquals("00:00", LiveBroadcastHelper.formatDuration(0L))
        assertEquals("01:05", LiveBroadcastHelper.formatDuration(65_000L))
        assertEquals("1:02:03", LiveBroadcastHelper.formatDuration(3_723_000L))
    }

    @Test
    fun normalizeTitleAndValidateSetup_handleDefaultsAndBounds() {
        assertEquals(
            "Live Camera Broadcast",
            LiveBroadcastHelper.normalizeTitle("   ", LiveBroadcastMode.CAMERA)
        )
        assertEquals(
            "Live Screen Broadcast",
            LiveBroadcastHelper.normalizeTitle("", LiveBroadcastMode.SCREEN)
        )
        assertEquals("Enter a title for your broadcast.", LiveBroadcastHelper.validateSetup("  "))
        assertNull(LiveBroadcastHelper.validateSetup("Evening Stream"))
    }

    @Test
    fun resolutionLabelAndShareMessage_formatCleanly() {
        assertEquals("720×1280", LiveBroadcastHelper.resolutionLabelFor(720, 1280))
        assertEquals("—", LiveBroadcastHelper.resolutionLabelFor(0, 1280))

        val summary = LiveBroadcastSummary(
            mode = LiveBroadcastMode.SCREEN,
            title = "App Walkthrough",
            description = "Testing screen broadcast",
            audience = LiveAudience.PUBLIC,
            durationMillis = 125_000L,
            resolutionLabel = "720×1280",
            framesCaptured = 42L,
            notesCount = 2,
            isMicMutedAtEnd = false
        )
        val msg = LiveBroadcastHelper.buildShareMessage(summary)
        assertTrue(msg.contains("Go Live Screen Broadcast"))
        assertTrue(msg.contains("App Walkthrough"))
        assertTrue(msg.contains("02:05"))
        assertTrue(msg.contains("720×1280"))
    }

    @Test
    fun playlistMediaKinds_includeAllFiveRequestedTypes() {
        assertEquals(
            listOf(
                PlaylistMediaKind.PHOTO,
                PlaylistMediaKind.VIDEO,
                PlaylistMediaKind.SHORT,
                PlaylistMediaKind.LIVE,
                PlaylistMediaKind.STORY
            ),
            PlaylistMediaKind.entries
        )
        assertEquals(PlaylistMediaKind.LIVE, PlaylistMediaKind.fromKey("live"))
    }

    @Test
    fun liveBroadcastSummary_convertsToPlaylistItemAndFeedPost() {
        val summary = LiveBroadcastSummary(
            mode = LiveBroadcastMode.CAMERA,
            title = "Morning Q&A",
            description = "Answering community questions",
            audience = LiveAudience.PUBLIC,
            durationMillis = 185_000L,
            resolutionLabel = "1080×1920",
            framesCaptured = 100L,
            notesCount = 1,
            isMicMutedAtEnd = false
        )
        val item = summary.toPlaylistItemRecord(
            authorHandle = "@pixcreator",
            authorName = "Pix Creator",
            authorAvatarKey = "avatar_1",
            imageKey = "neon_1",
            nowMillis = 1234L
        )
        assertEquals(PlaylistMediaKind.LIVE, item.mediaKind)
        assertTrue(item.isVideoLike)
        assertEquals("pixcreator", item.authorHandle)
        assertEquals("Morning Q&A", item.title)

        val feedPost = item.toFeedPost()
        assertEquals(PostItem.MEDIA_VIDEO, feedPost.mediaType)
        assertEquals("Go Live", feedPost.location)
        assertEquals(PlaylistMediaKind.LIVE, feedPost.toPlaylistMediaKind())
    }

    @Test
    fun playlistBreakdownLabel_supportsAllFiveTypesAndNarrowedEmptyKinds() {
        val emptyNarrowed = UserPlaylistRecord(
            id = "pl_narrow",
            ownerId = "u1",
            ownerHandle = "creator",
            title = "Live & Shorts",
            includedKinds = listOf(PlaylistMediaKind.LIVE, PlaylistMediaKind.SHORT)
        )
        assertEquals("Go Live • Shorts", emptyNarrowed.breakdownLabel())

        val populated = UserPlaylistRecord(
            id = "pl_all",
            ownerId = "u1",
            ownerHandle = "creator",
            title = "Everything",
            items = listOf(
                PlaylistItemRecord("1", PlaylistMediaKind.PHOTO, "P", "creator"),
                PlaylistItemRecord("2", PlaylistMediaKind.VIDEO, "V", "creator"),
                PlaylistItemRecord("3", PlaylistMediaKind.SHORT, "S", "creator"),
                PlaylistItemRecord("4", PlaylistMediaKind.LIVE, "L", "creator"),
                PlaylistItemRecord("5", PlaylistMediaKind.STORY, "St", "creator")
            )
        )
        assertEquals("1 Photo • 1 Video • 1 Short • 1 Go Live • 1 Story", populated.breakdownLabel())
    }
}
