package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AiAspectRatio
import com.example.data.model.AiGenState
import com.example.data.model.AiGeneratedImage
import com.example.data.model.AiPostCard
import com.example.data.model.AiPostDateEntry
import com.example.data.model.AiPostSeriesPlan
import com.example.data.model.AiSongLyrics
import com.example.data.model.AiStudioPresets
import com.example.data.model.AiVideoStoryboard
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.AspectRatio
import com.google.firebase.ai.type.ImageConfig
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ImageSize
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiStudioViewModel"
private const val PRIMARY_TEXT_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_TEXT_MODEL = "gemini-3.5-flash-lite"
private const val IMAGE_MODEL_NAME = "gemini-nano-banana-2.1"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val IMAGE_TIMEOUT_MS = 60_000L

class AiStudioViewModel : ViewModel() {

    private val videoStoryboardSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Short catchy video title"),
                "hook" to Schema.string("Opening 3-second attention hook"),
                "style" to Schema.string("Visual style label"),
                "totalDurationSec" to Schema.integer("Total video duration in seconds"),
                "musicMood" to Schema.string("Suggested soundtrack mood"),
                "caption" to Schema.string("Social caption for publishing"),
                "hashtags" to Schema.array(Schema.string("Hashtag without spaces")),
                "scenes" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "sceneNumber" to Schema.integer("1-based scene index"),
                            "durationSec" to Schema.integer("Scene duration in seconds"),
                            "cameraMove" to Schema.string("Camera framing and motion cue"),
                            "visualPrompt" to Schema.string("Detailed visual description for this shot"),
                            "narration" to Schema.string("Voiceover or on-screen subtitle line")
                        ),
                        optionalProperties = listOf("narration")
                    )
                )
            ),
            optionalProperties = listOf("hashtags", "caption", "hook")
        )
    }

    private val lyricsSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Original song title"),
                "genre" to Schema.string("Musical genre"),
                "mood" to Schema.string("Overall emotional mood"),
                "bpm" to Schema.integer("Suggested tempo in BPM"),
                "keySignature" to Schema.string("Musical key e.g. A Minor"),
                "hookLine" to Schema.string("Single most memorable lyric line for a lyric card"),
                "sections" to Schema.array(
                    Schema.obj(
                        properties = mapOf(
                            "label" to Schema.string("Section label such as Verse 1, Chorus, Bridge, Outro"),
                            "lines" to Schema.array(Schema.string("One lyric line"))
                        )
                    )
                )
            ),
            optionalProperties = listOf("keySignature", "hookLine")
        )
    }

    private val postObjectSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string("Short compelling post title"),
                "hook" to Schema.string("Opening scroll-stopping hook line"),
                "caption" to Schema.string("Engaging social post body caption"),
                "hashtags" to Schema.array(Schema.string("Hashtag without spaces")),
                "callToAction" to Schema.string("Short reader call to action"),
                "visualPrompt" to Schema.string("Detailed visual idea matching the chosen aspect ratio"),
                "tone" to Schema.string("Writing tone used"),
                "dateLabel" to Schema.string("Target civil date label if applicable"),
                "offsetLabel" to Schema.string("Applied day offset label such as -68 days"),
                "hijriLabel" to Schema.string("Corresponding Hijri date if provided")
            ),
            optionalProperties = listOf("callToAction", "hashtags", "dateLabel", "offsetLabel", "hijriLabel")
        )
    }

    private val postSeriesSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "seriesTitle" to Schema.string("Overall title for the scheduled post series"),
                "overview" to Schema.string("1-2 sentence overview tying the dates together"),
                "tone" to Schema.string("Overall writing tone"),
                "posts" to Schema.array(postObjectSchema, description = "One post entry per provided schedule date in order")
            ),
            optionalProperties = listOf("overview")
        )
    }

    private val primaryVideoModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = videoStoryboardSchema
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackVideoModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = videoStoryboardSchema
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val primaryLyricsModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = lyricsSchema
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackLyricsModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = lyricsSchema
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val primaryPostModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = postObjectSchema
                maxOutputTokens = 4096
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackPostModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = postObjectSchema
                maxOutputTokens = 4096
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val primaryPostSeriesModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = postSeriesSchema
                maxOutputTokens = 8192
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            }
        )
    }

    private val fallbackPostSeriesModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_TEXT_MODEL,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = postSeriesSchema
                maxOutputTokens = 8192
                thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            }
        )
    }

    private val imageModels = mutableMapOf<AiAspectRatio, GenerativeModel>()

    private fun imageModelFor(ratio: AiAspectRatio): GenerativeModel =
        imageModels.getOrPut(ratio) {
            val sdkRatio = when (ratio) {
                AiAspectRatio.SQUARE -> AspectRatio.SQUARE_1x1
                AiAspectRatio.LANDSCAPE -> AspectRatio.LANDSCAPE_16x9
                AiAspectRatio.PORTRAIT -> AspectRatio.PORTRAIT_9x16
            }
            val config = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
                imageConfig = ImageConfig.builder()
                    .setAspectRatio(sdkRatio)
                    .setImageSize(ImageSize.SIZE_1K)
                    .build()
            }
            Firebase.ai.generativeModel(
                modelName = IMAGE_MODEL_NAME,
                generationConfig = config
            )
        }

    private val _videoStoryboardState = MutableStateFlow<AiGenState<AiVideoStoryboard>>(AiGenState.Idle)
    val videoStoryboardState: StateFlow<AiGenState<AiVideoStoryboard>> = _videoStoryboardState.asStateFlow()

    private val _videoKeyframeState = MutableStateFlow<AiGenState<AiGeneratedImage>>(AiGenState.Idle)
    val videoKeyframeState: StateFlow<AiGenState<AiGeneratedImage>> = _videoKeyframeState.asStateFlow()

    private val _imageGenState = MutableStateFlow<AiGenState<AiGeneratedImage>>(AiGenState.Idle)
    val imageGenState: StateFlow<AiGenState<AiGeneratedImage>> = _imageGenState.asStateFlow()

    private val _lyricsState = MutableStateFlow<AiGenState<AiSongLyrics>>(AiGenState.Idle)
    val lyricsState: StateFlow<AiGenState<AiSongLyrics>> = _lyricsState.asStateFlow()

    private val _lyricsCoverState = MutableStateFlow<AiGenState<AiGeneratedImage>>(AiGenState.Idle)
    val lyricsCoverState: StateFlow<AiGenState<AiGeneratedImage>> = _lyricsCoverState.asStateFlow()

    private val _postState = MutableStateFlow<AiGenState<AiPostCard>>(AiGenState.Idle)
    val postState: StateFlow<AiGenState<AiPostCard>> = _postState.asStateFlow()

    private val _postSeriesState = MutableStateFlow<AiGenState<AiPostSeriesPlan>>(AiGenState.Idle)
    val postSeriesState: StateFlow<AiGenState<AiPostSeriesPlan>> = _postSeriesState.asStateFlow()

    private val _postCoverState = MutableStateFlow<AiGenState<AiGeneratedImage>>(AiGenState.Idle)
    val postCoverState: StateFlow<AiGenState<AiGeneratedImage>> = _postCoverState.asStateFlow()

    private var videoJob: Job? = null
    private var videoKeyframeJob: Job? = null
    private var imageJob: Job? = null
    private var lyricsJob: Job? = null
    private var lyricsCoverJob: Job? = null
    private var postJob: Job? = null
    private var postSeriesJob: Job? = null
    private var postCoverJob: Job? = null

    fun generateVideoConcept(
        prompt: String,
        style: String,
        aspectRatio: AiAspectRatio
    ) {
        val validationError = AiStudioPresets.validatePrompt(prompt)
        if (validationError != null) {
            _videoStoryboardState.value = AiGenState.Error(validationError)
            return
        }
        val cleanedPrompt = prompt.trim()
        videoJob?.cancel()
        videoKeyframeJob?.cancel()

        videoJob = viewModelScope.launch {
            _videoStoryboardState.value = AiGenState.Loading("Directing ${aspectRatio.label} storyboard…")
            _videoKeyframeState.value = AiGenState.Loading("Rendering ${aspectRatio.label} keyframe (30–60s)…")

            val scriptPrompt = buildString {
                appendLine("Create a shot-by-shot video production storyboard tailored for a ${aspectRatio.label} (${aspectRatio.shortDescription}, ${aspectRatio.platformHint}) video.")
                appendLine("Style: $style")
                appendLine("Concept: $cleanedPrompt")
                appendLine("Provide 4 concise sequential scenes totaling 16 to 24 seconds with specific camera moves, rich visual prompts suitable for the ${aspectRatio.label} framing, and crisp voiceover/subtitle lines.")
                appendLine("Return ONLY JSON matching the schema.")
            }

            try {
                val rawJson = runTextWithFailover(
                    primary = primaryVideoModel,
                    fallback = fallbackVideoModel,
                    prompt = scriptPrompt,
                    onStreamChunk = { partial ->
                        _videoStoryboardState.value = AiGenState.Streaming(partial)
                    }
                )
                val storyboard = AiStudioPresets.parseVideoStoryboard(
                    rawJson = rawJson,
                    fallbackStyle = style,
                    aspectRatio = aspectRatio
                )
                _videoStoryboardState.value = AiGenState.Success(storyboard)

                val keyframePrompt = storyboard.scenes.firstOrNull()?.visualPrompt
                    ?.takeIf { it.isNotBlank() }
                    ?: cleanedPrompt
                launchVideoKeyframeRender(
                    prompt = "$keyframePrompt. $style style, composed specifically for ${aspectRatio.label} ${aspectRatio.shortDescription} frame, cinematic lighting, high detail, no text overlays.",
                    style = style,
                    aspectRatio = aspectRatio
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video storyboard generation failed", e)
                val message = formatUserFriendlyError(e, isImage = false)
                _videoStoryboardState.value = AiGenState.Error(message)
                _videoKeyframeState.value = AiGenState.Idle
            }
        }
    }

    fun retryVideoKeyframe(
        prompt: String,
        style: String,
        aspectRatio: AiAspectRatio
    ) {
        val currentStoryboard = (_videoStoryboardState.value as? AiGenState.Success)?.data
        val framePrompt = currentStoryboard?.scenes?.firstOrNull()?.visualPrompt
            ?.takeIf { it.isNotBlank() }
            ?: prompt.trim()
        if (framePrompt.isBlank()) return
        launchVideoKeyframeRender(
            prompt = "$framePrompt. $style style, composed specifically for ${aspectRatio.label} ${aspectRatio.shortDescription} frame, cinematic lighting, high detail, no text overlays.",
            style = style,
            aspectRatio = aspectRatio
        )
    }

    private fun launchVideoKeyframeRender(
        prompt: String,
        style: String,
        aspectRatio: AiAspectRatio
    ) {
        videoKeyframeJob?.cancel()
        videoKeyframeJob = viewModelScope.launch {
            _videoKeyframeState.value = AiGenState.Loading("Rendering ${aspectRatio.label} keyframe (30–60s)…")
            try {
                val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
                    generateImageBitmap(prompt, aspectRatio)
                }
                if (bitmap != null) {
                    _videoKeyframeState.value = AiGenState.Success(
                        AiGeneratedImage(
                            prompt = prompt,
                            style = style,
                            aspectRatio = aspectRatio,
                            bitmap = bitmap
                        )
                    )
                } else {
                    _videoKeyframeState.value = AiGenState.Error("No preview frame was returned by the image model.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video keyframe generation failed", e)
                _videoKeyframeState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = true))
            }
        }
    }

    fun generateImage(
        prompt: String,
        style: String,
        aspectRatio: AiAspectRatio
    ) {
        val validationError = AiStudioPresets.validatePrompt(prompt)
        if (validationError != null) {
            _imageGenState.value = AiGenState.Error(validationError)
            return
        }
        val cleanedPrompt = prompt.trim()
        imageJob?.cancel()
        imageJob = viewModelScope.launch {
            _imageGenState.value = AiGenState.Loading("Generating ${aspectRatio.label} image (may take 30–60s)…")
            val styledPrompt = "$cleanedPrompt. Style: $style. Composed for ${aspectRatio.label} (${aspectRatio.shortDescription}) framing, crisp detail."
            try {
                val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
                    generateImageBitmap(styledPrompt, aspectRatio)
                }
                if (bitmap != null) {
                    _imageGenState.value = AiGenState.Success(
                        AiGeneratedImage(
                            prompt = cleanedPrompt,
                            style = style,
                            aspectRatio = aspectRatio,
                            bitmap = bitmap
                        )
                    )
                } else {
                    _imageGenState.value = AiGenState.Error("No image was returned by the model.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageGenState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = true))
            }
        }
    }

    fun generateLyrics(
        prompt: String,
        genre: String,
        mood: String,
        aspectRatio: AiAspectRatio
    ) {
        val validationError = AiStudioPresets.validatePrompt(prompt)
        if (validationError != null) {
            _lyricsState.value = AiGenState.Error(validationError)
            return
        }
        val cleanedPrompt = prompt.trim()
        lyricsJob?.cancel()
        lyricsCoverJob?.cancel()
        _lyricsCoverState.value = AiGenState.Idle

        lyricsJob = viewModelScope.launch {
            _lyricsState.value = AiGenState.Loading("Composing $genre lyrics…")
            val maxLinesPerSection = when (aspectRatio) {
                AiAspectRatio.SQUARE -> "4 concise rhythmic lines per section suitable for a 1:1 album lyric card"
                AiAspectRatio.LANDSCAPE -> "4 wider storytelling lines per section suitable for a 16:9 widescreen lyric video"
                AiAspectRatio.PORTRAIT -> "4 punchy vertical lines per section suitable for a 9:16 Reels/Shorts lyric overlay"
            }
            val lyricPrompt = buildString {
                appendLine("Write original song lyrics inspired by: $cleanedPrompt")
                appendLine("Genre: $genre")
                appendLine("Mood: $mood")
                appendLine("Visual format: ${aspectRatio.label} (${aspectRatio.shortDescription}, ${aspectRatio.platformHint})")
                appendLine("Structure: Verse 1, Chorus, Verse 2, Chorus, Bridge, Outro. Keep lines crisp with $maxLinesPerSection.")
                appendLine("Set hookLine to the single strongest lyric line for the ${aspectRatio.label} cover card.")
                appendLine("Return ONLY JSON matching the schema.")
            }

            try {
                val rawJson = runTextWithFailover(
                    primary = primaryLyricsModel,
                    fallback = fallbackLyricsModel,
                    prompt = lyricPrompt,
                    onStreamChunk = { partial ->
                        _lyricsState.value = AiGenState.Streaming(partial)
                    }
                )
                val song = AiStudioPresets.parseSongLyrics(
                    rawJson = rawJson,
                    fallbackGenre = genre,
                    fallbackMood = mood,
                    aspectRatio = aspectRatio
                )
                _lyricsState.value = AiGenState.Success(song)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lyrics generation failed", e)
                _lyricsState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = false))
            }
        }
    }

    fun generateLyricsCoverArt(song: AiSongLyrics) {
        lyricsCoverJob?.cancel()
        lyricsCoverJob = viewModelScope.launch {
            _lyricsCoverState.value = AiGenState.Loading("Creating ${song.aspectRatio.label} cover art (30–60s)…")
            val artPrompt = "Album cover art inspired by a ${song.mood} ${song.genre} song titled '${song.title}'. " +
                "Atmospheric painterly photography, composed cleanly for ${song.aspectRatio.label} (${song.aspectRatio.shortDescription}) framing, no text, no letters, no watermark."
            try {
                val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
                    generateImageBitmap(artPrompt, song.aspectRatio)
                }
                if (bitmap != null) {
                    _lyricsCoverState.value = AiGenState.Success(
                        AiGeneratedImage(
                            prompt = artPrompt,
                            style = song.genre,
                            aspectRatio = song.aspectRatio,
                            bitmap = bitmap
                        )
                    )
                } else {
                    _lyricsCoverState.value = AiGenState.Error("No cover art was returned by the model.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lyrics cover generation failed", e)
                _lyricsCoverState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = true))
            }
        }
    }

    fun generatePost(
        prompt: String,
        tone: String,
        aspectRatio: AiAspectRatio,
        dateEntry: AiPostDateEntry? = null
    ) {
        val validationError = AiStudioPresets.validatePrompt(prompt)
        if (validationError != null) {
            _postState.value = AiGenState.Error(validationError)
            return
        }
        val cleanedPrompt = prompt.trim()
        postJob?.cancel()
        postCoverJob?.cancel()
        _postCoverState.value = AiGenState.Idle

        postJob = viewModelScope.launch {
            _postState.value = AiGenState.Loading("Writing $tone AI post (${aspectRatio.label})…")
            val postPrompt = buildString {
                appendLine("Write a polished, publication-ready social media post for a ${aspectRatio.label} (${aspectRatio.shortDescription}, ${aspectRatio.platformHint}) format.")
                appendLine("Topic / Idea: $cleanedPrompt")
                appendLine("Tone: $tone")
                if (dateEntry != null) {
                    appendLine("Target date: ${dateEntry.activeLabel} (original date: ${dateEntry.originalLabel}, offset: ${dateEntry.offsetBadgeLabel})")
                    appendLine("Corresponding Hijri date: ${dateEntry.activeHijriLabel}")
                    appendLine("Set dateLabel to '${dateEntry.activeLabel}', offsetLabel to '${dateEntry.offsetBadgeLabel}', and hijriLabel to '${dateEntry.activeHijriLabel}'.")
                }
                appendLine("Provide a punchy hook, engaging 2-4 sentence caption, concise callToAction, 4-6 relevant hashtags, and a vivid visualPrompt tailored to ${aspectRatio.label}.")
                appendLine("Return ONLY JSON matching the schema.")
            }
            try {
                val rawJson = runTextWithFailover(
                    primary = primaryPostModel,
                    fallback = fallbackPostModel,
                    prompt = postPrompt,
                    onStreamChunk = { partial ->
                        _postState.value = AiGenState.Streaming(partial)
                    }
                )
                val post = AiStudioPresets.parseGeneratedPost(
                    rawJson = rawJson,
                    fallbackTone = tone,
                    fallbackDateLabel = dateEntry?.activeLabel.orEmpty(),
                    fallbackOffsetLabel = dateEntry?.offsetBadgeLabel.orEmpty(),
                    fallbackHijriLabel = dateEntry?.activeHijriLabel.orEmpty(),
                    aspectRatio = aspectRatio
                )
                _postState.value = AiGenState.Success(post)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI post generation failed", e)
                _postState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = false))
            }
        }
    }

    fun generatePostSeries(
        prompt: String,
        tone: String,
        aspectRatio: AiAspectRatio,
        offsetDays: Int,
        schedule: List<AiPostDateEntry>
    ) {
        val cleanedPrompt = prompt.trim().ifBlank {
            "Historical chronicle and creative reflections across 0921–0922 CE"
        }
        postSeriesJob?.cancel()
        postSeriesJob = viewModelScope.launch {
            _postSeriesState.value = AiGenState.Loading("Drafting ${schedule.size}-post series ($offsetDays days)…")
            val offsetLabel = when {
                offsetDays == 0 -> "No offset"
                offsetDays > 0 -> "+$offsetDays days"
                else -> "$offsetDays days"
            }
            val seriesPrompt = buildString {
                appendLine("Create a cohesive ${schedule.size}-post social media content series for ${aspectRatio.label} (${aspectRatio.shortDescription}).")
                appendLine("Theme: $cleanedPrompt")
                appendLine("Tone: $tone")
                appendLine("Applied date offset: $offsetLabel")
                appendLine("Generate exactly ${schedule.size} posts in the EXACT order below, keeping each caption concise (2 crisp sentences), evocative, and connected across the timeline:")
                schedule.forEachIndexed { idx, entry ->
                    appendLine(
                        "${idx + 1}. dateLabel='${entry.activeLabel}' (orig: ${entry.originalLabel}, offset: ${entry.offsetBadgeLabel}), hijriLabel='${entry.activeHijriLabel}'"
                    )
                }
                appendLine("Include 3 concise hashtags and a crisp visualPrompt per post.")
                appendLine("Return ONLY JSON matching the schema.")
            }
            try {
                val rawJson = runTextWithFailover(
                    primary = primaryPostSeriesModel,
                    fallback = fallbackPostSeriesModel,
                    prompt = seriesPrompt,
                    onStreamChunk = { partial ->
                        _postSeriesState.value = AiGenState.Streaming(partial)
                    }
                )
                val series = AiStudioPresets.parsePostSeries(
                    rawJson = rawJson,
                    fallbackTone = tone,
                    offsetDays = offsetDays,
                    schedule = schedule,
                    aspectRatio = aspectRatio
                )
                _postSeriesState.value = AiGenState.Success(series)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI post series generation failed", e)
                _postSeriesState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = false))
            }
        }
    }

    fun generatePostCoverArt(post: AiPostCard) {
        postCoverJob?.cancel()
        postCoverJob = viewModelScope.launch {
            _postCoverState.value = AiGenState.Loading("Creating ${post.aspectRatio.label} post visual (30–60s)…")
            val artPrompt = buildString {
                append(post.visualPrompt.ifBlank { post.title })
                append(". Inspired by a ${post.tone} social post titled '${post.title}'. ")
                append("Composed for ${post.aspectRatio.label} (${post.aspectRatio.shortDescription}) framing, cinematic lighting, high detail, no text overlays, no watermarks.")
            }
            try {
                val bitmap = withTimeout(IMAGE_TIMEOUT_MS) {
                    generateImageBitmap(artPrompt, post.aspectRatio)
                }
                if (bitmap != null) {
                    _postCoverState.value = AiGenState.Success(
                        AiGeneratedImage(
                            prompt = post.title,
                            style = post.tone,
                            aspectRatio = post.aspectRatio,
                            bitmap = bitmap
                        )
                    )
                } else {
                    _postCoverState.value = AiGenState.Error("No visual was returned by the image model.")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI post cover generation failed", e)
                _postCoverState.value = AiGenState.Error(formatUserFriendlyError(e, isImage = true))
            }
        }
    }

    fun clearVideo() {
        videoJob?.cancel()
        videoKeyframeJob?.cancel()
        _videoStoryboardState.value = AiGenState.Idle
        _videoKeyframeState.value = AiGenState.Idle
    }

    fun clearImage() {
        imageJob?.cancel()
        _imageGenState.value = AiGenState.Idle
    }

    fun clearLyrics() {
        lyricsJob?.cancel()
        lyricsCoverJob?.cancel()
        _lyricsState.value = AiGenState.Idle
        _lyricsCoverState.value = AiGenState.Idle
    }

    fun clearPost() {
        postJob?.cancel()
        postCoverJob?.cancel()
        _postState.value = AiGenState.Idle
        _postCoverState.value = AiGenState.Idle
    }

    fun clearPostSeries() {
        postSeriesJob?.cancel()
        _postSeriesState.value = AiGenState.Idle
    }

    private suspend fun runTextWithFailover(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String,
        onStreamChunk: (String) -> Unit
    ): String {
        return try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                collectStream(primary, prompt, onStreamChunk)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back to $FALLBACK_TEXT_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                collectStream(fallback, prompt, onStreamChunk)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient failure; falling back to $FALLBACK_TEXT_MODEL", e)
            withTimeout(FALLBACK_TIMEOUT_MS) {
                collectStream(fallback, prompt, onStreamChunk)
            }
        }
    }

    private suspend fun collectStream(
        model: GenerativeModel,
        prompt: String,
        onStreamChunk: (String) -> Unit
    ): String {
        val builder = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val partText = chunk.text
            if (!partText.isNullOrEmpty()) {
                builder.append(partText)
                onStreamChunk(builder.toString())
            }
        }
        val output = builder.toString().trim()
        if (output.isEmpty()) {
            throw IllegalStateException("The model returned an empty response.")
        }
        return output
    }

    private suspend fun generateImageBitmap(prompt: String, aspectRatio: AiAspectRatio): Bitmap? {
        val response = imageModelFor(aspectRatio).generateContent(prompt)
        return response.candidates.firstOrNull()
            ?.content?.parts?.filterIsInstance<ImagePart>()
            ?.firstOrNull()
            ?.image
    }

    private fun isTransientFailure(error: Throwable): Boolean {
        if (error is TimeoutCancellationException ||
            error is RequestTimeoutException ||
            error is QuotaExceededException
        ) {
            return true
        }
        if (error is ServerException) {
            val msg = error.message.orEmpty()
            return msg.contains("429") || msg.contains("503") || msg.contains("504") ||
                msg.contains("overloaded", ignoreCase = true) ||
                msg.contains("unavailable", ignoreCase = true)
        }
        return false
    }

    private fun formatUserFriendlyError(error: Throwable, isImage: Boolean): String {
        val raw = error.localizedMessage.orEmpty()
        return when {
            error is TimeoutCancellationException || error is RequestTimeoutException -> {
                if (isImage) {
                    "Image generation timed out after 60 seconds. Please try again."
                } else {
                    "Generation timed out. Please check your connection and retry."
                }
            }
            error is QuotaExceededException || raw.contains("quota", ignoreCase = true) || raw.contains("429") -> {
                if (isImage) {
                    "Image quota reached or Blaze billing plan required for gemini-nano-banana-2.1. ($raw)"
                } else {
                    "Rate limit exceeded. Please wait a moment and try again."
                }
            }
            raw.contains("403") || raw.contains("App Check", ignoreCase = true) -> {
                "Firebase App Check verification failed (HTTP 403). Please retry on an authorized build."
            }
            raw.isNotBlank() -> raw
            else -> if (isImage) "Image generation failed." else "AI generation failed."
        }
    }
}
