package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.PixgramTab
import com.example.ui.components.ChromeInstallInfo
import com.example.ui.components.ChromeUpdateStatus
import com.example.ui.components.DuotoneIconBox
import com.example.ui.components.chromeStatusLabel
import com.example.ui.components.inspectInstalledChrome
import com.example.ui.components.isNetworkAvailable
import com.example.ui.theme.PixgramTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PixgramControlCenterScreen(
    isSignedIn: Boolean,
    isIncognito: Boolean,
    onToggleIncognito: (Boolean) -> Unit,
    isPrivateAccount: Boolean,
    onSetPrivateAccount: (Boolean) -> Unit,
    pushNotificationsEnabled: Boolean,
    onSetPushNotificationsEnabled: (Boolean) -> Unit,
    isLiquidGlassNav: Boolean,
    onSetLiquidGlassNav: (Boolean) -> Unit,
    isDuotoneIcons: Boolean,
    onSetDuotoneIcons: (Boolean) -> Unit,
    isMediaDockEnabled: Boolean,
    onSetMediaDockEnabled: (Boolean) -> Unit,
    hiddenTabs: Set<PixgramTab>,
    onToggleHiddenTab: (PixgramTab, Boolean) -> Unit,
    availableUpdateVersion: String,
    chromeInfo: ChromeInstallInfo,
    onOpenUpdateChrome: () -> Unit,
    onRefreshChromeInfo: (ChromeInstallInfo) -> Unit,
    onCheckAppUpdates: (() -> Unit)?,
    onOpenNotificationsCenter: (() -> Unit)?,
    onOpenAccountStatus: (() -> Unit)?,
    onOpenLoginDevices: (() -> Unit)?,
    onClearSearchHistory: (() -> Unit)?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onDismiss)

    val context = LocalContext.current
    val palette = PixgramTheme.palette
    var isOnline by remember(context) { mutableStateOf(isNetworkAvailable(context)) }
    var statusNotice by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier
            .fillMaxSize()
            .testTag("control_center_screen"),
        color = palette.canvas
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
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("control_center_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Text(
                    text = stringResource(R.string.control_center_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                )
                IconButton(
                    onClick = {
                        isOnline = isNetworkAvailable(context)
                        onRefreshChromeInfo(inspectInstalledChrome(context))
                        statusNotice = context.getString(R.string.update_chrome_checked_just_now)
                    },
                    modifier = Modifier.testTag("control_center_refresh_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.update_chrome_action_recheck),
                        tint = palette.ink
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status overview card
                item(key = "cc_status") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.surfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, palette.hairline, RoundedCornerShape(16.dp))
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.control_center_status_section),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.mutedInk
                                    )
                                    Text(
                                        text = "Pixgram v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = palette.ink
                                    )
                                }
                                StatusBadgePill(
                                    label = if (isOnline) {
                                        stringResource(R.string.control_center_status_online)
                                    } else {
                                        stringResource(R.string.control_center_status_offline)
                                    },
                                    color = if (isOnline) Color(0xFF1F9D55) else palette.badgeRed,
                                    icon = if (isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusBadgePill(
                                    label = if (isSignedIn) {
                                        stringResource(R.string.control_center_status_signed_in)
                                    } else {
                                        stringResource(R.string.control_center_status_guest)
                                    },
                                    color = palette.actionBlue,
                                    icon = null
                                )
                                StatusBadgePill(
                                    label = if (chromeInfo.installed && !chromeInfo.versionName.isNullOrBlank()) {
                                        stringResource(R.string.update_chrome_installed_format, chromeInfo.versionName)
                                    } else {
                                        chromeStatusLabel(chromeInfo.status)
                                    },
                                    color = when (chromeInfo.status) {
                                        ChromeUpdateStatus.UP_TO_DATE -> Color(0xFF1F9D55)
                                        ChromeUpdateStatus.UPDATE_RECOMMENDED,
                                        ChromeUpdateStatus.DISABLED -> Color(0xFFD97706)
                                        ChromeUpdateStatus.NOT_INSTALLED -> palette.badgeRed
                                    },
                                    icon = Icons.Outlined.Language
                                )
                            }

                            if (statusNotice != null) {
                                Text(
                                    text = statusNotice!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.actionBlue
                                )
                            }
                        }
                    }
                }

                // Quick toggles 2-column grid
                item(key = "cc_toggles") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.control_center_quick_toggles),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mutedInk,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ControlToggleTile(
                                icon = Icons.Outlined.VisibilityOff,
                                label = stringResource(R.string.control_center_toggle_incognito),
                                active = isIncognito,
                                testTagName = "cc_toggle_incognito",
                                onClick = { onToggleIncognito(!isIncognito) },
                                modifier = Modifier.weight(1f)
                            )
                            ControlToggleTile(
                                icon = Icons.Outlined.Lock,
                                label = stringResource(R.string.control_center_toggle_private),
                                active = isPrivateAccount,
                                testTagName = "cc_toggle_private",
                                onClick = { onSetPrivateAccount(!isPrivateAccount) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ControlToggleTile(
                                icon = Icons.Outlined.Notifications,
                                label = stringResource(R.string.control_center_toggle_notifications),
                                active = pushNotificationsEnabled,
                                testTagName = "cc_toggle_notifications",
                                onClick = { onSetPushNotificationsEnabled(!pushNotificationsEnabled) },
                                modifier = Modifier.weight(1f)
                            )
                            ControlToggleTile(
                                icon = Icons.Outlined.AutoAwesome,
                                label = stringResource(R.string.control_center_toggle_liquid_glass),
                                active = isLiquidGlassNav,
                                testTagName = "cc_toggle_liquid_glass",
                                onClick = { onSetLiquidGlassNav(!isLiquidGlassNav) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ControlToggleTile(
                                icon = Icons.Outlined.Palette,
                                label = stringResource(R.string.control_center_toggle_duotone),
                                active = isDuotoneIcons,
                                testTagName = "cc_toggle_duotone",
                                onClick = { onSetDuotoneIcons(!isDuotoneIcons) },
                                modifier = Modifier.weight(1f)
                            )
                            ControlToggleTile(
                                icon = Icons.Outlined.ViewAgenda,
                                label = stringResource(R.string.control_center_toggle_media_dock),
                                active = isMediaDockEnabled,
                                testTagName = "cc_toggle_media_dock",
                                onClick = { onSetMediaDockEnabled(!isMediaDockEnabled) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Bottom navigation tabs quick chips
                item(key = "cc_tabs") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.surfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.control_center_tabs_section),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = palette.ink,
                                    modifier = Modifier.weight(1f)
                                )
                                if (hiddenTabs.isNotEmpty()) {
                                    TextButton(
                                        onClick = { PixgramTab.entries.forEach { onToggleHiddenTab(it, false) } },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("cc_show_all_tabs_button")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.settings_show_all_tabs),
                                            color = palette.actionBlue,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = stringResource(R.string.control_center_tabs_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TabVisibilityChip(
                                    label = stringResource(R.string.nav_home),
                                    visible = PixgramTab.HOME !in hiddenTabs,
                                    tag = "cc_tab_chip_home",
                                    onClick = { onToggleHiddenTab(PixgramTab.HOME, PixgramTab.HOME !in hiddenTabs) }
                                )
                                TabVisibilityChip(
                                    label = stringResource(R.string.nav_shorts),
                                    visible = PixgramTab.SHORTS !in hiddenTabs,
                                    tag = "cc_tab_chip_shorts",
                                    onClick = { onToggleHiddenTab(PixgramTab.SHORTS, PixgramTab.SHORTS !in hiddenTabs) }
                                )
                                TabVisibilityChip(
                                    label = stringResource(R.string.nav_subscriptions),
                                    visible = PixgramTab.SUBSCRIPTIONS !in hiddenTabs,
                                    tag = "cc_tab_chip_subscriptions",
                                    onClick = { onToggleHiddenTab(PixgramTab.SUBSCRIPTIONS, PixgramTab.SUBSCRIPTIONS !in hiddenTabs) }
                                )
                                TabVisibilityChip(
                                    label = stringResource(R.string.nav_notifications),
                                    visible = PixgramTab.NOTIFICATIONS !in hiddenTabs,
                                    tag = "cc_tab_chip_notifications",
                                    onClick = { onToggleHiddenTab(PixgramTab.NOTIFICATIONS, PixgramTab.NOTIFICATIONS !in hiddenTabs) }
                                )
                                TabVisibilityChip(
                                    label = stringResource(R.string.nav_library),
                                    visible = PixgramTab.LIBRARY !in hiddenTabs,
                                    tag = "cc_tab_chip_library",
                                    onClick = { onToggleHiddenTab(PixgramTab.LIBRARY, PixgramTab.LIBRARY !in hiddenTabs) }
                                )
                            }
                        }
                    }
                }

                // Browser & updates card
                item(key = "cc_browser_updates") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.control_center_browser_updates_section),
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.mutedInk,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.surfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                ControlCenterActionRow(
                                    icon = Icons.Outlined.Language,
                                    accentColor = palette.actionBlue,
                                    title = stringResource(R.string.update_chrome_title),
                                    subtitle = if (chromeInfo.installed && !chromeInfo.versionName.isNullOrBlank()) {
                                        "${chromeInfo.versionName} • ${chromeStatusLabel(chromeInfo.status)}"
                                    } else {
                                        chromeStatusLabel(chromeInfo.status)
                                    },
                                    tag = "cc_update_chrome_row",
                                    onClick = onOpenUpdateChrome
                                )
                                if (onCheckAppUpdates != null) {
                                    HorizontalDivider(
                                        thickness = 0.5.dp,
                                        color = palette.hairline,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                    ControlCenterActionRow(
                                        icon = Icons.Outlined.SystemUpdate,
                                        accentColor = palette.actionBlue,
                                        title = stringResource(R.string.settings_app_updates_section),
                                        subtitle = stringResource(
                                            R.string.settings_app_updates_latest_format,
                                            availableUpdateVersion
                                        ),
                                        tag = "cc_app_updates_row",
                                        onClick = onCheckAppUpdates
                                    )
                                }
                            }
                        }
                    }
                }

                // Quick actions card
                if (onOpenNotificationsCenter != null || onOpenAccountStatus != null || onOpenLoginDevices != null || onClearSearchHistory != null) {
                    item(key = "cc_quick_actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.control_center_quick_actions_section),
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.mutedInk,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.surfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    var needsDivider = false
                                    if (onOpenNotificationsCenter != null) {
                                        ControlCenterActionRow(
                                            icon = Icons.Outlined.Notifications,
                                            accentColor = palette.actionBlue,
                                            title = stringResource(R.string.notifications_title),
                                            subtitle = stringResource(R.string.allow_notifications_title),
                                            tag = "cc_notifications_row",
                                            onClick = onOpenNotificationsCenter
                                        )
                                        needsDivider = true
                                    }
                                    if (onOpenAccountStatus != null) {
                                        if (needsDivider) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = palette.hairline,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                        }
                                        ControlCenterActionRow(
                                            icon = Icons.Outlined.VerifiedUser,
                                            accentColor = palette.actionBlue,
                                            title = stringResource(R.string.account_status_title),
                                            subtitle = stringResource(R.string.account_status_settings_sub),
                                            tag = "cc_account_status_row",
                                            onClick = onOpenAccountStatus
                                        )
                                        needsDivider = true
                                    }
                                    if (onOpenLoginDevices != null) {
                                        if (needsDivider) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = palette.hairline,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                        }
                                        ControlCenterActionRow(
                                            icon = Icons.Outlined.Devices,
                                            accentColor = palette.actionBlue,
                                            title = stringResource(R.string.login_device_title),
                                            subtitle = stringResource(R.string.login_device_settings_sub),
                                            tag = "cc_login_devices_row",
                                            onClick = onOpenLoginDevices
                                        )
                                        needsDivider = true
                                    }
                                    if (onClearSearchHistory != null) {
                                        if (needsDivider) {
                                            HorizontalDivider(
                                                thickness = 0.5.dp,
                                                color = palette.hairline,
                                                modifier = Modifier.padding(horizontal = 14.dp)
                                            )
                                        }
                                        ControlCenterActionRow(
                                            icon = Icons.Outlined.DeleteOutline,
                                            accentColor = palette.badgeRed,
                                            title = stringResource(R.string.control_center_clear_search_history),
                                            subtitle = stringResource(R.string.cd_clear_search),
                                            tag = "cc_clear_search_row",
                                            onClick = {
                                                onClearSearchHistory()
                                                statusNotice = context.getString(R.string.control_center_search_history_cleared)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadgePill(
    label: String,
    color: Color,
    icon: ImageVector?
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .border(0.75.dp, color.copy(alpha = 0.35f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ControlToggleTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    testTagName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val containerColor = if (active) palette.actionBlue else palette.surfaceElevated
    val contentColor = if (active) Color.White else palette.ink
    val subColor = if (active) Color.White.copy(alpha = 0.85f) else palette.mutedInk

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
            .heightIn(min = 76.dp)
            .border(
                width = 0.75.dp,
                color = if (active) palette.actionBlue else palette.hairline,
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (active) Color.White.copy(alpha = 0.2f)
                            else palette.canvas
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = stringResource(if (active) R.string.control_center_on else R.string.control_center_off),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = subColor
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TabVisibilityChip(
    label: String,
    visible: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val palette = PixgramTheme.palette
    FilterChip(
        selected = visible,
        onClick = onClick,
        label = {
            Text(
                text = label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = palette.ink,
            selectedLabelColor = palette.canvas
        ),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
    )
}

@Composable
private fun ControlCenterActionRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DuotoneIconBox(
            icon = icon,
            contentDescription = title,
            accentColor = accentColor,
            classicTint = palette.ink,
            containerSize = 36.dp,
            iconSize = 19.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.mutedInk,
            modifier = Modifier.size(22.dp)
        )
    }
}
