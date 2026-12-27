package com.example.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ScheduledUploadKind(val label: String) {
    STORY("Story"),
    PHOTO("Photo"),
    VIDEO("Video"),
    SHORT("Short")
}

enum class ScheduledUploadStatus(val label: String) {
    SCHEDULED("Scheduled"),
    PUBLISHED("Published"),
    CANCELLED("Cancelled")
}

data class ScheduledUploadInput(
    val kind: ScheduledUploadKind,
    val caption: String,
    val location: String = "",
    val mediaKey: String = "",
    val videoUrl: String = "",
    val externalSource: String = "",
    val externalUrl: String = "",
    val daysAhead: Int,
    val hourOfDay: Int = 9,
    val minute: Int = 0
)

data class ScheduledUploadItem(
    val id: String,
    val ownerId: String,
    val kind: ScheduledUploadKind,
    val caption: String,
    val location: String,
    val mediaKey: String,
    val videoUrl: String,
    val externalSource: String,
    val externalUrl: String,
    val daysAhead: Int,
    val hourOfDay: Int,
    val minute: Int,
    val createdAtMillis: Long,
    val scheduledAtMillis: Long,
    val status: ScheduledUploadStatus = ScheduledUploadStatus.SCHEDULED
)

object ScheduledUploadHelper {
    const val MIN_DAYS = 1
    const val MAX_DAYS = 90
    val QUICK_DAY_PRESETS = listOf(1, 7, 14, 30, 60, 90)
    val QUICK_HOUR_PRESETS = listOf(9, 12, 18, 21)

    fun clampDays(days: Int): Int = days.coerceIn(MIN_DAYS, MAX_DAYS)

    fun validateDays(days: Int): String? = when {
        days < MIN_DAYS -> "Schedule must be at least $MIN_DAYS day ahead."
        days > MAX_DAYS -> "Schedule cannot exceed $MAX_DAYS days maximum."
        else -> null
    }

    fun computeScheduledAtMillis(
        nowMillis: Long,
        daysAhead: Int,
        hourOfDay: Int = 9,
        minute: Int = 0
    ): Long {
        val clamped = clampDays(daysAhead)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, clamped)
            set(Calendar.HOUR_OF_DAY, hourOfDay.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun formatScheduledDateTime(scheduledAtMillis: Long): String {
        val fmt = SimpleDateFormat("EEE, MMM d, yyyy 'at' HH:mm", Locale.getDefault())
        return fmt.format(Date(scheduledAtMillis))
    }

    fun formatDaysSummary(daysAhead: Int): String {
        val d = clampDays(daysAhead)
        return if (d == 1) "in 1 day" else "in $d days"
    }

    fun formatHourMinute(hourOfDay: Int, minute: Int = 0): String =
        String.format(Locale.US, "%02d:%02d", hourOfDay.coerceIn(0, 23), minute.coerceIn(0, 59))
}

class ScheduledUploadStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _items = MutableStateFlow(loadItems())
    val items: StateFlow<List<ScheduledUploadItem>> = _items.asStateFlow()

    fun scheduleUpload(ownerId: String, input: ScheduledUploadInput): ScheduledUploadItem {
        val clampedDays = ScheduledUploadHelper.clampDays(input.daysAhead)
        val now = System.currentTimeMillis()
        val item = ScheduledUploadItem(
            id = UUID.randomUUID().toString(),
            ownerId = ownerId.ifBlank { "default" },
            kind = input.kind,
            caption = input.caption.trim(),
            location = input.location.trim(),
            mediaKey = input.mediaKey,
            videoUrl = input.videoUrl,
            externalSource = input.externalSource,
            externalUrl = input.externalUrl,
            daysAhead = clampedDays,
            hourOfDay = input.hourOfDay.coerceIn(0, 23),
            minute = input.minute.coerceIn(0, 59),
            createdAtMillis = now,
            scheduledAtMillis = ScheduledUploadHelper.computeScheduledAtMillis(
                nowMillis = now,
                daysAhead = clampedDays,
                hourOfDay = input.hourOfDay,
                minute = input.minute
            ),
            status = ScheduledUploadStatus.SCHEDULED
        )
        val updated = listOf(item) + _items.value
        _items.value = updated
        saveItems(updated)
        return item
    }

    fun updateStatus(id: String, status: ScheduledUploadStatus) {
        val updated = _items.value.map { if (it.id == id) it.copy(status = status) else it }
        _items.value = updated
        saveItems(updated)
    }

    fun removeItem(id: String) {
        val updated = _items.value.filterNot { it.id == id }
        _items.value = updated
        saveItems(updated)
    }

    private fun loadItems(): List<ScheduledUploadItem> {
        val raw = prefs.getString(KEY_ITEMS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val kind = runCatching {
                        ScheduledUploadKind.valueOf(obj.optString("kind"))
                    }.getOrDefault(ScheduledUploadKind.PHOTO)
                    val status = runCatching {
                        ScheduledUploadStatus.valueOf(obj.optString("status"))
                    }.getOrDefault(ScheduledUploadStatus.SCHEDULED)
                    add(
                        ScheduledUploadItem(
                            id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                            ownerId = obj.optString("ownerId"),
                            kind = kind,
                            caption = obj.optString("caption"),
                            location = obj.optString("location"),
                            mediaKey = obj.optString("mediaKey"),
                            videoUrl = obj.optString("videoUrl"),
                            externalSource = obj.optString("externalSource"),
                            externalUrl = obj.optString("externalUrl"),
                            daysAhead = ScheduledUploadHelper.clampDays(obj.optInt("daysAhead", 1)),
                            hourOfDay = obj.optInt("hourOfDay", 9).coerceIn(0, 23),
                            minute = obj.optInt("minute", 0).coerceIn(0, 59),
                            createdAtMillis = obj.optLong("createdAtMillis", 0L),
                            scheduledAtMillis = obj.optLong("scheduledAtMillis", 0L),
                            status = status
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveItems(items: List<ScheduledUploadItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("ownerId", item.ownerId)
                    put("kind", item.kind.name)
                    put("caption", item.caption)
                    put("location", item.location)
                    put("mediaKey", item.mediaKey)
                    put("videoUrl", item.videoUrl)
                    put("externalSource", item.externalSource)
                    put("externalUrl", item.externalUrl)
                    put("daysAhead", item.daysAhead)
                    put("hourOfDay", item.hourOfDay)
                    put("minute", item.minute)
                    put("createdAtMillis", item.createdAtMillis)
                    put("scheduledAtMillis", item.scheduledAtMillis)
                    put("status", item.status.name)
                }
            )
        }
        prefs.edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "pixgram_scheduled_uploads"
        private const val KEY_ITEMS = "scheduled_items_v1"
    }
}
