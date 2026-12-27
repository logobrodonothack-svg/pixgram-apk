package com.example.data.model

import android.graphics.Bitmap
import org.json.JSONArray
import org.json.JSONObject

enum class AiStudioTool(val label: String, val testTagSuffix: String) {
    VIDEO("AI Video", "video"),
    IMAGE("AI Image", "image"),
    LYRICS("AI Lyrics", "lyrics"),
    POST("AI Post", "post")
}

enum class AiAspectRatio(
    val label: String,
    val ratio: Float,
    val shortDescription: String,
    val platformHint: String,
    val widthUnits: Int,
    val heightUnits: Int
) {
    SQUARE(
        label = "1:1",
        ratio = 1f,
        shortDescription = "Square",
        platformHint = "Feed Post / Album Art",
        widthUnits = 1,
        heightUnits = 1
    ),
    LANDSCAPE(
        label = "16:9",
        ratio = 16f / 9f,
        shortDescription = "Landscape",
        platformHint = "Widescreen / YouTube",
        widthUnits = 16,
        heightUnits = 9
    ),
    PORTRAIT(
        label = "9:16",
        ratio = 9f / 16f,
        shortDescription = "Vertical",
        platformHint = "Shorts / Reels / Story",
        widthUnits = 9,
        heightUnits = 16
    );

    companion object {
        fun fromLabel(raw: String?): AiAspectRatio {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull { it.label == normalized || it.name.equals(normalized, ignoreCase = true) }
                ?: SQUARE
        }
    }
}

sealed interface AiGenState<out T> {
    data object Idle : AiGenState<Nothing>
    data class Loading(val statusLabel: String) : AiGenState<Nothing>
    data class Streaming(val partialText: String) : AiGenState<Nothing>
    data class Success<T>(val data: T) : AiGenState<T>
    data class Error(val message: String) : AiGenState<Nothing>
}

data class AiVideoScene(
    val sceneNumber: Int,
    val durationSec: Int,
    val cameraMove: String,
    val visualPrompt: String,
    val narration: String
)

data class AiVideoStoryboard(
    val title: String,
    val hook: String,
    val style: String,
    val aspectRatio: AiAspectRatio,
    val totalDurationSec: Int,
    val musicMood: String,
    val caption: String,
    val hashtags: List<String>,
    val scenes: List<AiVideoScene>
) {
    fun toShareableText(): String = buildString {
        appendLine("$title (${aspectRatio.label} • ${totalDurationSec}s)")
        appendLine("Style: $style • Music mood: $musicMood")
        if (hook.isNotBlank()) appendLine("Hook: $hook")
        appendLine()
        scenes.forEach { scene ->
            appendLine("Scene ${scene.sceneNumber} (${scene.durationSec}s) — ${scene.cameraMove}")
            appendLine("Visual: ${scene.visualPrompt}")
            if (scene.narration.isNotBlank()) appendLine("Voiceover: ${scene.narration}")
            appendLine()
        }
        if (caption.isNotBlank()) appendLine(caption)
        if (hashtags.isNotEmpty()) appendLine(hashtags.joinToString(" ") { if (it.startsWith("#")) it else "#$it" })
    }.trim()
}

data class AiGeneratedImage(
    val prompt: String,
    val style: String,
    val aspectRatio: AiAspectRatio,
    val bitmap: Bitmap
)

data class AiLyricsSection(
    val label: String,
    val lines: List<String>
)

data class AiSongLyrics(
    val title: String,
    val genre: String,
    val mood: String,
    val bpm: Int,
    val keySignature: String,
    val hookLine: String,
    val aspectRatio: AiAspectRatio,
    val sections: List<AiLyricsSection>
) {
    fun toShareableText(): String = buildString {
        appendLine(title)
        appendLine("$genre • $mood • ${bpm} BPM • Key of $keySignature (${aspectRatio.label})")
        appendLine()
        sections.forEach { section ->
            appendLine("[${section.label}]")
            section.lines.forEach { line -> appendLine(line) }
            appendLine()
        }
    }.trim()

    fun featuredCardLines(maxLines: Int = 6): List<String> {
        val chorus = sections.firstOrNull { it.label.contains("chorus", ignoreCase = true) }
        val pool = chorus?.lines?.takeIf { it.isNotEmpty() }
            ?: sections.firstOrNull()?.lines.orEmpty()
        return pool.filter { it.isNotBlank() }.take(maxLines)
    }
}

enum class AiPostMode {
    SINGLE,
    HISTORICAL_SERIES
}

data class AiPostDateEntry(
    val index: Int,
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val originalLabel: String,
    val originalJdn: Int,
    val offsetDays: Int,
    val shiftedLabel: String,
    val shiftedJdn: Int,
    val originalHijriLabel: String,
    val shiftedHijriLabel: String,
    val daysSincePrevious: Int
) {
    val activeLabel: String get() = if (offsetDays == 0) originalLabel else shiftedLabel
    val activeHijriLabel: String get() = if (offsetDays == 0) originalHijriLabel else shiftedHijriLabel
    val offsetBadgeLabel: String
        get() = when {
            offsetDays == 0 -> "No offset"
            offsetDays > 0 -> "+$offsetDays days"
            else -> "$offsetDays days"
        }
}

data class AiPostCard(
    val title: String,
    val hook: String,
    val caption: String,
    val hashtags: List<String>,
    val callToAction: String,
    val visualPrompt: String,
    val tone: String,
    val dateLabel: String,
    val offsetLabel: String,
    val hijriLabel: String,
    val aspectRatio: AiAspectRatio
) {
    fun formattedHashtags(): String =
        hashtags.joinToString(" ") { tag ->
            val clean = tag.trim()
            if (clean.startsWith("#")) clean else "#$clean"
        }

    fun toComposerCaption(): String = buildString {
        if (dateLabel.isNotBlank()) {
            append(dateLabel)
            if (offsetLabel.isNotBlank() && offsetLabel != "No offset") append(" ($offsetLabel)")
            if (hijriLabel.isNotBlank()) append(" • $hijriLabel")
            appendLine()
            appendLine()
        }
        if (hook.isNotBlank()) {
            appendLine(hook)
            appendLine()
        }
        appendLine(caption)
        if (callToAction.isNotBlank()) {
            appendLine()
            appendLine(callToAction)
        }
        if (hashtags.isNotEmpty()) {
            appendLine()
            append(formattedHashtags())
        }
    }.trim()

    fun toShareableText(): String = buildString {
        appendLine(title)
        val metaParts = listOfNotNull(
            dateLabel.takeIf { it.isNotBlank() },
            offsetLabel.takeIf { it.isNotBlank() && it != "No offset" },
            hijriLabel.takeIf { it.isNotBlank() },
            aspectRatio.label,
            tone.takeIf { it.isNotBlank() }
        )
        if (metaParts.isNotEmpty()) appendLine(metaParts.joinToString(" • "))
        appendLine()
        appendLine(toComposerCaption())
        if (visualPrompt.isNotBlank()) {
            appendLine()
            appendLine("Visual idea: $visualPrompt")
        }
    }.trim()
}

data class AiPostSeriesPlan(
    val seriesTitle: String,
    val overview: String,
    val tone: String,
    val offsetDays: Int,
    val aspectRatio: AiAspectRatio,
    val posts: List<AiPostCard>
) {
    fun toShareableText(): String = buildString {
        appendLine(seriesTitle)
        appendLine("${posts.size} posts • ${aspectRatio.label} • Offset: ${if (offsetDays > 0) "+$offsetDays" else "$offsetDays"} days • Tone: $tone")
        if (overview.isNotBlank()) {
            appendLine()
            appendLine(overview)
        }
        appendLine()
        posts.forEachIndexed { idx, post ->
            appendLine("--- Post ${idx + 1}: ${post.dateLabel} ---")
            if (post.hijriLabel.isNotBlank()) appendLine(post.hijriLabel)
            appendLine(post.title)
            if (post.hook.isNotBlank()) appendLine("Hook: ${post.hook}")
            appendLine(post.caption)
            if (post.hashtags.isNotEmpty()) appendLine(post.formattedHashtags())
            appendLine()
        }
    }.trim()
}

object AiPostSchedulePreset {
    const val DEFAULT_OFFSET_DAYS = -68

    private val shortMonths = listOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    // Exact 10 milestone dates requested by the user (0921–0922 CE)
    val baseDateSpecs: List<Triple<Int, Int, Int>> = listOf(
        Triple(921, 1, 30),
        Triple(921, 3, 1),
        Triple(921, 5, 30),
        Triple(921, 8, 30),
        Triple(921, 10, 30),
        Triple(921, 12, 30),
        Triple(922, 1, 30),
        Triple(922, 3, 1),
        Triple(922, 4, 1),
        Triple(922, 5, 30)
    )

    fun formatCivilShortPadded(year: Int, monthOneBased: Int, day: Int): String {
        val m = shortMonths[(monthOneBased - 1).coerceIn(0, 11)]
        val y = year.toString().padStart(4, '0')
        return "$day $m $y"
    }

    fun buildSchedule(
        offsetDays: Int = DEFAULT_OFFSET_DAYS,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): List<AiPostDateEntry> {
        var previousJdn: Int? = null
        return baseDateSpecs.mapIndexed { idx, (year, month, day) ->
            val origJdn = HijriCalendarConverter.toJulianDay(year, month, day, system)
            val shiftedJdn = origJdn + offsetDays
            val shiftedCivil = HijriCalendarConverter.jdnToCivil(shiftedJdn, system)
            val origHijri = HijriCalendarConverter.julianDayToHijri(origJdn)
            val shiftedHijri = HijriCalendarConverter.julianDayToHijri(shiftedJdn)
            val delta = previousJdn?.let { origJdn - it } ?: 0
            previousJdn = origJdn
            AiPostDateEntry(
                index = idx,
                year = year,
                monthOneBased = month,
                day = day,
                originalLabel = formatCivilShortPadded(year, month, day),
                originalJdn = origJdn,
                offsetDays = offsetDays,
                shiftedLabel = formatCivilShortPadded(
                    shiftedCivil.year,
                    shiftedCivil.monthOneBased,
                    shiftedCivil.day
                ),
                shiftedJdn = shiftedJdn,
                originalHijriLabel = origHijri.formatFull(),
                shiftedHijriLabel = shiftedHijri.formatFull(),
                daysSincePrevious = delta
            )
        }
    }

    fun totalSpanDays(system: CivilCalendarSystem = CivilCalendarSystem.JULIAN): Int {
        val first = baseDateSpecs.first()
        val last = baseDateSpecs.last()
        val startJdn = HijriCalendarConverter.toJulianDay(first.first, first.second, first.third, system)
        val endJdn = HijriCalendarConverter.toJulianDay(last.first, last.second, last.third, system)
        return endJdn - startJdn
    }

    fun formatScheduleSummary(
        offsetDays: Int = DEFAULT_OFFSET_DAYS,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): String {
        val entries = buildSchedule(offsetDays, system)
        val offsetTag = if (offsetDays > 0) "+$offsetDays days" else "$offsetDays days"
        return buildString {
            appendLine("AI Post Schedule • ${system.label} • Offset: $offsetTag")
            entries.forEachIndexed { idx, e ->
                appendLine(
                    "${idx + 1}. ${e.originalLabel} (${e.originalHijriLabel})" +
                        if (offsetDays != 0) " → ${e.shiftedLabel} (${e.shiftedHijriLabel})" else ""
                )
            }
        }.trim()
    }
}

object AiStudioPresets {
    val videoStyles = listOf(
        "Cinematic",
        "Travel Vlog",
        "Product Ad",
        "Music Visual",
        "Documentary",
        "Anime"
    )

    val imageStyles = listOf(
        "Photorealistic",
        "Cinematic",
        "Anime",
        "3D Render",
        "Neon Cyberpunk",
        "Watercolor",
        "Retro Film",
        "Minimalist"
    )

    val lyricGenres = listOf(
        "Pop",
        "Hip-Hop",
        "R&B",
        "Lo-Fi",
        "Rock",
        "EDM",
        "Country",
        "Indie"
    )

    val lyricMoods = listOf(
        "Uplifting",
        "Chill",
        "Nostalgic",
        "Romantic",
        "Energetic",
        "Dreamy"
    )

    val postTones = listOf(
        "Storytelling",
        "Historical",
        "Educational",
        "Inspirational",
        "Bold",
        "Minimal"
    )

    fun validatePrompt(prompt: String, minLength: Int = 3): String? {
        val cleaned = prompt.trim()
        if (cleaned.isEmpty()) return "Enter a prompt to generate."
        if (cleaned.length < minLength) return "Describe your idea in a few more characters."
        return null
    }

    fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val fenceStripped = trimmed
            .removePrefix("```json")
            .removePrefix("```JSON")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = fenceStripped.indexOf('{')
        val end = fenceStripped.lastIndexOf('}')
        return if (start in 0 until end) {
            fenceStripped.substring(start, end + 1)
        } else {
            fenceStripped
        }
    }

    fun parseVideoStoryboard(
        rawJson: String,
        fallbackStyle: String,
        aspectRatio: AiAspectRatio
    ): AiVideoStoryboard {
        val obj = JSONObject(extractJsonObject(rawJson))
        val scenesArray = obj.optJSONArray("scenes") ?: JSONArray()
        val scenes = buildList {
            for (i in 0 until scenesArray.length()) {
                val item = scenesArray.optJSONObject(i) ?: continue
                add(
                    AiVideoScene(
                        sceneNumber = item.optInt("sceneNumber", i + 1).coerceAtLeast(1),
                        durationSec = item.optInt("durationSec", 4).coerceIn(1, 30),
                        cameraMove = item.optString("cameraMove").ifBlank { "Slow push-in" },
                        visualPrompt = item.optString("visualPrompt").ifBlank { "Dynamic opening frame" },
                        narration = item.optString("narration").trim()
                    )
                )
            }
        }
        val tagsArray = obj.optJSONArray("hashtags") ?: JSONArray()
        val hashtags = buildList {
            for (i in 0 until tagsArray.length()) {
                val tag = tagsArray.optString(i).trim()
                if (tag.isNotEmpty()) add(tag)
            }
        }
        val total = obj.optInt("totalDurationSec", scenes.sumOf { it.durationSec }.coerceAtLeast(12))
            .coerceIn(5, 180)
        return AiVideoStoryboard(
            title = obj.optString("title").ifBlank { "Untitled Video Concept" },
            hook = obj.optString("hook").trim(),
            style = obj.optString("style").ifBlank { fallbackStyle },
            aspectRatio = aspectRatio,
            totalDurationSec = total,
            musicMood = obj.optString("musicMood").ifBlank { "Ambient cinematic" },
            caption = obj.optString("caption").trim(),
            hashtags = hashtags,
            scenes = scenes
        )
    }

    fun parseSongLyrics(
        rawJson: String,
        fallbackGenre: String,
        fallbackMood: String,
        aspectRatio: AiAspectRatio
    ): AiSongLyrics {
        val obj = JSONObject(extractJsonObject(rawJson))
        val sectionsArray = obj.optJSONArray("sections") ?: JSONArray()
        val sections = buildList {
            for (i in 0 until sectionsArray.length()) {
                val item = sectionsArray.optJSONObject(i) ?: continue
                val linesArray = item.optJSONArray("lines") ?: JSONArray()
                val lines = buildList {
                    for (j in 0 until linesArray.length()) {
                        val line = linesArray.optString(j).trim()
                        if (line.isNotEmpty()) add(line)
                    }
                }
                if (lines.isNotEmpty()) {
                    add(
                        AiLyricsSection(
                            label = item.optString("label").ifBlank { "Section ${i + 1}" },
                            lines = lines
                        )
                    )
                }
            }
        }
        return AiSongLyrics(
            title = obj.optString("title").ifBlank { "Untitled Track" },
            genre = obj.optString("genre").ifBlank { fallbackGenre },
            mood = obj.optString("mood").ifBlank { fallbackMood },
            bpm = obj.optInt("bpm", 110).coerceIn(50, 200),
            keySignature = obj.optString("keySignature").ifBlank { "C Major" },
            hookLine = obj.optString("hookLine").trim(),
            aspectRatio = aspectRatio,
            sections = sections
        )
    }

    private fun parsePostObject(
        obj: JSONObject,
        fallbackTone: String,
        fallbackDateLabel: String,
        fallbackOffsetLabel: String,
        fallbackHijriLabel: String,
        aspectRatio: AiAspectRatio
    ): AiPostCard {
        val tagsArray = obj.optJSONArray("hashtags") ?: JSONArray()
        val hashtags = buildList {
            for (i in 0 until tagsArray.length()) {
                val tag = tagsArray.optString(i).trim()
                if (tag.isNotEmpty()) add(tag)
            }
        }
        return AiPostCard(
            title = obj.optString("title").ifBlank { "Untitled AI Post" },
            hook = obj.optString("hook").trim(),
            caption = obj.optString("caption").trim(),
            hashtags = hashtags,
            callToAction = obj.optString("callToAction").trim(),
            visualPrompt = obj.optString("visualPrompt").trim(),
            tone = obj.optString("tone").ifBlank { fallbackTone },
            dateLabel = obj.optString("dateLabel").ifBlank { fallbackDateLabel },
            offsetLabel = obj.optString("offsetLabel").ifBlank { fallbackOffsetLabel },
            hijriLabel = obj.optString("hijriLabel").ifBlank { fallbackHijriLabel },
            aspectRatio = aspectRatio
        )
    }

    fun parseGeneratedPost(
        rawJson: String,
        fallbackTone: String,
        fallbackDateLabel: String,
        fallbackOffsetLabel: String,
        fallbackHijriLabel: String,
        aspectRatio: AiAspectRatio
    ): AiPostCard {
        val obj = JSONObject(extractJsonObject(rawJson))
        return parsePostObject(
            obj = obj,
            fallbackTone = fallbackTone,
            fallbackDateLabel = fallbackDateLabel,
            fallbackOffsetLabel = fallbackOffsetLabel,
            fallbackHijriLabel = fallbackHijriLabel,
            aspectRatio = aspectRatio
        )
    }

    fun parsePostSeries(
        rawJson: String,
        fallbackTone: String,
        offsetDays: Int,
        schedule: List<AiPostDateEntry>,
        aspectRatio: AiAspectRatio
    ): AiPostSeriesPlan {
        val obj = JSONObject(extractJsonObject(rawJson))
        val postsArray = obj.optJSONArray("posts") ?: JSONArray()
        val posts = buildList {
            for (i in 0 until postsArray.length()) {
                val item = postsArray.optJSONObject(i) ?: continue
                val dateEntry = schedule.getOrNull(i)
                val offsetLabel = when {
                    offsetDays == 0 -> "No offset"
                    offsetDays > 0 -> "+$offsetDays days"
                    else -> "$offsetDays days"
                }
                add(
                    parsePostObject(
                        obj = item,
                        fallbackTone = fallbackTone,
                        fallbackDateLabel = dateEntry?.activeLabel.orEmpty(),
                        fallbackOffsetLabel = offsetLabel,
                        fallbackHijriLabel = dateEntry?.activeHijriLabel.orEmpty(),
                        aspectRatio = aspectRatio
                    )
                )
            }
        }
        return AiPostSeriesPlan(
            seriesTitle = obj.optString("seriesTitle").ifBlank { "AI Post Series (0921–0922)" },
            overview = obj.optString("overview").trim(),
            tone = obj.optString("tone").ifBlank { fallbackTone },
            offsetDays = offsetDays,
            aspectRatio = aspectRatio,
            posts = posts
        )
    }
}
