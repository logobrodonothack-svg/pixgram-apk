package com.example.data.local

import android.content.Context
import com.example.data.StarterShowcase
import com.example.data.model.ImportedSoundItem
import com.example.data.model.PostItem
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.Date

data class UploadedMusicTrack(
    val id: String,
    val ownerId: String = "guest",
    val title: String,
    val artistName: String,
    val audioUri: String,
    val fileName: String = "",
    val coverImageKey: String = "",
    val lyrics: String = "",
    val durationMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis()
) {
    fun toImportedSoundItem(): ImportedSoundItem = ImportedSoundItem(
        id = id,
        soundId = id,
        title = title,
        artistName = artistName.ifBlank { "creator" },
        source = PostItem.SOUND_AUDIO,
        externalUrl = "",
        previewUrl = audioUri,
        artworkKey = coverImageKey.ifBlank { StarterShowcase.ASSET_NEON },
        lyrics = lyrics,
        durationMs = durationMs,
        createdAt = Timestamp(Date(createdAtMs))
    )

    fun toShareableText(): String = buildString {
        appendLine(title)
        if (artistName.isNotBlank()) appendLine("by $artistName")
        val dur = UploadedMusicHelper.formatDuration(durationMs)
        if (dur.isNotEmpty()) appendLine("Duration: $dur")
        if (lyrics.isNotBlank()) {
            appendLine()
            appendLine(lyrics.trim())
        }
    }.trim()
}

object UploadedMusicHelper {
    const val MAX_TITLE_LENGTH = 120
    const val MAX_ARTIST_LENGTH = 80
    const val MAX_LYRICS_LENGTH = 10_000

    fun validate(title: String, audioUri: String, isEditing: Boolean = false): String? {
        if (!isEditing && audioUri.isBlank()) {
            return "Choose an audio file to upload."
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return "Add a song title."
        }
        if (cleanTitle.length > MAX_TITLE_LENGTH) {
            return "Title must be $MAX_TITLE_LENGTH characters or fewer."
        }
        return null
    }

    fun normalizeTitle(rawTitle: String, fallbackFileName: String = ""): String {
        val cleaned = rawTitle.trim().take(MAX_TITLE_LENGTH)
        if (cleaned.isNotEmpty()) return cleaned
        val fromFile = fallbackFileName.substringBeforeLast(".").trim().take(MAX_TITLE_LENGTH)
        return fromFile.ifEmpty { "Untitled Track" }
    }

    fun sanitizeLyrics(rawLyrics: String): String =
        rawLyrics.replace("\r\n", "\n").trim().take(MAX_LYRICS_LENGTH)

    fun formatDuration(durationMs: Long): String {
        if (durationMs <= 0L) return ""
        val totalSeconds = durationMs / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return "%d:%02d".format(minutes, seconds)
    }

    fun mergeWithFirestoreSounds(
        localTracks: List<UploadedMusicTrack>,
        remoteSounds: List<ImportedSoundItem>
    ): List<ImportedSoundItem> {
        val remoteById = remoteSounds.associateBy { it.soundId.ifBlank { it.id } }
        val mergedFromLocal = localTracks.map { local ->
            val remote = remoteById[local.id]
            if (remote != null) {
                remote.copy(
                    artworkKey = local.coverImageKey.ifBlank { remote.artworkKey },
                    lyrics = local.lyrics.ifBlank { remote.lyrics },
                    durationMs = if (local.durationMs > 0L) local.durationMs else remote.durationMs,
                    previewUrl = local.audioUri.ifBlank { remote.previewUrl }
                )
            } else {
                local.toImportedSoundItem()
            }
        }
        val localIds = localTracks.map { it.id }.toSet()
        val remoteOnly = remoteSounds.filterNot { (it.soundId.ifBlank { it.id }) in localIds }
        return (mergedFromLocal + remoteOnly).distinctBy { it.soundId.ifBlank { it.id } }
    }
}

class UploadedMusicStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _tracks = MutableStateFlow(loadTracks())
    val tracks: StateFlow<List<UploadedMusicTrack>> = _tracks.asStateFlow()

    fun tracksForOwner(ownerId: String): List<UploadedMusicTrack> {
        val target = ownerId.ifBlank { "guest" }
        return _tracks.value.filter { it.ownerId == target }
    }

    fun upsertTrack(track: UploadedMusicTrack): UploadedMusicTrack {
        val cleanTrack = track.copy(
            title = UploadedMusicHelper.normalizeTitle(track.title, track.fileName),
            artistName = track.artistName.trim().take(UploadedMusicHelper.MAX_ARTIST_LENGTH),
            lyrics = UploadedMusicHelper.sanitizeLyrics(track.lyrics)
        )
        val updated = (listOf(cleanTrack) + _tracks.value.filterNot { it.id == cleanTrack.id })
            .sortedByDescending { it.createdAtMs }
            .take(100)
        persistTracks(updated)
        _tracks.value = updated
        return cleanTrack
    }

    fun deleteTrack(trackId: String) {
        val updated = _tracks.value.filterNot { it.id == trackId }
        persistTracks(updated)
        _tracks.value = updated
    }

    private fun loadTracks(): List<UploadedMusicTrack> {
        val raw = prefs.getString(KEY_TRACKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val title = obj.optString("title").trim()
                    if (id.isEmpty() || title.isEmpty()) continue
                    add(
                        UploadedMusicTrack(
                            id = id,
                            ownerId = obj.optString("ownerId", "guest").ifBlank { "guest" },
                            title = title,
                            artistName = obj.optString("artistName", ""),
                            audioUri = obj.optString("audioUri", ""),
                            fileName = obj.optString("fileName", ""),
                            coverImageKey = obj.optString("coverImageKey", ""),
                            lyrics = obj.optString("lyrics", ""),
                            durationMs = obj.optLong("durationMs", 0L),
                            createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistTracks(tracks: List<UploadedMusicTrack>) {
        val array = JSONArray()
        tracks.forEach { t ->
            array.put(
                JSONObject().apply {
                    put("id", t.id)
                    put("ownerId", t.ownerId)
                    put("title", t.title)
                    put("artistName", t.artistName)
                    put("audioUri", t.audioUri)
                    put("fileName", t.fileName)
                    put("coverImageKey", t.coverImageKey)
                    put("lyrics", t.lyrics)
                    put("durationMs", t.durationMs)
                    put("createdAtMs", t.createdAtMs)
                }
            )
        }
        prefs.edit().putString(KEY_TRACKS, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "pixgram_uploaded_music"
        private const val KEY_TRACKS = "uploaded_tracks_v1"
    }
}
