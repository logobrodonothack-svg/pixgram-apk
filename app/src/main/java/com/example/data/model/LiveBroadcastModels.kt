package com.example.data.model

import java.util.Locale

enum class LiveBroadcastMode(val label: String, val badgeLabel: String) {
    CAMERA("Go Live Camera", "LIVE"),
    SCREEN("Go Live Screen Broadcast", "LIVE SCREEN")
}

enum class LiveAudience(val label: String) {
    PUBLIC("Public"),
    FOLLOWERS("Followers"),
    UNLISTED("Unlisted")
}

enum class LiveBroadcastStage {
    SETUP,
    LIVE,
    ENDED
}

data class LiveHostNote(
    val id: String,
    val authorHandle: String,
    val text: String,
    val elapsedMillis: Long
)

data class LiveBroadcastSummary(
    val mode: LiveBroadcastMode,
    val title: String,
    val description: String,
    val audience: LiveAudience,
    val durationMillis: Long,
    val resolutionLabel: String,
    val framesCaptured: Long,
    val notesCount: Int,
    val isMicMutedAtEnd: Boolean
)

object LiveBroadcastHelper {
    const val MAX_TITLE_LENGTH = 80
    const val MAX_DESCRIPTION_LENGTH = 240
    const val MAX_NOTE_LENGTH = 160

    fun formatDuration(durationMillis: Long): String {
        val totalSeconds = (durationMillis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return if (hours > 0L) {
            String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.US, "%02d:%02d", minutes, seconds)
        }
    }

    fun normalizeTitle(rawTitle: String, mode: LiveBroadcastMode): String {
        val trimmed = rawTitle.trim().take(MAX_TITLE_LENGTH)
        return trimmed.ifEmpty {
            when (mode) {
                LiveBroadcastMode.CAMERA -> "Live Camera Broadcast"
                LiveBroadcastMode.SCREEN -> "Live Screen Broadcast"
            }
        }
    }

    fun validateSetup(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Enter a title for your broadcast."
            trimmed.length > MAX_TITLE_LENGTH -> "Title must be $MAX_TITLE_LENGTH characters or fewer."
            else -> null
        }
    }

    fun resolutionLabelFor(widthPx: Int, heightPx: Int): String {
        if (widthPx <= 0 || heightPx <= 0) return "—"
        return "${widthPx}×${heightPx}"
    }

    fun buildShareMessage(summary: LiveBroadcastSummary): String = buildString {
        val modeTag = if (summary.mode == LiveBroadcastMode.CAMERA) "Go Live Camera" else "Go Live Screen Broadcast"
        appendLine("🔴 $modeTag • ${summary.title}")
        if (summary.description.isNotBlank()) {
            appendLine(summary.description.trim())
        }
        append("Duration: ${formatDuration(summary.durationMillis)} • Audience: ${summary.audience.label}")
        if (summary.resolutionLabel != "—") {
            append(" • ${summary.resolutionLabel}")
        }
    }
}
