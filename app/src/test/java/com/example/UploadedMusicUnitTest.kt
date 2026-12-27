package com.example

import com.example.data.local.UploadedMusicHelper
import com.example.data.local.UploadedMusicTrack
import com.example.data.model.ImportedSoundItem
import com.example.data.model.PostItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UploadedMusicUnitTest {

    @Test
    fun validateRequiresAudioWhenCreatingAndTitleAlways() {
        assertNotNull(UploadedMusicHelper.validate(title = "My Song", audioUri = "", isEditing = false))
        assertNull(UploadedMusicHelper.validate(title = "My Song", audioUri = "", isEditing = true))
        assertNotNull(UploadedMusicHelper.validate(title = "   ", audioUri = "content://audio/1", isEditing = false))
        assertNull(UploadedMusicHelper.validate(title = "Sunset Echoes", audioUri = "content://audio/1", isEditing = false))
    }

    @Test
    fun normalizeTitleFallsBackToFileNameWithoutExtension() {
        assertEquals("Midnight Drive", UploadedMusicHelper.normalizeTitle("  Midnight Drive  ", "raw_01.mp3"))
        assertEquals("demo_track", UploadedMusicHelper.normalizeTitle("", "demo_track.wav"))
        assertEquals("Untitled Track", UploadedMusicHelper.normalizeTitle("", ""))
    }

    @Test
    fun formatDurationFormatsMinutesAndSeconds() {
        assertEquals("", UploadedMusicHelper.formatDuration(0L))
        assertEquals("0:45", UploadedMusicHelper.formatDuration(45_000L))
        assertEquals("3:07", UploadedMusicHelper.formatDuration(187_000L))
    }

    @Test
    fun mergeWithFirestoreSoundsDeduplicatesAndPrefersLocalCoverAndLyrics() {
        val local = UploadedMusicTrack(
            id = "aud_100",
            ownerId = "u1",
            title = "City Glow",
            artistName = "alex",
            audioUri = "content://media/audio/100",
            coverImageKey = "data:image/jpeg;base64,localcover",
            lyrics = "[Chorus]\nLights all over town",
            durationMs = 152_000L
        )
        val remote = ImportedSoundItem(
            id = "aud_100",
            soundId = "aud_100",
            title = "City Glow",
            artistName = "alex",
            source = PostItem.SOUND_AUDIO,
            previewUrl = "content://media/audio/100",
            artworkKey = "",
            lyrics = "",
            durationMs = 0L
        )
        val spotifyOnly = ImportedSoundItem(
            id = "sp_1",
            soundId = "sp_1",
            title = "Ocean Eyes",
            artistName = "Artist",
            source = PostItem.SOUND_SPOTIFY
        )

        val merged = UploadedMusicHelper.mergeWithFirestoreSounds(listOf(local), listOf(remote, spotifyOnly))
        assertEquals(2, merged.size)
        val song = merged.first { it.soundId == "aud_100" }
        assertEquals("data:image/jpeg;base64,localcover", song.artworkKey)
        assertTrue(song.lyrics.contains("Lights all over town"))
        assertEquals(152_000L, song.durationMs)
    }
}
