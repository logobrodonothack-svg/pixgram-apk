package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.PostAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiAspectRatio
import com.example.data.model.AiGenState
import com.example.data.model.AiGeneratedImage
import com.example.data.model.AiSongLyrics
import com.example.data.model.AiVideoStoryboard
import com.example.ui.theme.PixgramTheme

@Composable
fun AspectRatioSelectorRow(
    selectedRatio: AiAspectRatio,
    onSelectRatio: (AiAspectRatio) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AiAspectRatio.entries.forEach { ratio ->
            val selected = ratio == selectedRatio
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectRatio(ratio) }
                    .testTag("${testTagPrefix}_ratio_${ratio.label.replace(":", "x")}"),
                color = if (selected) palette.ink else palette.surfaceElevated,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 0.8.dp,
                    color = if (selected) palette.ink else palette.hairline
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    val iconW = when (ratio) {
                        AiAspectRatio.SQUARE -> 16.dp
                        AiAspectRatio.LANDSCAPE -> 22.dp
                        AiAspectRatio.PORTRAIT -> 12.dp
                    }
                    val iconH = when (ratio) {
                        AiAspectRatio.SQUARE -> 16.dp
                        AiAspectRatio.LANDSCAPE -> 12.dp
                        AiAspectRatio.PORTRAIT -> 20.dp
                    }
                    Box(
                        modifier = Modifier
                            .size(width = iconW, height = iconH)
                            .border(
                                width = 1.6.dp,
                                color = if (selected) palette.canvas else palette.ink,
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = ratio.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) palette.canvas else palette.ink
                        )
                        Text(
                            text = ratio.shortDescription,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (selected) palette.canvas.copy(alpha = 0.78f) else palette.mutedInk,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AiErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    testTag: String = "ai_error_banner",
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        color = palette.badgeRed.copy(alpha = 0.08f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, palette.badgeRed.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ErrorOutline,
                    contentDescription = null,
                    tint = palette.badgeRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
            }
            if (onRetry != null) {
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.retry_action))
                }
            }
        }
    }
}

@Composable
fun ImageGeneratorPreviewCard(
    state: AiGenState<AiGeneratedImage>,
    selectedRatio: AiAspectRatio,
    onRetry: () -> Unit,
    onShare: (AiGeneratedImage) -> Unit,
    onPostToPixgram: (AiGeneratedImage) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val frameMaxWidth = when (selectedRatio) {
            AiAspectRatio.PORTRAIT -> 240.dp
            AiAspectRatio.SQUARE -> 320.dp
            AiAspectRatio.LANDSCAPE -> 480.dp
        }
        Box(
            modifier = Modifier
                .widthIn(max = frameMaxWidth)
                .fillMaxWidth()
                .aspectRatio(selectedRatio.ratio)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surfaceElevated)
                .border(1.dp, palette.hairline, RoundedCornerShape(16.dp))
                .testTag("ai_image_preview_frame"),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                is AiGenState.Idle -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = palette.actionBlue,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = stringResource(R.string.ai_image_frame_ready, selectedRatio.label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = selectedRatio.platformHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is AiGenState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        CircularProgressIndicator(color = palette.actionBlue)
                        Text(
                            text = state.statusLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is AiGenState.Streaming -> {
                    CircularProgressIndicator(color = palette.actionBlue)
                }
                is AiGenState.Success -> {
                    Image(
                        bitmap = state.data.bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.ai_generated_image_cd),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${state.data.aspectRatio.label} • ${state.data.style}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                is AiGenState.Error -> {
                    AiErrorBanner(
                        message = state.message,
                        onRetry = onRetry,
                        testTag = "ai_image_error_banner",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (state is AiGenState.Success) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onShare(state.data) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_image_share_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.share_action))
                }
                Button(
                    onClick = { onPostToPixgram(state.data) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_image_post_button")
                ) {
                    Icon(Icons.Outlined.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_use_in_post))
                }
            }
        }
    }
}

@Composable
fun VideoStoryboardPreviewCard(
    storyboardState: AiGenState<AiVideoStoryboard>,
    keyframeState: AiGenState<AiGeneratedImage>,
    selectedRatio: AiAspectRatio,
    onRetryStoryboard: () -> Unit,
    onRetryKeyframe: () -> Unit,
    onCopyScript: (String) -> Unit,
    onShareScript: (String, Bitmap?) -> Unit,
    onPostToPixgram: (String, Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    var isMotionPlaying by remember { mutableStateOf(true) }
    var activeSceneIndex by remember { mutableIntStateOf(0) }

    val infiniteTransition = rememberInfiniteTransition(label = "ken_burns")
    val zoom by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "zoom"
    )
    val panX by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "panX"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val frameMaxWidth = when (selectedRatio) {
            AiAspectRatio.PORTRAIT -> 240.dp
            AiAspectRatio.SQUARE -> 320.dp
            AiAspectRatio.LANDSCAPE -> 480.dp
        }
        val storyboard = (storyboardState as? AiGenState.Success)?.data
        val activeScene = storyboard?.scenes?.getOrNull(activeSceneIndex.coerceIn(0, (storyboard.scenes.size - 1).coerceAtLeast(0)))
        val keyframe = (keyframeState as? AiGenState.Success)?.data

        Box(
            modifier = Modifier
                .widthIn(max = frameMaxWidth)
                .fillMaxWidth()
                .aspectRatio(selectedRatio.ratio)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF101318))
                .border(1.dp, palette.hairline, RoundedCornerShape(16.dp))
                .testTag("ai_video_preview_frame"),
            contentAlignment = Alignment.Center
        ) {
            if (keyframe != null) {
                Image(
                    bitmap = keyframe.bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.ai_video_preview_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val activeZoom = if (isMotionPlaying) zoom else 1f
                            scaleX = activeZoom
                            scaleY = activeZoom
                            translationX = if (isMotionPlaying) panX else 0f
                        }
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.72f)
                                )
                            )
                        )
                )
                Surface(
                    color = Color.Black.copy(alpha = 0.62f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${selectedRatio.label} • AI Storyboard Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { isMotionPlaying = !isMotionPlaying }
                        .testTag("ai_video_motion_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isMotionPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(R.string.ai_video_toggle_motion_cd),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (activeScene != null) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Scene ${activeScene.sceneNumber} (${activeScene.durationSec}s) • ${activeScene.cameraMove}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        if (activeScene.narration.isNotBlank()) {
                            Text(
                                text = activeScene.narration,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = Color.White,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else if (keyframeState is AiGenState.Loading || storyboardState is AiGenState.Loading || storyboardState is AiGenState.Streaming) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    CircularProgressIndicator(color = Color.White)
                    val label = when {
                        storyboardState is AiGenState.Loading -> storyboardState.statusLabel
                        storyboardState is AiGenState.Streaming -> "Writing shot-by-shot script…"
                        keyframeState is AiGenState.Loading -> keyframeState.statusLabel
                        else -> "Generating…"
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = stringResource(R.string.ai_video_frame_ready, selectedRatio.label),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.ai_video_honest_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (keyframeState is AiGenState.Error) {
            AiErrorBanner(
                message = "Preview frame error: ${keyframeState.message}",
                onRetry = onRetryKeyframe,
                testTag = "ai_video_keyframe_error"
            )
        }

        when (storyboardState) {
            is AiGenState.Error -> AiErrorBanner(
                message = storyboardState.message,
                onRetry = onRetryStoryboard,
                testTag = "ai_video_storyboard_error"
            )
            is AiGenState.Success -> {
                val data = storyboardState.data
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.8.dp, palette.hairline)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = data.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Text(
                            text = "${data.aspectRatio.label} • ${data.totalDurationSec}s • ${data.style} • ${data.musicMood}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                        if (data.hook.isNotBlank()) {
                            Text(
                                text = "Hook: \"${data.hook}\"",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = palette.ink
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                        data.scenes.forEachIndexed { idx, scene ->
                            val isSelected = idx == activeSceneIndex
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeSceneIndex = idx },
                                color = if (isSelected) palette.actionBlue.copy(alpha = 0.1f) else palette.canvas,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    0.8.dp,
                                    if (isSelected) palette.actionBlue else palette.hairline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Scene ${scene.sceneNumber} • ${scene.durationSec}s • ${scene.cameraMove}",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) palette.actionBlue else palette.ink
                                    )
                                    Text(
                                        text = scene.visualPrompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.ink
                                    )
                                    if (scene.narration.isNotBlank()) {
                                        Text(
                                            text = "VO: \"${scene.narration}\"",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.mutedInk
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onCopyScript(data.toShareableText()) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ai_video_copy_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.ai_copy_action))
                            }
                            OutlinedButton(
                                onClick = { onShareScript(data.toShareableText(), keyframe?.bitmap) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ai_video_share_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.share_action))
                            }
                        }
                        Button(
                            onClick = { onPostToPixgram(data.caption.ifBlank { data.title }, keyframe?.bitmap) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.actionBlue,
                                contentColor = palette.canvas
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ai_video_post_button")
                        ) {
                            Icon(Icons.Outlined.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.ai_use_in_post))
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun LyricsCardPreview(
    lyricsState: AiGenState<AiSongLyrics>,
    coverState: AiGenState<AiGeneratedImage>,
    selectedRatio: AiAspectRatio,
    onRetry: () -> Unit,
    onGenerateCover: (AiSongLyrics) -> Unit,
    onCopyLyrics: (String) -> Unit,
    onShareLyrics: (String, Bitmap?) -> Unit,
    onPostToStoryOrFeed: (String, Bitmap?) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val song = (lyricsState as? AiGenState.Success)?.data
    val cover = (coverState as? AiGenState.Success)?.data
    val frameMaxWidth = when (selectedRatio) {
        AiAspectRatio.PORTRAIT -> 240.dp
        AiAspectRatio.SQUARE -> 320.dp
        AiAspectRatio.LANDSCAPE -> 480.dp
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = frameMaxWidth)
                .fillMaxWidth()
                .aspectRatio(selectedRatio.ratio)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1A1F38), Color(0xFF4A1D5C), Color(0xFF0E3A4D))
                    )
                )
                .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                .testTag("ai_lyrics_card_frame"),
            contentAlignment = Alignment.Center
        ) {
            if (cover != null) {
                Image(
                    bitmap = cover.bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.ai_lyrics_cover_cd),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.56f))
                )
            }

            when (lyricsState) {
                is AiGenState.Idle -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = stringResource(R.string.ai_lyrics_frame_ready, selectedRatio.label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = selectedRatio.platformHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is AiGenState.Loading -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        CircularProgressIndicator(color = Color.White)
                        Text(
                            text = lyricsState.statusLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
                is AiGenState.Streaming -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(26.dp))
                        Text(
                            text = stringResource(R.string.ai_lyrics_streaming_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                    }
                }
                is AiGenState.Success -> {
                    val cardSong = lyricsState.data
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${cardSong.aspectRatio.label} • ${cardSong.genre}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "${cardSong.bpm} BPM",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            val lines = cardSong.featuredCardLines(
                                maxLines = if (selectedRatio == AiAspectRatio.LANDSCAPE) 3 else 5
                            )
                            lines.forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Column {
                            Text(
                                text = cardSong.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${cardSong.mood} • ${cardSong.keySignature}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
                is AiGenState.Error -> {
                    Text(
                        text = stringResource(R.string.ai_generation_failed_short),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        if (lyricsState is AiGenState.Error) {
            AiErrorBanner(
                message = lyricsState.message,
                onRetry = onRetry,
                testTag = "ai_lyrics_error_banner"
            )
        }

        if (coverState is AiGenState.Error) {
            AiErrorBanner(
                message = "Cover art error: ${coverState.message}",
                onRetry = song?.let { s -> { onGenerateCover(s) } },
                testTag = "ai_lyrics_cover_error"
            )
        }

        if (song != null) {
            OutlinedButton(
                onClick = { onGenerateCover(song) },
                enabled = coverState !is AiGenState.Loading,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("ai_lyrics_generate_cover_button")
            ) {
                if (coverState is AiGenState.Loading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(coverState.statusLabel)
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.ai_lyrics_generate_cover_action, song.aspectRatio.label))
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.surfaceElevated,
                border = BorderStroke(0.8.dp, palette.hairline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = "${song.genre} • ${song.mood} • ${song.bpm} BPM • ${song.keySignature} • ${song.aspectRatio.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                    song.sections.forEach { section ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "[${section.label}]",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.actionBlue
                            )
                            section.lines.forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.ink
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onCopyLyrics(song.toShareableText()) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_lyrics_copy_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.ai_copy_action))
                        }
                        OutlinedButton(
                            onClick = { onShareLyrics(song.toShareableText(), cover?.bitmap) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_lyrics_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.share_action))
                        }
                    }
                    Button(
                        onClick = { onPostToStoryOrFeed(song.toShareableText(), cover?.bitmap) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.actionBlue,
                            contentColor = palette.canvas
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ai_lyrics_post_button")
                    ) {
                        Icon(Icons.Outlined.PostAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.ai_use_in_post))
                    }
                }
            }
        }
    }
}
