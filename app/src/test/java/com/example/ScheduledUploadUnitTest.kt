package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.ScheduledUploadHelper
import com.example.data.local.ScheduledUploadInput
import com.example.data.local.ScheduledUploadKind
import com.example.data.local.ScheduledUploadStatus
import com.example.data.local.ScheduledUploadStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScheduledUploadUnitTest {

    @Test
    fun clampDays_enforcesMin1AndMax90() {
        assertEquals(1, ScheduledUploadHelper.clampDays(-5))
        assertEquals(1, ScheduledUploadHelper.clampDays(0))
        assertEquals(1, ScheduledUploadHelper.clampDays(1))
        assertEquals(45, ScheduledUploadHelper.clampDays(45))
        assertEquals(90, ScheduledUploadHelper.clampDays(90))
        assertEquals(90, ScheduledUploadHelper.clampDays(91))
        assertEquals(90, ScheduledUploadHelper.clampDays(365))
    }

    @Test
    fun validateDays_rejectsOutOfRangeAndAccepts1To90() {
        assertNotNull(ScheduledUploadHelper.validateDays(0))
        assertNotNull(ScheduledUploadHelper.validateDays(91))
        assertNull(ScheduledUploadHelper.validateDays(1))
        assertNull(ScheduledUploadHelper.validateDays(90))
    }

    @Test
    fun computeScheduledAtMillis_advancesExactClampedDays() {
        val baseCal = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 10, 14, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val scheduled90 = ScheduledUploadHelper.computeScheduledAtMillis(
            nowMillis = baseCal.timeInMillis,
            daysAhead = 150, // must clamp to 90 days max
            hourOfDay = 9,
            minute = 0
        )
        val resultCal = Calendar.getInstance().apply { timeInMillis = scheduled90 }
        val expectedCal = (baseCal.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 90)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        assertEquals(expectedCal.timeInMillis, resultCal.timeInMillis)
    }

    @Test
    fun store_persistsScheduledStoryVideoAndPhotoItems() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = ScheduledUploadStore(context)

        val story = store.scheduleUpload(
            ownerId = "user_test",
            input = ScheduledUploadInput(
                kind = ScheduledUploadKind.STORY,
                caption = "Scheduled story",
                daysAhead = 120,
                hourOfDay = 18
            )
        )
        val video = store.scheduleUpload(
            ownerId = "user_test",
            input = ScheduledUploadInput(
                kind = ScheduledUploadKind.VIDEO,
                caption = "Scheduled video",
                daysAhead = 0,
                hourOfDay = 9
            )
        )

        assertEquals(90, story.daysAhead)
        assertEquals(1, video.daysAhead)

        val reloaded = ScheduledUploadStore(context).items.value
        assertTrue(reloaded.any { it.id == story.id && it.kind == ScheduledUploadKind.STORY })
        assertTrue(reloaded.any { it.id == video.id && it.kind == ScheduledUploadKind.VIDEO })

        store.updateStatus(story.id, ScheduledUploadStatus.PUBLISHED)
        assertEquals(
            ScheduledUploadStatus.PUBLISHED,
            ScheduledUploadStore(context).items.value.first { it.id == story.id }.status
        )

        store.removeItem(story.id)
        store.removeItem(video.id)
    }
}
