package com.example

import com.example.data.model.AiAspectRatio
import com.example.data.model.AiPostSchedulePreset
import com.example.data.model.AiStudioPresets
import com.example.data.model.CivilCalendarSystem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AiPostGeneratorUnitTest {

    @Test
    fun schedulePreset_containsAllTenRequestedDatesInOrder() {
        val schedule = AiPostSchedulePreset.buildSchedule(
            offsetDays = AiPostSchedulePreset.DEFAULT_OFFSET_DAYS,
            system = CivilCalendarSystem.JULIAN
        )
        assertEquals(10, schedule.size)
        val expectedLabels = listOf(
            "30 Jan 0921",
            "1 Mar 0921",
            "30 May 0921",
            "30 Aug 0921",
            "30 Oct 0921",
            "30 Dec 0921",
            "30 Jan 0922",
            "1 Mar 0922",
            "1 Apr 0922",
            "30 May 0922"
        )
        assertEquals(expectedLabels, schedule.map { it.originalLabel })
        assertEquals(-68, AiPostSchedulePreset.DEFAULT_OFFSET_DAYS)
        schedule.forEach { entry ->
            assertEquals(-68, entry.shiftedJdn - entry.originalJdn)
            assertEquals("-68 days", entry.offsetBadgeLabel)
            assertTrue(entry.originalHijriLabel.endsWith("AH"))
            assertTrue(entry.shiftedHijriLabel.endsWith("AH"))
        }
        // 30 Jan 0921 -> 30 May 0922 = 485 days (0922 is non-leap)
        assertEquals(485, AiPostSchedulePreset.totalSpanDays(CivilCalendarSystem.JULIAN))
    }

    @Test
    fun parseGeneratedPost_handlesHashtagsAndFallbackFields() {
        val raw = """
            {
              "title": "Echoes of 0921",
              "hook": "Sixty-eight days before the milestone...",
              "caption": "Every date tells a story across the Islamic and civil calendars.",
              "hashtags": ["History", "#309AH", "Pixgram"],
              "callToAction": "Save this post for your timeline.",
              "visualPrompt": "Warm sunlit parchment map with crescent lantern"
            }
        """.trimIndent()
        val post = AiStudioPresets.parseGeneratedPost(
            rawJson = raw,
            fallbackTone = "Historical",
            fallbackDateLabel = "23 Nov 0920",
            fallbackOffsetLabel = "-68 days",
            fallbackHijriLabel = "9 Rajab 308 AH",
            aspectRatio = AiAspectRatio.SQUARE
        )
        assertEquals("Echoes of 0921", post.title)
        assertEquals("23 Nov 0920", post.dateLabel)
        assertEquals("-68 days", post.offsetLabel)
        assertEquals("#History #309AH #Pixgram", post.formattedHashtags())
        assertTrue(post.toComposerCaption().contains("23 Nov 0920 (-68 days)"))
    }

    @Test
    fun parsePostSeries_preservesScheduleDatesWhenModelOmitsThem() {
        val schedule = AiPostSchedulePreset.buildSchedule(-68, CivilCalendarSystem.JULIAN)
        val raw = """
            {
              "seriesTitle": "0921–0922 Chronicle",
              "overview": "Ten linked posts shifted by -68 days.",
              "tone": "Storytelling",
              "posts": [
                {
                  "title": "Chapter 1",
                  "hook": "Start here",
                  "caption": "Opening scene of the chronicle.",
                  "hashtags": ["Chronicle"],
                  "visualPrompt": "Dawn horizon"
                },
                {
                  "title": "Chapter 2",
                  "hook": "Next turn",
                  "caption": "Thirty days later the path shifts.",
                  "hashtags": ["History"],
                  "visualPrompt": "Stone archway"
                }
              ]
            }
        """.trimIndent()
        val plan = AiStudioPresets.parsePostSeries(
            rawJson = raw,
            fallbackTone = "Storytelling",
            offsetDays = -68,
            schedule = schedule,
            aspectRatio = AiAspectRatio.PORTRAIT
        )
        assertEquals("0921–0922 Chronicle", plan.seriesTitle)
        assertEquals(2, plan.posts.size)
        assertEquals(schedule[0].shiftedLabel, plan.posts[0].dateLabel)
        assertEquals(schedule[1].shiftedLabel, plan.posts[1].dateLabel)
        assertEquals("-68 days", plan.posts[0].offsetLabel)
    }
}
