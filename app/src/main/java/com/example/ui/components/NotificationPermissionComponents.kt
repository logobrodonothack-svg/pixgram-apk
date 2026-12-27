package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.AccountPreferencesStore
import com.example.data.local.PushNotificationSoundPreset
import com.example.data.model.FeedPost
import com.example.data.model.SubscriptionItem
import com.example.notifications.PixgramNotificationManager
import com.example.ui.ShortsErrorReason
import com.example.ui.theme.PixgramTheme

@Composable
fun rememberSystemNotificationPermissionState(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var systemAllowed by remember {
        mutableStateOf(PixgramNotificationManager.hasSystemNotificationPermission(context))
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                systemAllowed = PixgramNotificationManager.hasSystemNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    return systemAllowed
}

@Composable
fun NotificationStatusCard(
    pushNotificationsEnabled: Boolean,
    onSetPushNotificationsEnabled: (Boolean) -> Unit,
    onStatusMessage: (String) -> Unit = {},
    onDismissCard: (() -> Unit)? = null,
    showTestAndSystemActions: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val systemAllowed = rememberSystemNotificationPermissionState()
    val isPushAllowed = systemAllowed && pushNotificationsEnabled

    var showRationaleDialog by remember { mutableStateOf(false) }
    var deniedPermanently by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            deniedPermanently = false
            PixgramNotificationManager.ensureChannels(context)
            onSetPushNotificationsEnabled(true)
            PixgramNotificationManager.postWelcomePushAllowedNotification(context)
            onStatusMessage(context.getString(R.string.push_notifications_allowed))
        } else {
            val shouldShowRationale = PixgramNotificationManager.shouldShowPermissionRationale(context)
            deniedPermanently = !shouldShowRationale
            onSetPushNotificationsEnabled(false)
            onStatusMessage("Notification permission denied")
        }
    }

    val requestAllowNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                PixgramNotificationManager.hasSystemNotificationPermission(context) -> {
                    deniedPermanently = false
                    PixgramNotificationManager.ensureChannels(context)
                    onSetPushNotificationsEnabled(true)
                    PixgramNotificationManager.postWelcomePushAllowedNotification(context)
                    onStatusMessage(context.getString(R.string.push_notifications_allowed))
                }
                PixgramNotificationManager.shouldShowPermissionRationale(context) -> {
                    showRationaleDialog = true
                }
                deniedPermanently -> {
                    PixgramNotificationManager.openAppNotificationSettings(context)
                }
                else -> {
                    runCatching { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                }
            }
        } else {
            if (NotificationManagerCompat.from(context).areNotificationsEnabled()) {
                PixgramNotificationManager.ensureChannels(context)
                onSetPushNotificationsEnabled(true)
                PixgramNotificationManager.postWelcomePushAllowedNotification(context)
                onStatusMessage(context.getString(R.string.push_notifications_allowed))
            } else {
                PixgramNotificationManager.openAppNotificationSettings(context)
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isPushAllowed) Color(0xFFEAF7EE) else palette.surfaceElevated,
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 0.75.dp,
                color = if (isPushAllowed) Color(0xFF2E7D32).copy(alpha = 0.35f) else palette.hairline,
                shape = RoundedCornerShape(16.dp)
            )
            .testTag(if (isPushAllowed) "push_notifications_allowed_card" else "allow_notifications_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPushAllowed) Color(0xFF2E7D32).copy(alpha = 0.14f)
                            else palette.ink.copy(alpha = 0.08f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPushAllowed) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = if (isPushAllowed) Color(0xFF2E7D32) else palette.ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isPushAllowed) {
                                stringResource(R.string.push_notifications_allowed)
                            } else {
                                stringResource(R.string.allow_notifications_title)
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isPushAllowed) Color(0xFF1B5E20) else palette.ink,
                            modifier = Modifier.testTag(
                                if (isPushAllowed) "push_notifications_allowed_label" else "allow_notifications_label"
                            )
                        )
                        if (isPushAllowed) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = stringResource(R.string.push_notifications_allowed),
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = when {
                            isPushAllowed -> stringResource(R.string.push_notifications_allowed_desc)
                            deniedPermanently -> stringResource(R.string.push_notifications_denied_desc)
                            else -> stringResource(R.string.allow_notifications_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isPushAllowed) Color(0xFF2E7D32) else palette.mutedInk
                    )
                }
                if (onDismissCard != null) {
                    IconButton(
                        onClick = onDismissCard,
                        modifier = Modifier.testTag("dismiss_notifications_banner")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = palette.mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isPushAllowed) {
                    Button(
                        onClick = requestAllowNotifications,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.ink,
                            contentColor = palette.canvas
                        ),
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("allow_notifications_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (deniedPermanently) {
                                stringResource(R.string.open_notification_settings)
                            } else {
                                stringResource(R.string.allow_notifications_title)
                            }
                        )
                    }
                    if (deniedPermanently && showTestAndSystemActions && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        OutlinedButton(
                            onClick = { runCatching { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) } },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Retry", color = palette.ink)
                        }
                    }
                } else if (showTestAndSystemActions) {
                    OutlinedButton(
                        onClick = {
                            val activePreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
                            val sent = PixgramNotificationManager.postTestNotification(context)
                            onStatusMessage(
                                if (sent) "Test notification sent (${activePreset.displayName})"
                                else "Enable notifications in Android Settings"
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("send_test_notification_button")
                    ) {
                        Text(
                            text = stringResource(R.string.send_test_notification),
                            color = Color(0xFF1B5E20)
                        )
                    }
                    TextButton(
                        onClick = { PixgramNotificationManager.openAppNotificationSettings(context) },
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = "Settings",
                            color = Color(0xFF1B5E20)
                        )
                    }
                }
            }
        }
    }

    if (showRationaleDialog) {
        AlertDialog(
            onDismissRequest = { showRationaleDialog = false },
            containerColor = palette.canvas,
            title = {
                Text(
                    text = stringResource(R.string.notification_permission_rationale_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.ink
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.notification_permission_rationale_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRationaleDialog = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            runCatching { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.canvas
                    )
                ) {
                    Text(stringResource(R.string.allow_notifications_title))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRationaleDialog = false }) {
                    Text(stringResource(R.string.cancel_action), color = palette.mutedInk)
                }
            }
        )
    }
}

@Composable
fun PushNotificationSoundCard(
    selectedSoundKey: String,
    onSelectSoundKey: (String) -> Unit,
    onStatusMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val activePreset = remember(selectedSoundKey) {
        PushNotificationSoundPreset.fromKey(selectedSoundKey)
    }
    val previewPlayer = remember { NotificationSoundPreviewPlayer() }
    var playingSoundKey by remember { mutableStateOf<String?>(null) }
    var showSoundPickerDialog by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            previewPlayer.stop()
        }
    }

    val togglePreview: (PushNotificationSoundPreset) -> Unit = { preset ->
        if (playingSoundKey == preset.key) {
            previewPlayer.stop()
            playingSoundKey = null
        } else if (preset == PushNotificationSoundPreset.SILENT) {
            previewPlayer.stop()
            playingSoundKey = null
            onStatusMessage("Silent mode plays no notification sound")
        } else {
            playingSoundKey = preset.key
            previewPlayer.playPreset(
                context = context,
                preset = preset,
                onFinished = {
                    if (playingSoundKey == preset.key) {
                        playingSoundKey = null
                    }
                }
            )
        }
    }

    val isActivePlaying = playingSoundKey == activePreset.key

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surfaceElevated,
        modifier = modifier
            .fillMaxWidth()
            .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
            .clickable { showSoundPickerDialog = true }
            .testTag("settings_push_notification_sound_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (activePreset == PushNotificationSoundPreset.WE_WISH_YOU_A_MERRY_CHRISTMAS) {
                                palette.actionBlue.copy(alpha = 0.14f)
                            } else {
                                palette.ink.copy(alpha = 0.08f)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (activePreset) {
                            PushNotificationSoundPreset.SILENT -> Icons.Outlined.NotificationsOff
                            PushNotificationSoundPreset.SYSTEM_DEFAULT -> Icons.Outlined.Notifications
                            PushNotificationSoundPreset.WE_WISH_YOU_A_MERRY_CHRISTMAS -> Icons.Outlined.MusicNote
                        },
                        contentDescription = stringResource(R.string.push_notifications_sound_title),
                        tint = if (activePreset == PushNotificationSoundPreset.WE_WISH_YOU_A_MERRY_CHRISTMAS) {
                            palette.actionBlue
                        } else {
                            palette.ink
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.push_notifications_sound_title),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.canvas,
                            modifier = Modifier.border(0.75.dp, palette.hairline, RoundedCornerShape(50))
                        ) {
                            Text(
                                text = stringResource(R.string.push_notifications_sound_active_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.actionBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = activePreset.displayName,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink,
                        modifier = Modifier.testTag("settings_push_sound_selected_label")
                    )
                    Text(
                        text = activePreset.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activePreset != PushNotificationSoundPreset.SILENT) {
                    Button(
                        onClick = { togglePreview(activePreset) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActivePlaying) palette.actionBlue else palette.ink,
                            contentColor = palette.canvas
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_push_sound_preview_button")
                    ) {
                        Icon(
                            imageVector = if (isActivePlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                            contentDescription = if (isActivePlaying) {
                                stringResource(R.string.push_notifications_sound_stop)
                            } else {
                                stringResource(R.string.push_notifications_sound_preview)
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isActivePlaying) {
                                stringResource(R.string.push_notifications_sound_stop)
                            } else {
                                stringResource(R.string.push_notifications_sound_preview)
                            }
                        )
                    }
                }
                OutlinedButton(
                    onClick = { showSoundPickerDialog = true },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("settings_push_sound_choose_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.push_notifications_sound_change),
                        color = palette.ink
                    )
                }
            }
        }
    }

    if (showSoundPickerDialog) {
        AlertDialog(
            onDismissRequest = {
                previewPlayer.stop()
                playingSoundKey = null
                showSoundPickerDialog = false
            },
            containerColor = palette.canvas,
            modifier = Modifier.testTag("settings_push_sound_picker_dialog"),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MusicNote,
                        contentDescription = null,
                        tint = palette.actionBlue
                    )
                    Text(
                        text = stringResource(R.string.push_notifications_sound_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.ink
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.push_notifications_sound_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                    PushNotificationSoundPreset.entries.forEach { preset ->
                        val isSelected = preset == activePreset
                        val isRowPlaying = playingSoundKey == preset.key
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) palette.surfaceElevated else palette.canvas,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isSelected) 1.25.dp else 0.75.dp,
                                    color = if (isSelected) palette.actionBlue else palette.hairline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    onSelectSoundKey(preset.key)
                                    PixgramNotificationManager.ensureChannelsForSound(context, preset)
                                    onStatusMessage("Push sound set to ${preset.displayName}")
                                    if (preset == PushNotificationSoundPreset.SILENT) {
                                        previewPlayer.stop()
                                        playingSoundKey = null
                                    } else {
                                        playingSoundKey = preset.key
                                        previewPlayer.playPreset(
                                            context = context,
                                            preset = preset,
                                            onFinished = {
                                                if (playingSoundKey == preset.key) {
                                                    playingSoundKey = null
                                                }
                                            }
                                        )
                                    }
                                }
                                .testTag("push_sound_option_${preset.channelSuffix}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = null
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                        ),
                                        color = palette.ink
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedInk
                                    )
                                }
                                if (preset != PushNotificationSoundPreset.SILENT) {
                                    IconButton(
                                        onClick = { togglePreview(preset) },
                                        modifier = Modifier.testTag("push_sound_row_preview_${preset.channelSuffix}")
                                    ) {
                                        Icon(
                                            imageVector = if (isRowPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                            contentDescription = if (isRowPlaying) {
                                                stringResource(R.string.push_notifications_sound_stop)
                                            } else {
                                                stringResource(R.string.push_notifications_sound_preview)
                                            },
                                            tint = if (isRowPlaying) palette.actionBlue else palette.ink
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        previewPlayer.stop()
                        playingSoundKey = null
                        showSoundPickerDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier.testTag("push_sound_picker_done_button")
                ) {
                    Text(stringResource(R.string.push_notifications_sound_done))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val sent = PixgramNotificationManager.postTestNotification(context)
                        onStatusMessage(
                            if (sent) "Test notification sent (${activePreset.displayName})"
                            else "Allow push notifications to test system alert"
                        )
                    },
                    modifier = Modifier.testTag("push_sound_picker_test_button")
                ) {
                    Text(
                        text = stringResource(R.string.send_test_notification),
                        color = palette.actionBlue
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsOverlayScreen(
    pushNotificationsEnabled: Boolean,
    pushNotificationSound: String = AccountPreferencesStore.DEFAULT_PUSH_NOTIFICATION_SOUND,
    notifyCreatorsEnabled: Boolean,
    notifyInteractionsEnabled: Boolean,
    notifyShortsEnabled: Boolean,
    subscriptions: List<SubscriptionItem>,
    recentPosts: List<FeedPost>,
    onSetPushNotificationsEnabled: (Boolean) -> Unit,
    onSetPushNotificationSound: (String) -> Unit = {},
    onSetNotifyCreatorsEnabled: (Boolean) -> Unit,
    onSetNotifyInteractionsEnabled: (Boolean) -> Unit,
    onSetNotifyShortsEnabled: (Boolean) -> Unit,
    onOpenSubscriptions: () -> Unit,
    onStatusMessage: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isTopLevelTab: Boolean = false,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    errorReason: ShortsErrorReason? = null,
    onRetry: () -> Unit = {},
    onDismissError: (() -> Unit)? = null,
    onOpenSupportHelp: () -> Unit = {}
) {
    if (!isTopLevelTab) {
        BackHandler(onBack = onDismiss)
    }

    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val bottomBarPadding = if (isTopLevelTab) LocalPixgramBottomBarPadding.current else 0.dp
    val pullToRefreshState = rememberPullToRefreshState()

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("notifications_page_root"),
        color = palette.canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .let { base -> if (isTopLevelTab) base else base.navigationBarsPadding() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = if (isTopLevelTab) 16.dp else 8.dp,
                        end = 8.dp,
                        top = 8.dp,
                        bottom = 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isTopLevelTab) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("notifications_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = palette.ink
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.notifications_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRetry,
                    enabled = !isLoading,
                    modifier = Modifier.testTag("notifications_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.retry_action),
                        tint = palette.ink
                    )
                }
                IconButton(
                    onClick = { PixgramNotificationManager.openAppNotificationSettings(context) },
                    modifier = Modifier.testTag("notifications_system_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.open_notification_settings),
                        tint = palette.ink
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            PullToRefreshBox(
                isRefreshing = isLoading,
                onRefresh = onRetry,
                state = pullToRefreshState,
                indicator = {
                    PullToRefreshDefaults.Indicator(
                        state = pullToRefreshState,
                        isRefreshing = isLoading,
                        containerColor = palette.surfaceElevated,
                        color = palette.ink,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize()
                        .align(Alignment.TopCenter),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 16.dp + bottomBarPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isLoading && errorMessage == null) {
                        item(key = "notifications_loading_strip") {
                            PageLoadingStatusStrip(
                                label = stringResource(R.string.notifications_loading_label),
                                testTag = "notifications_loading_banner"
                            )
                        }
                    }
                    if (errorMessage != null || errorReason != null) {
                        item(key = "notifications_error_card") {
                            PageLoadingErrorCard(
                                reason = errorReason,
                                errorMessage = errorMessage,
                                isLoading = isLoading,
                                loadingLabel = stringResource(R.string.notifications_loading_label),
                                onRetry = onRetry,
                                onDismiss = onDismissError,
                                onOpenSupportHelp = onOpenSupportHelp,
                                testTagPrefix = "notifications"
                            )
                        }
                    }
                    item(key = "notification_status_card") {
                        NotificationStatusCard(
                            pushNotificationsEnabled = pushNotificationsEnabled,
                            onSetPushNotificationsEnabled = onSetPushNotificationsEnabled,
                            onStatusMessage = onStatusMessage,
                            showTestAndSystemActions = true
                        )
                    }

                    item(key = "notification_sound_card") {
                        PushNotificationSoundCard(
                            selectedSoundKey = pushNotificationSound,
                            onSelectSoundKey = onSetPushNotificationSound,
                            onStatusMessage = onStatusMessage
                        )
                    }

                    item(key = "notification_preferences_section") {
                        Text(
                            text = "Alert Preferences",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.mutedInk,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                                .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
                        ) {
                            Column {
                                NotificationCategoryToggleRow(
                                    icon = Icons.Outlined.PersonAdd,
                                    label = stringResource(R.string.notify_creators_label),
                                    checked = notifyCreatorsEnabled,
                                    onCheckedChange = onSetNotifyCreatorsEnabled,
                                    tag = "notify_creators_switch"
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                                NotificationCategoryToggleRow(
                                    icon = Icons.Outlined.FavoriteBorder,
                                    label = stringResource(R.string.notify_interactions_label),
                                    checked = notifyInteractionsEnabled,
                                    onCheckedChange = onSetNotifyInteractionsEnabled,
                                    tag = "notify_interactions_switch"
                                )
                                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                                NotificationCategoryToggleRow(
                                    icon = Icons.Outlined.Movie,
                                    label = stringResource(R.string.notify_shorts_label),
                                    checked = notifyShortsEnabled,
                                    onCheckedChange = onSetNotifyShortsEnabled,
                                    tag = "notify_shorts_switch"
                                )
                            }
                        }
                    }

                    item(key = "recent_activity_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Updates",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.mutedInk,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = {
                                onDismiss()
                                onOpenSubscriptions()
                            }) {
                                Text("Subscriptions", color = palette.actionBlue)
                            }
                        }
                    }

                    val highlightPosts = recentPosts.take(6)
                    if (highlightPosts.isEmpty() && subscriptions.isEmpty()) {
                        item(key = "notifications_empty") {
                            Text(
                                text = "When creators you follow share new posts or Shorts, updates will appear here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.mutedInk,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        }
                    } else {
                        items(highlightPosts.distinctBy { it.id }, key = { "notif_post_${it.id}" }) { post ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onDismiss()
                                        onOpenSubscriptions()
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PixgramMediaImage(
                                    imageKey = post.authorAvatarKey,
                                    contentDescription = post.authorName,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "@${post.authorHandle} shared a ${if (post.isMultiItemPost) "${post.mediaCount}-item post" else post.mediaType}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = palette.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = post.caption.ifBlank { post.timeLabel },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.mutedInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                PixgramMediaImage(
                                    imageKey = post.imageKey,
                                    contentDescription = post.caption,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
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
private fun NotificationCategoryToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = palette.ink,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.ink,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
