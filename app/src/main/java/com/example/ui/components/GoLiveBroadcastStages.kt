package com.example.ui.components

import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.ScreenShare
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.LiveAudience
import com.example.data.model.LiveBroadcastHelper
import com.example.data.model.LiveBroadcastMode
import com.example.data.model.LiveBroadcastSummary
import com.example.data.model.LiveHostNote
import com.example.live.ScreenBroadcastTelemetry
import com.example.ui.theme.PixgramTheme

private val LiveRed = Color(0xFFE53935)
private val StudioDark = Color(0xFF0D0F14)
private val StudioSurface = Color(0xFF191D26)
private val StudioScrim = Color.Black.copy(alpha = 0.56f)

@Composable
fun LivePulsingBadge(
    label: String,
    elapsedMillis: Long,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "live_pulse")
    val dotAlpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(650),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot_alpha"
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = LiveRed
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(6.dp),
            color = StudioScrim
        ) {
            Text(
                text = LiveBroadcastHelper.formatDuration(elapsedMillis),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun GoLiveCameraStage(
    title: String,
    audience: LiveAudience,
    elapsedMillis: Long,
    isFrontCamera: Boolean,
    isTorchOn: Boolean,
    isMicMuted: Boolean,
    notes: List<LiveHostNote>,
    onFlipCamera: () -> Unit,
    onToggleTorch: () -> Unit,
    onToggleMic: () -> Unit,
    onAddNote: (String) -> Unit,
    onShare: () -> Unit,
    onAddToPlaylist: (() -> Unit)? = null,
    onSwitchToScreen: () -> Unit,
    onEndBroadcast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var cameraRef by remember { mutableStateOf<Camera?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val previewView = remember(context) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    LaunchedEffect(isFrontCamera, lifecycleOwner) {
        cameraError = null
        val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (future == null) {
            cameraError = context.getString(R.string.go_live_camera_unavailable)
            return@LaunchedEffect
        }
        future.addListener({
            runCatching {
                val provider = future.get()
                provider.unbindAll()
                val selector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val hasLens = provider.hasCamera(selector)
                val resolvedSelector = when {
                    hasLens -> selector
                    provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> null
                }
                if (resolvedSelector == null) {
                    cameraError = context.getString(R.string.go_live_camera_unavailable)
                    return@runCatching
                }
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                cameraRef = provider.bindToLifecycle(lifecycleOwner, resolvedSelector, preview)
            }.onFailure { err ->
                cameraError = err.localizedMessage ?: context.getString(R.string.go_live_camera_unavailable)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    LaunchedEffect(isTorchOn, cameraRef, isFrontCamera) {
        val cam = cameraRef ?: return@LaunchedEffect
        if (cam.cameraInfo.hasFlashUnit() && !isFrontCamera) {
            runCatching { cam.cameraControl.enableTorch(isTorchOn) }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                cameraRef?.cameraControl?.enableTorch(false)
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDark)
            .testTag("go_live_camera_stage")
    ) {
        if (cameraError == null) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VideocamOff,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = cameraError.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = onSwitchToScreen,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("go_live_switch_to_screen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ScreenShare,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.go_live_screen_title))
                }
            }
        }

        // Top gradient scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.75f), Color.Transparent))
                )
                .align(Alignment.TopCenter)
        )

        // Bottom gradient scrim
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)))
                )
                .align(Alignment.BottomCenter)
        )

        // Top HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LivePulsingBadge(
                    label = stringResource(R.string.go_live_live_badge),
                    elapsedMillis = elapsedMillis
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = StudioScrim
                ) {
                    Text(
                        text = if (isFrontCamera) "Front" else "Back",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onEndBroadcast,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LiveRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("go_live_end_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("End", fontWeight = FontWeight.Bold)
                }
            }
            Text(
                text = "$title • ${audience.label}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.go_live_local_notice),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.72f)
            )
        }

        // Bottom HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .align(Alignment.BottomCenter),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (notes.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(notes.takeLast(4), key = { it.id }) { note ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = StudioScrim
                        ) {
                            Text(
                                text = "@${note.authorHandle}: ${note.text}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiveControlIconButton(
                    icon = Icons.Outlined.Cameraswitch,
                    contentDescription = stringResource(R.string.go_live_flip_camera_cd),
                    onClick = onFlipCamera,
                    testTag = "go_live_flip_camera_button"
                )
                LiveControlIconButton(
                    icon = if (isTorchOn && !isFrontCamera) Icons.Outlined.FlashOn else Icons.Outlined.FlashOff,
                    contentDescription = stringResource(
                        if (isTorchOn) R.string.go_live_flash_off_cd else R.string.go_live_flash_on_cd
                    ),
                    active = isTorchOn && !isFrontCamera,
                    enabled = !isFrontCamera,
                    onClick = onToggleTorch,
                    testTag = "go_live_torch_button"
                )
                LiveControlIconButton(
                    icon = if (isMicMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                    contentDescription = stringResource(
                        if (isMicMuted) R.string.go_live_mic_unmute_cd else R.string.go_live_mic_mute_cd
                    ),
                    active = isMicMuted,
                    onClick = onToggleMic,
                    testTag = "go_live_mic_button"
                )
                LiveControlIconButton(
                    icon = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.go_live_share_stream_action),
                    onClick = onShare,
                    testTag = "go_live_share_button"
                )
                if (onAddToPlaylist != null) {
                    LiveControlIconButton(
                        icon = Icons.AutoMirrored.Outlined.PlaylistAdd,
                        contentDescription = stringResource(R.string.go_live_add_playlist_action),
                        onClick = onAddToPlaylist,
                        testTag = "go_live_camera_add_playlist_button"
                    )
                }
            }

            LiveHostNoteComposer(onAddNote = onAddNote)
        }
    }
}

@Composable
fun GoLiveScreenBroadcastStage(
    title: String,
    audience: LiveAudience,
    telemetry: ScreenBroadcastTelemetry,
    elapsedMillis: Long,
    isMicMuted: Boolean,
    notes: List<LiveHostNote>,
    onTogglePause: () -> Unit,
    onToggleMic: () -> Unit,
    onAddNote: (String) -> Unit,
    onShare: () -> Unit,
    onAddToPlaylist: (() -> Unit)? = null,
    onStopBroadcast: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioDark)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("go_live_screen_stage"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LivePulsingBadge(
                label = stringResource(R.string.go_live_screen_badge),
                elapsedMillis = elapsedMillis
            )
            Spacer(modifier = Modifier.weight(1f))
            if (onAddToPlaylist != null) {
                IconButton(
                    onClick = onAddToPlaylist,
                    modifier = Modifier.testTag("go_live_screen_add_playlist_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                        contentDescription = stringResource(R.string.go_live_add_playlist_action),
                        tint = Color.White
                    )
                }
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.testTag("go_live_screen_share_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.go_live_share_stream_action),
                    tint = Color.White
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${audience.label} • ${stringResource(R.string.go_live_local_notice)}",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }

        // Live preview viewport from MediaProjection VirtualDisplay
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = StudioSurface,
            border = BorderStroke(1.dp, if (telemetry.isPaused) Color.White.copy(alpha = 0.25f) else LiveRed.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                val frame = telemetry.latestFrame
                if (frame != null && !frame.isRecycled) {
                    Image(
                        bitmap = frame.asImageBitmap(),
                        contentDescription = stringResource(R.string.go_live_screen_title),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ScreenShare,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = if (telemetry.isRunning) {
                                "Capturing screen frames…"
                            } else {
                                "Waiting for screen capture stream…"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                if (telemetry.isPaused) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = StudioScrim
                    ) {
                        Text(
                            text = "Preview Paused",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Real telemetry strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TelemetryPill(
                label = "Resolution",
                value = LiveBroadcastHelper.resolutionLabelFor(telemetry.captureWidth, telemetry.captureHeight),
                modifier = Modifier.weight(1f)
            )
            TelemetryPill(
                label = "Frames",
                value = telemetry.framesCaptured.toString(),
                modifier = Modifier.weight(1f)
            )
            TelemetryPill(
                label = "Audio",
                value = if (isMicMuted) "Muted" else "Mic On",
                modifier = Modifier.weight(1f)
            )
        }

        if (notes.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "@${notes.last().authorHandle}: ${notes.last().text}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        LiveHostNoteComposer(onAddNote = onAddNote)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiveControlIconButton(
                icon = if (telemetry.isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                contentDescription = if (telemetry.isPaused) "Resume preview" else "Pause preview",
                active = telemetry.isPaused,
                onClick = onTogglePause,
                testTag = "go_live_screen_pause_button"
            )
            LiveControlIconButton(
                icon = if (isMicMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                contentDescription = stringResource(
                    if (isMicMuted) R.string.go_live_mic_unmute_cd else R.string.go_live_mic_mute_cd
                ),
                active = isMicMuted,
                onClick = onToggleMic,
                testTag = "go_live_screen_mic_button"
            )
            Button(
                onClick = onStopBroadcast,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LiveRed,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("go_live_stop_screen_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Stop,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.go_live_stop_screen_action),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun GoLiveEndedSummaryStage(
    summary: LiveBroadcastSummary,
    isUploading: Boolean = false,
    isUploaded: Boolean = false,
    onUploadStream: (() -> Unit)? = null,
    onAddToPlaylist: (() -> Unit)? = null,
    onShareSummary: () -> Unit,
    onGoLiveAgain: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = palette.surfaceElevated,
            border = BorderStroke(0.75.dp, palette.hairline),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_live_summary_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = palette.actionBlue,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = stringResource(R.string.go_live_summary_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
                Text(
                    text = summary.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.ink,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${summary.mode.label} • ${summary.audience.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SummaryStatBox("Duration", LiveBroadcastHelper.formatDuration(summary.durationMillis), Modifier.weight(1f))
                    SummaryStatBox("Notes", summary.notesCount.toString(), Modifier.weight(1f))
                    if (summary.mode == LiveBroadcastMode.SCREEN) {
                        SummaryStatBox("Frames", summary.framesCaptured.toString(), Modifier.weight(1f))
                    } else {
                        SummaryStatBox("Audio", if (summary.isMicMutedAtEnd) "Muted" else "Mic On", Modifier.weight(1f))
                    }
                }
                if (onUploadStream != null) {
                    Button(
                        onClick = onUploadStream,
                        enabled = !isUploading && !isUploaded,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LiveRed,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("go_live_upload_stream_button")
                    ) {
                        when {
                            isUploading -> {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Uploading…")
                            }
                            isUploaded -> {
                                Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.go_live_uploaded_stream_label), fontWeight = FontWeight.Bold)
                            }
                            else -> {
                                Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.go_live_upload_stream_action), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Button(
                    onClick = onShareSummary,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("go_live_summary_share_button")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.go_live_share_stream_action))
                }
                if (onAddToPlaylist != null) {
                    OutlinedButton(
                        onClick = onAddToPlaylist,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("go_live_summary_add_playlist_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.PlaylistAdd,
                            contentDescription = null,
                            tint = palette.ink,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.go_live_add_playlist_action), color = palette.ink)
                    }
                }
                OutlinedButton(
                    onClick = onGoLiveAgain,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("go_live_again_button")
                ) {
                    Text(stringResource(R.string.go_live_again_action), color = palette.ink)
                }
                OutlinedButton(
                    onClick = onDone,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("go_live_done_button")
                ) {
                    Text(stringResource(R.string.signup_finish_action), color = palette.mutedInk)
                }
            }
        }
    }
}

@Composable
private fun LiveControlIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    active: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = if (active) LiveRed else StudioScrim,
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = if (enabled) 0.35f else 0.12f)),
        modifier = Modifier.size(48.dp)
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White.copy(alpha = if (enabled) 1f else 0.38f),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun LiveHostNoteComposer(onAddNote: (String) -> Unit) {
    var draft by remember { mutableStateOf("") }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it.take(LiveBroadcastHelper.MAX_NOTE_LENGTH) },
            placeholder = {
                Text(
                    text = stringResource(R.string.go_live_note_hint),
                    color = Color.White.copy(alpha = 0.6f)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White.copy(alpha = 0.7f),
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedContainerColor = StudioScrim,
                unfocusedContainerColor = StudioScrim
            ),
            modifier = Modifier
                .weight(1f)
                .testTag("go_live_note_input")
        )
        Surface(
            shape = CircleShape,
            color = LiveRed,
            modifier = Modifier.size(48.dp)
        ) {
            IconButton(
                onClick = {
                    val clean = draft.trim()
                    if (clean.isNotEmpty()) {
                        onAddNote(clean)
                        draft = ""
                    }
                },
                modifier = Modifier.testTag("go_live_note_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = stringResource(R.string.messages_send_action),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.12f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.canvas,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = palette.ink,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedInk,
                maxLines = 1
            )
        }
    }
}
