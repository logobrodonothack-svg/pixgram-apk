package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MicOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.ScreenShare
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.LiveAudience
import com.example.data.model.LiveBroadcastHelper
import com.example.data.model.LiveBroadcastMode
import com.example.data.model.LiveBroadcastStage
import com.example.data.model.LiveBroadcastSummary
import com.example.data.model.LiveHostNote
import com.example.live.ScreenBroadcastService
import com.example.ui.components.GoLiveCameraStage
import com.example.ui.components.GoLiveEndedSummaryStage
import com.example.ui.components.GoLiveScreenBroadcastStage
import com.example.ui.theme.PixgramTheme
import kotlinx.coroutines.delay
import java.util.UUID

private val BroadcastRed = Color(0xFFE53935)

@Composable
fun GoLiveScreen(
    authorHandle: String,
    initialMode: LiveBroadcastMode = LiveBroadcastMode.CAMERA,
    isSignedIn: Boolean = true,
    onSignInClick: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onUploadStream: ((summary: LiveBroadcastSummary, onDone: (Boolean) -> Unit) -> Unit)? = null,
    onAddToPlaylist: ((LiveBroadcastSummary) -> Unit)? = null,
    onShareText: (text: String, title: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isSignedIn) {
        GoLiveAuthGateScreen(
            onSignInClick = onSignInClick,
            onSignUpClick = onSignUpClick,
            onBack = onBack,
            modifier = modifier
        )
        return
    }

    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val screenTelemetry by ScreenBroadcastService.telemetry.collectAsStateWithLifecycle()

    var selectedMode by remember(initialMode) { mutableStateOf(initialMode) }
    var stage by remember {
        mutableStateOf(
            if (ScreenBroadcastService.telemetry.value.isRunning) LiveBroadcastStage.LIVE
            else LiveBroadcastStage.SETUP
        )
    }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf(LiveAudience.PUBLIC) }
    var isMicMuted by remember { mutableStateOf(false) }
    var isFrontCamera by remember { mutableStateOf(true) }
    var isTorchOn by remember { mutableStateOf(false) }
    var startedAtMillis by remember { mutableLongStateOf(0L) }
    var elapsedMillis by remember { mutableLongStateOf(0L) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var summary by remember { mutableStateOf<LiveBroadcastSummary?>(null) }
    var isUploadingStream by remember { mutableStateOf(false) }
    var isStreamUploaded by remember { mutableStateOf(false) }
    val hostNotes = remember { mutableStateListOf<LiveHostNote>() }

    var hasCameraPermission by remember {
        mutableStateOf(hasPermission(context, Manifest.permission.CAMERA))
    }
    var hasMicPermission by remember {
        mutableStateOf(hasPermission(context, Manifest.permission.RECORD_AUDIO))
    }
    var hasNotificationPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                hasPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        )
    }

    val startCameraBroadcast: () -> Unit = {
        val resolvedTitle = LiveBroadcastHelper.normalizeTitle(title, LiveBroadcastMode.CAMERA)
        title = resolvedTitle
        hostNotes.clear()
        startedAtMillis = System.currentTimeMillis()
        elapsedMillis = 0L
        statusError = null
        stage = LiveBroadcastStage.LIVE
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCameraPermission = results[Manifest.permission.CAMERA] == true ||
            hasPermission(context, Manifest.permission.CAMERA)
        hasMicPermission = results[Manifest.permission.RECORD_AUDIO] == true ||
            hasPermission(context, Manifest.permission.RECORD_AUDIO)
        if (hasCameraPermission) {
            startCameraBroadcast()
        } else {
            statusError = context.getString(R.string.go_live_camera_permission_needed)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val mediaProjectionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val resolvedTitle = LiveBroadcastHelper.normalizeTitle(title, LiveBroadcastMode.SCREEN)
            title = resolvedTitle
            hostNotes.clear()
            startedAtMillis = System.currentTimeMillis()
            elapsedMillis = 0L
            statusError = null
            ScreenBroadcastService.start(
                context = context,
                resultCode = result.resultCode,
                data = result.data!!,
                title = resolvedTitle
            )
            stage = LiveBroadcastStage.LIVE
        } else {
            statusError = context.getString(R.string.go_live_screen_permission_denied)
        }
    }

    val endCurrentBroadcast: () -> Unit = {
        if (selectedMode == LiveBroadcastMode.SCREEN || screenTelemetry.isRunning) {
            ScreenBroadcastService.stop(context)
        }
        val finalDuration = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(elapsedMillis)
        summary = LiveBroadcastSummary(
            mode = selectedMode,
            title = LiveBroadcastHelper.normalizeTitle(title, selectedMode),
            description = description.trim(),
            audience = audience,
            durationMillis = finalDuration,
            resolutionLabel = if (selectedMode == LiveBroadcastMode.SCREEN) {
                LiveBroadcastHelper.resolutionLabelFor(
                    screenTelemetry.captureWidth,
                    screenTelemetry.captureHeight
                )
            } else {
                "Camera Live"
            },
            framesCaptured = screenTelemetry.framesCaptured,
            notesCount = hostNotes.size,
            isMicMutedAtEnd = isMicMuted
        )
        stage = LiveBroadcastStage.ENDED
    }

    BackHandler {
        when (stage) {
            LiveBroadcastStage.LIVE -> endCurrentBroadcast()
            LiveBroadcastStage.ENDED -> onBack()
            LiveBroadcastStage.SETUP -> onBack()
        }
    }

    LaunchedEffect(stage, startedAtMillis) {
        if (stage == LiveBroadcastStage.LIVE && startedAtMillis > 0L) {
            while (stage == LiveBroadcastStage.LIVE) {
                elapsedMillis = (System.currentTimeMillis() - startedAtMillis).coerceAtLeast(0L)
                delay(500L)
            }
        }
    }

    LaunchedEffect(screenTelemetry.isRunning) {
        if (screenTelemetry.isRunning && selectedMode != LiveBroadcastMode.SCREEN) {
            selectedMode = LiveBroadcastMode.SCREEN
            if (startedAtMillis == 0L) {
                startedAtMillis = screenTelemetry.startedAtMillis.takeIf { it > 0L }
                    ?: System.currentTimeMillis()
            }
            stage = LiveBroadcastStage.LIVE
        }
    }

    DisposableEffect(screenTelemetry.errorMessage) {
        val err = screenTelemetry.errorMessage
        if (!err.isNullOrBlank()) {
            statusError = err
            if (selectedMode == LiveBroadcastMode.SCREEN && stage == LiveBroadcastStage.LIVE) {
                stage = LiveBroadcastStage.SETUP
            }
            ScreenBroadcastService.clearError()
        }
        onDispose {}
    }

    val currentLiveSummary: () -> LiveBroadcastSummary = {
        LiveBroadcastSummary(
            mode = selectedMode,
            title = LiveBroadcastHelper.normalizeTitle(title, selectedMode),
            description = description.trim(),
            audience = audience,
            durationMillis = elapsedMillis,
            resolutionLabel = if (selectedMode == LiveBroadcastMode.SCREEN) {
                LiveBroadcastHelper.resolutionLabelFor(
                    screenTelemetry.captureWidth,
                    screenTelemetry.captureHeight
                )
            } else {
                "Camera Live"
            },
            framesCaptured = screenTelemetry.framesCaptured,
            notesCount = hostNotes.size,
            isMicMutedAtEnd = isMicMuted
        )
    }

    val shareLiveInfo: () -> Unit = {
        val liveSummary = currentLiveSummary()
        onShareText(
            LiveBroadcastHelper.buildShareMessage(liveSummary),
            liveSummary.title
        )
    }

    val addHostNote: (String) -> Unit = { text ->
        hostNotes.add(
            LiveHostNote(
                id = UUID.randomUUID().toString(),
                authorHandle = authorHandle.removePrefix("@").ifBlank { "creator" },
                text = text,
                elapsedMillis = elapsedMillis
            )
        )
    }

    when (stage) {
        LiveBroadcastStage.LIVE -> {
            if (selectedMode == LiveBroadcastMode.CAMERA) {
                GoLiveCameraStage(
                    title = LiveBroadcastHelper.normalizeTitle(title, LiveBroadcastMode.CAMERA),
                    audience = audience,
                    elapsedMillis = elapsedMillis,
                    isFrontCamera = isFrontCamera,
                    isTorchOn = isTorchOn,
                    isMicMuted = isMicMuted,
                    notes = hostNotes,
                    onFlipCamera = { isFrontCamera = !isFrontCamera },
                    onToggleTorch = { isTorchOn = !isTorchOn },
                    onToggleMic = { isMicMuted = !isMicMuted },
                    onAddNote = addHostNote,
                    onShare = shareLiveInfo,
                    onAddToPlaylist = onAddToPlaylist?.let { callback ->
                        { callback(currentLiveSummary()) }
                    },
                    onSwitchToScreen = {
                        selectedMode = LiveBroadcastMode.SCREEN
                        stage = LiveBroadcastStage.SETUP
                    },
                    onEndBroadcast = endCurrentBroadcast,
                    modifier = modifier
                )
            } else {
                GoLiveScreenBroadcastStage(
                    title = LiveBroadcastHelper.normalizeTitle(title, LiveBroadcastMode.SCREEN),
                    audience = audience,
                    telemetry = screenTelemetry,
                    elapsedMillis = elapsedMillis,
                    isMicMuted = isMicMuted,
                    notes = hostNotes,
                    onTogglePause = { ScreenBroadcastService.togglePause(context) },
                    onToggleMic = { isMicMuted = !isMicMuted },
                    onAddNote = addHostNote,
                    onShare = shareLiveInfo,
                    onAddToPlaylist = onAddToPlaylist?.let { callback ->
                        { callback(currentLiveSummary()) }
                    },
                    onStopBroadcast = endCurrentBroadcast,
                    modifier = modifier
                )
            }
        }

        LiveBroadcastStage.ENDED -> {
            val activeSummary = summary ?: LiveBroadcastSummary(
                mode = selectedMode,
                title = LiveBroadcastHelper.normalizeTitle(title, selectedMode),
                description = description.trim(),
                audience = audience,
                durationMillis = elapsedMillis,
                resolutionLabel = "—",
                framesCaptured = 0L,
                notesCount = hostNotes.size,
                isMicMutedAtEnd = isMicMuted
            )
            GoLiveEndedSummaryStage(
                summary = activeSummary,
                isUploading = isUploadingStream,
                isUploaded = isStreamUploaded,
                onUploadStream = onUploadStream?.let { upload ->
                    {
                        isUploadingStream = true
                        upload(activeSummary) { ok ->
                            isUploadingStream = false
                            if (ok) isStreamUploaded = true
                        }
                    }
                },
                onAddToPlaylist = onAddToPlaylist?.let { callback ->
                    { callback(activeSummary) }
                },
                onShareSummary = {
                    onShareText(
                        LiveBroadcastHelper.buildShareMessage(activeSummary),
                        activeSummary.title
                    )
                },
                onGoLiveAgain = {
                    summary = null
                    isUploadingStream = false
                    isStreamUploaded = false
                    elapsedMillis = 0L
                    stage = LiveBroadcastStage.SETUP
                },
                onDone = onBack,
                modifier = modifier
            )
        }

        LiveBroadcastStage.SETUP -> {
            Surface(
                modifier = modifier.fillMaxSize(),
                color = palette.canvas
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("go_live_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = palette.ink
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.go_live_title),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.ink
                            )
                            Text(
                                text = stringResource(R.string.go_live_subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedInk
                            )
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Two selectable mode cards
                        GoLiveModeOptionCard(
                            selected = selectedMode == LiveBroadcastMode.CAMERA,
                            icon = Icons.Outlined.Videocam,
                            title = stringResource(R.string.go_live_camera_title),
                            description = stringResource(R.string.go_live_camera_desc),
                            onClick = {
                                selectedMode = LiveBroadcastMode.CAMERA
                                statusError = null
                            },
                            testTag = "go_live_mode_camera_card"
                        )

                        GoLiveModeOptionCard(
                            selected = selectedMode == LiveBroadcastMode.SCREEN,
                            icon = Icons.Outlined.ScreenShare,
                            title = stringResource(R.string.go_live_screen_title),
                            description = stringResource(R.string.go_live_screen_desc),
                            onClick = {
                                selectedMode = LiveBroadcastMode.SCREEN
                                statusError = null
                            },
                            testTag = "go_live_mode_screen_card"
                        )

                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it.take(LiveBroadcastHelper.MAX_TITLE_LENGTH)
                                statusError = null
                            },
                            label = { Text(stringResource(R.string.go_live_stream_title_label)) },
                            placeholder = { Text(stringResource(R.string.go_live_stream_title_hint)) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("go_live_title_input")
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it.take(LiveBroadcastHelper.MAX_DESCRIPTION_LENGTH) },
                            label = { Text(stringResource(R.string.go_live_stream_desc_label)) },
                            placeholder = { Text(stringResource(R.string.go_live_stream_desc_hint)) },
                            minLines = 2,
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("go_live_description_input")
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.go_live_audience_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiveAudience.entries.forEach { option ->
                                    FilterChip(
                                        selected = audience == option,
                                        onClick = { audience = option },
                                        label = { Text(option.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = BroadcastRed,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("go_live_audience_${option.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            border = BorderStroke(0.75.dp, palette.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isMicMuted) Icons.Outlined.MicOff else Icons.Outlined.Mic,
                                    contentDescription = null,
                                    tint = palette.ink
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (isMicMuted) "Microphone muted" else "Microphone enabled",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.ink,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(
                                    checked = !isMicMuted,
                                    onCheckedChange = { enabled -> isMicMuted = !enabled },
                                    modifier = Modifier.testTag("go_live_mic_switch")
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.go_live_permissions_label),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PermissionChip(
                                    label = "Camera",
                                    granted = hasCameraPermission,
                                    icon = Icons.Outlined.Videocam,
                                    onClick = {
                                        cameraPermissionLauncher.launch(
                                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                PermissionChip(
                                    label = "Mic",
                                    granted = hasMicPermission,
                                    icon = Icons.Outlined.Mic,
                                    onClick = {
                                        cameraPermissionLauncher.launch(arrayOf(Manifest.permission.RECORD_AUDIO))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    PermissionChip(
                                        label = "Alerts",
                                        granted = hasNotificationPermission,
                                        icon = Icons.Outlined.Notifications,
                                        onClick = {
                                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        if (!statusError.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BroadcastRed.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = statusError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BroadcastRed,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.go_live_local_notice),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                statusError = null
                                if (selectedMode == LiveBroadcastMode.CAMERA) {
                                    if (hasCameraPermission) {
                                        startCameraBroadcast()
                                    } else {
                                        cameraPermissionLauncher.launch(
                                            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                        )
                                    }
                                } else {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    val projectionManager =
                                        context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
                                    if (projectionManager == null) {
                                        statusError = "Screen broadcast is unavailable on this device."
                                    } else {
                                        mediaProjectionLauncher.launch(projectionManager.createScreenCaptureIntent())
                                    }
                                }
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BroadcastRed,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("go_live_start_button")
                        ) {
                            Icon(
                                imageVector = if (selectedMode == LiveBroadcastMode.CAMERA) {
                                    Icons.Outlined.Videocam
                                } else {
                                    Icons.Outlined.ScreenShare
                                },
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(
                                    if (selectedMode == LiveBroadcastMode.CAMERA) {
                                        R.string.go_live_start_camera_action
                                    } else {
                                        R.string.go_live_start_screen_action
                                    }
                                ),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        if (onAddToPlaylist != null) {
                            OutlinedButton(
                                onClick = { onAddToPlaylist(currentLiveSummary()) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, palette.hairline),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("go_live_setup_add_playlist_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.PlaylistAdd,
                                    contentDescription = null,
                                    tint = palette.ink,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.go_live_add_playlist_action),
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoLiveModeOptionCard(
    selected: Boolean,
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    testTag: String
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) BroadcastRed.copy(alpha = 0.09f) else palette.surfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.75.dp,
            color = if (selected) BroadcastRed else palette.hairline
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (selected) BroadcastRed else palette.ink.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) Color.White else palette.ink,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.mutedInk
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = BroadcastRed,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun PermissionChip(
    label: String,
    granted: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (granted) palette.actionBlue.copy(alpha = 0.12f) else palette.surfaceElevated,
        border = BorderStroke(0.75.dp, if (granted) palette.actionBlue.copy(alpha = 0.5f) else palette.hairline),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (granted) Icons.Outlined.CheckCircle else icon,
                contentDescription = label,
                tint = if (granted) palette.actionBlue else palette.mutedInk,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (granted) palette.actionBlue else palette.ink,
                maxLines = 1
            )
        }
    }
}

private fun hasPermission(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

@Composable
private fun GoLiveAuthGateScreen(
    onSignInClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val palette = PixgramTheme.palette

    Surface(
        color = palette.canvas,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("go_live_auth_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Text(
                    text = stringResource(R.string.go_live_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(BroadcastRed.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Videocam,
                        contentDescription = null,
                        tint = BroadcastRed,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = stringResource(R.string.go_live_auth_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.go_live_auth_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Videocam,
                                contentDescription = null,
                                tint = BroadcastRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.go_live_camera_title),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink
                                )
                                Text(
                                    text = stringResource(R.string.go_live_camera_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.ScreenShare,
                                contentDescription = null,
                                tint = palette.actionBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.go_live_screen_title),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink
                                )
                                Text(
                                    text = stringResource(R.string.go_live_screen_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onSignInClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BroadcastRed,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("go_live_sign_in_button")
                ) {
                    Text(
                        text = stringResource(R.string.go_live_sign_in_action),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onSignUpClick,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("go_live_sign_up_button")
                ) {
                    Text(
                        text = stringResource(R.string.go_live_sign_up_action),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                }
            }
        }
    }
}

