package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.model.AiAspectRatio
import com.example.data.model.AiGenState
import com.example.data.model.AiPostMode
import com.example.data.model.AiPostSchedulePreset
import com.example.data.model.AiStudioPresets
import com.example.data.model.AiStudioTool
import com.example.data.model.CivilCalendarSystem
import com.example.ui.AiStudioViewModel
import com.example.ui.components.AiPostGeneratorControls
import com.example.ui.components.AiPostPreviewCard
import com.example.ui.components.AiPostSeriesPreviewCard
import com.example.ui.components.AspectRatioSelectorRow
import com.example.ui.components.ImageGeneratorPreviewCard
import com.example.ui.components.LyricsCardPreview
import com.example.ui.components.VideoStoryboardPreviewCard
import com.example.ui.components.encodeBitmapForComposer
import com.example.ui.components.safeStartShareChooser
import com.example.ui.components.shareGeneratedBitmap
import com.example.ui.theme.PixgramTheme

@Composable
fun AiStudioScreen(
    initialTool: AiStudioTool = AiStudioTool.VIDEO,
    onUseInComposer: (caption: String, encodedImage: String?, preferredRatio: AiAspectRatio) -> Unit,
    onBack: () -> Unit,
    aiViewModel: AiStudioViewModel = viewModel()
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val palette = PixgramTheme.palette

    var activeTool by rememberSaveable { mutableStateOf(initialTool) }
    LaunchedEffect(initialTool) {
        activeTool = initialTool
    }

    var videoRatio by rememberSaveable { mutableStateOf(AiAspectRatio.PORTRAIT) }
    var imageRatio by rememberSaveable { mutableStateOf(AiAspectRatio.SQUARE) }
    var lyricsRatio by rememberSaveable { mutableStateOf(AiAspectRatio.SQUARE) }

    var videoPrompt by rememberSaveable { mutableStateOf("") }
    var videoStyle by rememberSaveable { mutableStateOf(AiStudioPresets.videoStyles.first()) }

    var imagePrompt by rememberSaveable { mutableStateOf("") }
    var imageStyle by rememberSaveable { mutableStateOf(AiStudioPresets.imageStyles.first()) }

    var lyricsPrompt by rememberSaveable { mutableStateOf("") }
    var lyricsGenre by rememberSaveable { mutableStateOf(AiStudioPresets.lyricGenres.first()) }
    var lyricsMood by rememberSaveable { mutableStateOf(AiStudioPresets.lyricMoods.first()) }

    var postRatio by rememberSaveable { mutableStateOf(AiAspectRatio.SQUARE) }
    var postMode by rememberSaveable { mutableStateOf(AiPostMode.HISTORICAL_SERIES) }
    var postPrompt by rememberSaveable { mutableStateOf("") }
    var postTone by rememberSaveable { mutableStateOf(AiStudioPresets.postTones.first()) }
    var postOffsetEnabled by rememberSaveable { mutableStateOf(true) }
    var postCalendarSystem by rememberSaveable { mutableStateOf(CivilCalendarSystem.JULIAN) }
    var postSelectedDateIndex by rememberSaveable { mutableIntStateOf(0) }
    val postOffsetDays = if (postOffsetEnabled) AiPostSchedulePreset.DEFAULT_OFFSET_DAYS else 0
    val postSchedule = remember(postOffsetDays, postCalendarSystem) {
        AiPostSchedulePreset.buildSchedule(postOffsetDays, postCalendarSystem)
    }

    val videoStoryboardState by aiViewModel.videoStoryboardState.collectAsStateWithLifecycle()
    val videoKeyframeState by aiViewModel.videoKeyframeState.collectAsStateWithLifecycle()
    val imageGenState by aiViewModel.imageGenState.collectAsStateWithLifecycle()
    val lyricsState by aiViewModel.lyricsState.collectAsStateWithLifecycle()
    val lyricsCoverState by aiViewModel.lyricsCoverState.collectAsStateWithLifecycle()
    val postState by aiViewModel.postState.collectAsStateWithLifecycle()
    val postSeriesState by aiViewModel.postSeriesState.collectAsStateWithLifecycle()
    val postCoverState by aiViewModel.postCoverState.collectAsStateWithLifecycle()

    val copyText: (String, String) -> Unit = { text, toastLabel ->
        clipboard.setText(AnnotatedString(text))
        Toast.makeText(context, toastLabel, Toast.LENGTH_SHORT).show()
    }

    val shareTextOrBitmap: (String, Bitmap?) -> Unit = { text, bitmap ->
        if (bitmap != null) {
            shareGeneratedBitmap(context, bitmap, text)
        } else {
            safeStartShareChooser(context, text, context.getString(R.string.ai_studio_title))
        }
    }

    val postHandoff: (String, Bitmap?, AiAspectRatio) -> Unit = { caption, bitmap, ratio ->
        val encoded = bitmap?.let { encodeBitmapForComposer(it) }
        onUseInComposer(caption, encoded, ratio)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("ai_studio_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ai_studio_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = palette.ink
                )
            }
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = palette.actionBlue,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.ai_studio_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
                Text(
                    text = stringResource(R.string.ai_studio_topbar_sub),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.mutedInk
                )
            }
        }

        val selectedTabIndex = AiStudioTool.entries.indexOf(activeTool)
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = palette.canvas,
            contentColor = palette.ink,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = palette.actionBlue
                )
            }
        ) {
            AiStudioTool.entries.forEach { tool ->
                val icon = when (tool) {
                    AiStudioTool.VIDEO -> Icons.Filled.Videocam
                    AiStudioTool.IMAGE -> Icons.Filled.Image
                    AiStudioTool.LYRICS -> Icons.Filled.Lyrics
                    AiStudioTool.POST -> Icons.Filled.EditNote
                }
                Tab(
                    selected = activeTool == tool,
                    onClick = { activeTool = tool },
                    text = {
                        Text(
                            text = tool.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (activeTool == tool) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1
                        )
                    },
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("ai_studio_tab_${tool.testTagSuffix}")
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (activeTool) {
                AiStudioTool.VIDEO -> {
                    item(key = "video_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.ai_video_generator_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            Text(
                                text = stringResource(R.string.ai_video_honest_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                            Text(
                                text = stringResource(R.string.ai_aspect_ratio_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            AspectRatioSelectorRow(
                                selectedRatio = videoRatio,
                                onSelectRatio = { videoRatio = it },
                                testTagPrefix = "ai_video"
                            )
                            OutlinedTextField(
                                value = videoPrompt,
                                onValueChange = { videoPrompt = it },
                                label = { Text(stringResource(R.string.ai_video_prompt_label)) },
                                placeholder = { Text(stringResource(R.string.ai_video_prompt_hint)) },
                                trailingIcon = if (videoPrompt.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { videoPrompt = "" }) {
                                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                                        }
                                    }
                                } else null,
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_video_prompt_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AiStudioPresets.videoStyles) { style ->
                                    FilterChip(
                                        selected = videoStyle == style,
                                        onClick = { videoStyle = style },
                                        label = { Text(style) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.ink,
                                            selectedLabelColor = palette.canvas
                                        ),
                                        modifier = Modifier.testTag("ai_video_style_$style")
                                    )
                                }
                            }
                            val isBusy = videoStoryboardState is AiGenState.Loading ||
                                videoStoryboardState is AiGenState.Streaming
                            Button(
                                onClick = { aiViewModel.generateVideoConcept(videoPrompt, videoStyle, videoRatio) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.actionBlue,
                                    contentColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_video_generate_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = palette.canvas,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_generating_action))
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_video_generate_button_label, videoRatio.label))
                                }
                            }
                        }
                    }
                    item(key = "video_preview") {
                        VideoStoryboardPreviewCard(
                            storyboardState = videoStoryboardState,
                            keyframeState = videoKeyframeState,
                            selectedRatio = videoRatio,
                            onRetryStoryboard = { aiViewModel.generateVideoConcept(videoPrompt, videoStyle, videoRatio) },
                            onRetryKeyframe = { aiViewModel.retryVideoKeyframe(videoPrompt, videoStyle, videoRatio) },
                            onCopyScript = { copyText(it, "Storyboard copied") },
                            onShareScript = shareTextOrBitmap,
                            onPostToPixgram = { caption, bitmap -> postHandoff(caption, bitmap, videoRatio) }
                        )
                    }
                }

                AiStudioTool.IMAGE -> {
                    item(key = "image_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.ai_image_generator_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            Text(
                                text = stringResource(R.string.ai_aspect_ratio_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            AspectRatioSelectorRow(
                                selectedRatio = imageRatio,
                                onSelectRatio = { imageRatio = it },
                                testTagPrefix = "ai_image"
                            )
                            OutlinedTextField(
                                value = imagePrompt,
                                onValueChange = { imagePrompt = it },
                                label = { Text(stringResource(R.string.ai_image_prompt_label)) },
                                placeholder = { Text(stringResource(R.string.ai_image_prompt_hint)) },
                                trailingIcon = if (imagePrompt.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { imagePrompt = "" }) {
                                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                                        }
                                    }
                                } else null,
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_image_prompt_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AiStudioPresets.imageStyles) { style ->
                                    FilterChip(
                                        selected = imageStyle == style,
                                        onClick = { imageStyle = style },
                                        label = { Text(style) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.ink,
                                            selectedLabelColor = palette.canvas
                                        ),
                                        modifier = Modifier.testTag("ai_image_style_$style")
                                    )
                                }
                            }
                            val isBusy = imageGenState is AiGenState.Loading
                            Button(
                                onClick = { aiViewModel.generateImage(imagePrompt, imageStyle, imageRatio) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.actionBlue,
                                    contentColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_image_generate_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = palette.canvas,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_generating_action))
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_image_generate_button_label, imageRatio.label))
                                }
                            }
                        }
                    }
                    item(key = "image_preview") {
                        ImageGeneratorPreviewCard(
                            state = imageGenState,
                            selectedRatio = imageRatio,
                            onRetry = { aiViewModel.generateImage(imagePrompt, imageStyle, imageRatio) },
                            onShare = { generated ->
                                shareGeneratedBitmap(context, generated.bitmap, generated.prompt)
                            },
                            onPostToPixgram = { generated ->
                                postHandoff(generated.prompt, generated.bitmap, generated.aspectRatio)
                            }
                        )
                    }
                }

                AiStudioTool.LYRICS -> {
                    item(key = "lyrics_controls") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.ai_lyrics_generator_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            Text(
                                text = stringResource(R.string.ai_aspect_ratio_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            AspectRatioSelectorRow(
                                selectedRatio = lyricsRatio,
                                onSelectRatio = { lyricsRatio = it },
                                testTagPrefix = "ai_lyrics"
                            )
                            OutlinedTextField(
                                value = lyricsPrompt,
                                onValueChange = { lyricsPrompt = it },
                                label = { Text(stringResource(R.string.ai_lyrics_prompt_label)) },
                                placeholder = { Text(stringResource(R.string.ai_lyrics_prompt_hint)) },
                                trailingIcon = if (lyricsPrompt.isNotEmpty()) {
                                    {
                                        IconButton(onClick = { lyricsPrompt = "" }) {
                                            Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.cd_clear_search))
                                        }
                                    }
                                } else null,
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_lyrics_prompt_input")
                            )
                            Text(
                                text = stringResource(R.string.ai_lyrics_genre_label),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.mutedInk
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AiStudioPresets.lyricGenres) { genre ->
                                    FilterChip(
                                        selected = lyricsGenre == genre,
                                        onClick = { lyricsGenre = genre },
                                        label = { Text(genre) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.ink,
                                            selectedLabelColor = palette.canvas
                                        ),
                                        modifier = Modifier.testTag("ai_lyrics_genre_$genre")
                                    )
                                }
                            }
                            Text(
                                text = stringResource(R.string.ai_lyrics_mood_label),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.mutedInk
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AiStudioPresets.lyricMoods) { mood ->
                                    FilterChip(
                                        selected = lyricsMood == mood,
                                        onClick = { lyricsMood = mood },
                                        label = { Text(mood) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.actionBlue,
                                            selectedLabelColor = palette.canvas
                                        ),
                                        modifier = Modifier.testTag("ai_lyrics_mood_$mood")
                                    )
                                }
                            }
                            val isBusy = lyricsState is AiGenState.Loading || lyricsState is AiGenState.Streaming
                            Button(
                                onClick = { aiViewModel.generateLyrics(lyricsPrompt, lyricsGenre, lyricsMood, lyricsRatio) },
                                enabled = !isBusy,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.actionBlue,
                                    contentColor = palette.canvas
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_lyrics_generate_button")
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = palette.canvas,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_generating_action))
                                } else {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(stringResource(R.string.ai_lyrics_generate_button_label, lyricsRatio.label))
                                }
                            }
                        }
                    }
                    item(key = "lyrics_preview") {
                        LyricsCardPreview(
                            lyricsState = lyricsState,
                            coverState = lyricsCoverState,
                            selectedRatio = lyricsRatio,
                            onRetry = { aiViewModel.generateLyrics(lyricsPrompt, lyricsGenre, lyricsMood, lyricsRatio) },
                            onGenerateCover = { aiViewModel.generateLyricsCoverArt(it) },
                            onCopyLyrics = { copyText(it, "Lyrics copied") },
                            onShareLyrics = shareTextOrBitmap,
                            onPostToStoryOrFeed = { text, bitmap -> postHandoff(text, bitmap, lyricsRatio) }
                        )
                    }
                }

                AiStudioTool.POST -> {
                    item(key = "post_controls") {
                        val isBusy = postState is AiGenState.Loading ||
                            postState is AiGenState.Streaming ||
                            postSeriesState is AiGenState.Loading ||
                            postSeriesState is AiGenState.Streaming
                        val selectedEntry = postSchedule.getOrNull(postSelectedDateIndex)
                        AiPostGeneratorControls(
                            mode = postMode,
                            onSelectMode = { postMode = it },
                            aspectRatio = postRatio,
                            onSelectRatio = { postRatio = it },
                            prompt = postPrompt,
                            onPromptChange = { postPrompt = it },
                            tone = postTone,
                            onSelectTone = { postTone = it },
                            offsetEnabled = postOffsetEnabled,
                            onToggleOffset = { postOffsetEnabled = it },
                            calendarSystem = postCalendarSystem,
                            onSelectCalendarSystem = { postCalendarSystem = it },
                            schedule = postSchedule,
                            selectedDateIndex = postSelectedDateIndex,
                            onSelectDateIndex = { idx ->
                                postSelectedDateIndex = idx
                                if (postMode == AiPostMode.HISTORICAL_SERIES) {
                                    postMode = AiPostMode.SINGLE
                                }
                            },
                            isBusy = isBusy,
                            onGenerateSingle = {
                                aiViewModel.generatePost(
                                    prompt = postPrompt.ifBlank {
                                        "Historical reflection for ${selectedEntry?.activeLabel ?: "0921–0922"}"
                                    },
                                    tone = postTone,
                                    aspectRatio = postRatio,
                                    dateEntry = selectedEntry
                                )
                            },
                            onGenerateSeries = {
                                aiViewModel.generatePostSeries(
                                    prompt = postPrompt,
                                    tone = postTone,
                                    aspectRatio = postRatio,
                                    offsetDays = postOffsetDays,
                                    schedule = postSchedule
                                )
                            },
                            onCopySchedule = { copyText(it, context.getString(R.string.ai_post_schedule_copied_notice)) },
                            onShareSchedule = { shareTextOrBitmap(it, null) }
                        )
                    }
                    item(key = "post_preview") {
                        val selectedEntry = postSchedule.getOrNull(postSelectedDateIndex)
                        if (postMode == AiPostMode.SINGLE) {
                            AiPostPreviewCard(
                                postState = postState,
                                coverState = postCoverState,
                                selectedRatio = postRatio,
                                onRetry = {
                                    aiViewModel.generatePost(
                                        prompt = postPrompt.ifBlank {
                                            "Historical reflection for ${selectedEntry?.activeLabel ?: "0921–0922"}"
                                        },
                                        tone = postTone,
                                        aspectRatio = postRatio,
                                        dateEntry = selectedEntry
                                    )
                                },
                                onGenerateCover = { aiViewModel.generatePostCoverArt(it) },
                                onCopyPost = { copyText(it, context.getString(R.string.ai_post_copied_notice)) },
                                onSharePost = shareTextOrBitmap,
                                onUseInComposer = { caption, bitmap -> postHandoff(caption, bitmap, postRatio) }
                            )
                        } else {
                            AiPostSeriesPreviewCard(
                                seriesState = postSeriesState,
                                onRetry = {
                                    aiViewModel.generatePostSeries(
                                        prompt = postPrompt,
                                        tone = postTone,
                                        aspectRatio = postRatio,
                                        offsetDays = postOffsetDays,
                                        schedule = postSchedule
                                    )
                                },
                                onCopySeries = { copyText(it, context.getString(R.string.ai_post_series_copied_notice)) },
                                onShareSeries = { shareTextOrBitmap(it, null) },
                                onUsePostInComposer = { post ->
                                    postHandoff(post.toComposerCaption(), null, post.aspectRatio)
                                }
                            )
                        }
                    }
                }
            }
            item(key = "ai_footer_space") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
