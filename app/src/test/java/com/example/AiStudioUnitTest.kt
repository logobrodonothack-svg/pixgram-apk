package com.example

import com.example.data.model.AiAspectRatio
import com.example.data.model.AiStudioPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AiStudioUnitTest {

    @Test
    fun aspectRatioFromLabelSupportsAllThreeFormats() {
        assertEquals(AiAspectRatio.SQUARE, AiAspectRatio.fromLabel("1:1"))
        assertEquals(AiAspectRatio.LANDSCAPE, AiAspectRatio.fromLabel("16:9"))
        assertEquals(AiAspectRatio.PORTRAIT, AiAspectRatio.fromLabel("9:16"))
        assertEquals(AiAspectRatio.SQUARE, AiAspectRatio.fromLabel("unknown"))
        assertEquals(1f, AiAspectRatio.SQUARE.ratio, 0.001f)
        assertEquals(16f / 9f, AiAspectRatio.LANDSCAPE.ratio, 0.001f)
        assertEquals(9f / 16f, AiAspectRatio.PORTRAIT.ratio, 0.001f)
    }

    @Test
    fun promptValidationRejectsBlankAndTooShortInputs() {
        assertNotNull(AiStudioPresets.validatePrompt(""))
        assertNotNull(AiStudioPresets.validatePrompt("   "))
        assertNotNull(AiStudioPresets.validatePrompt("hi"))
        assertNull(AiStudioPresets.validatePrompt("Sunset drone flight"))
    }

    @Test
    fun extractJsonObjectStripsMarkdownFences() {
        val raw = """
            ```json
            {"title":"Neon Rain","scenes":[]}
            ```
        """.trimIndent()
        assertEquals("""{"title":"Neon Rain","scenes":[]}""", AiStudioPresets.extractJsonObject(raw))
    }

    @Test
    fun parseVideoStoryboardExtractsScenesAndShareText() {
        val json = """
            {
              "title": "Coastline Dawn",
              "hook": "Watch the sun ignite the cliffs.",
              "style": "Cinematic",
              "totalDurationSec": 18,
              "musicMood": "Warm synth ambient",
              "caption": "Morning light over the Pacific.",
              "hashtags": ["travel", "#sunrise"],
              "scenes": [
                {
                  "sceneNumber": 1,
                  "durationSec": 5,
                  "cameraMove": "Aerial glide",
                  "visualPrompt": "Waves crashing against golden cliffs",
                  "narration": "Before the world wakes up..."
                },
                {
                  "sceneNumber": 2,
                  "durationSec": 6,
                  "cameraMove": "Slow tilt up",
                  "visualPrompt": "Mist rising over pine trees",
                  "narration": "The coast catches first light."
                }
              ]
            }
        """.trimIndent()

        val storyboard = AiStudioPresets.parseVideoStoryboard(
            rawJson = json,
            fallbackStyle = "Documentary",
            aspectRatio = AiAspectRatio.LANDSCAPE
        )

        assertEquals("Coastline Dawn", storyboard.title)
        assertEquals(AiAspectRatio.LANDSCAPE, storyboard.aspectRatio)
        assertEquals(18, storyboard.totalDurationSec)
        assertEquals(2, storyboard.scenes.size)
        assertEquals("Aerial glide", storyboard.scenes[0].cameraMove)
        val shareText = storyboard.toShareableText()
        assertTrue(shareText.contains("16:9"))
        assertTrue(shareText.contains("#travel"))
        assertTrue(shareText.contains("#sunrise"))
    }

    @Test
    fun parseSongLyricsExtractsSectionsAndFeaturedChorusLines() {
        val json = """
            {
              "title": "Midnight Boulevard",
              "genre": "Pop",
              "mood": "Nostalgic",
              "bpm": 118,
              "keySignature": "A Minor",
              "hookLine": "City lights chasing us home",
              "sections": [
                {
                  "label": "Verse 1",
                  "lines": ["Rearview glowing amber", "Radio humming soft and low"]
                },
                {
                  "label": "Chorus",
                  "lines": [
                    "City lights chasing us home",
                    "Windows down into the gold",
                    "Every street remembers our song",
                    "Hold the night before it's gone"
                  ]
                }
              ]
            }
        """.trimIndent()

        val song = AiStudioPresets.parseSongLyrics(
            rawJson = json,
            fallbackGenre = "Lo-Fi",
            fallbackMood = "Chill",
            aspectRatio = AiAspectRatio.PORTRAIT
        )

        assertEquals("Midnight Boulevard", song.title)
        assertEquals(AiAspectRatio.PORTRAIT, song.aspectRatio)
        assertEquals(118, song.bpm)
        assertEquals(2, song.sections.size)
        assertEquals("City lights chasing us home", song.featuredCardLines().first())
        assertTrue(song.toShareableText().contains("9:16"))
    }
}
