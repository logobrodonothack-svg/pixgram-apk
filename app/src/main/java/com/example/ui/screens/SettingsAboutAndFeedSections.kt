package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.PixgramTab
import com.example.ui.components.DuotoneIconBox
import com.example.ui.theme.PixgramTheme

@Composable
fun FeedAndContentSettingsSection(
    hiddenTabs: Set<PixgramTab>,
    onToggleHiddenTab: (PixgramTab, Boolean) -> Unit,
    onShowAllTabs: () -> Unit = { PixgramTab.entries.forEach { onToggleHiddenTab(it, false) } },
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    val allHidden = hiddenTabs.size >= PixgramTab.entries.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_feed_content_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.settings_feed_content_title),
                style = MaterialTheme.typography.labelMedium,
                color = palette.mutedInk,
                modifier = Modifier.weight(1f)
            )
            if (hiddenTabs.isNotEmpty()) {
                TextButton(
                    onClick = onShowAllTabs,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_show_all_tabs_button")
                ) {
                    Text(
                        text = stringResource(R.string.settings_show_all_tabs),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.actionBlue
                    )
                }
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = palette.surfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.75.dp, palette.hairline, RoundedCornerShape(14.dp))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        if (allHidden) R.string.settings_all_tabs_hidden_notice
                        else R.string.settings_feed_content_desc
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (allHidden) palette.actionBlue else palette.mutedInk,
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp)
                )

                FeedTabToggleRow(
                    icon = Icons.Outlined.SmartDisplay,
                    accentColor = palette.badgeRed,
                    title = stringResource(R.string.settings_hide_shorts),
                    subtitle = stringResource(R.string.settings_hide_shorts_sub),
                    checked = PixgramTab.SHORTS in hiddenTabs,
                    rowTag = "settings_hide_shorts_row",
                    switchTag = "settings_hide_shorts_switch",
                    onCheckedChange = { onToggleHiddenTab(PixgramTab.SHORTS, it) }
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.hairline,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                FeedTabToggleRow(
                    icon = Icons.Outlined.Home,
                    accentColor = palette.actionBlue,
                    title = stringResource(R.string.settings_hide_home),
                    subtitle = stringResource(R.string.settings_hide_home_sub),
                    checked = PixgramTab.HOME in hiddenTabs,
                    rowTag = "settings_hide_home_row",
                    switchTag = "settings_hide_home_switch",
                    onCheckedChange = { onToggleHiddenTab(PixgramTab.HOME, it) }
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.hairline,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                FeedTabToggleRow(
                    icon = Icons.Outlined.Subscriptions,
                    accentColor = palette.actionBlue,
                    title = stringResource(R.string.settings_hide_subscriptions),
                    subtitle = stringResource(R.string.settings_hide_subscriptions_sub),
                    checked = PixgramTab.SUBSCRIPTIONS in hiddenTabs,
                    rowTag = "settings_hide_subscriptions_row",
                    switchTag = "settings_hide_subscriptions_switch",
                    onCheckedChange = { onToggleHiddenTab(PixgramTab.SUBSCRIPTIONS, it) }
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.hairline,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                FeedTabToggleRow(
                    icon = Icons.Outlined.Notifications,
                    accentColor = palette.actionBlue,
                    title = stringResource(R.string.settings_hide_notifications),
                    subtitle = stringResource(R.string.settings_hide_notifications_sub),
                    checked = PixgramTab.NOTIFICATIONS in hiddenTabs,
                    rowTag = "settings_hide_notifications_row",
                    switchTag = "settings_hide_notifications_switch",
                    onCheckedChange = { onToggleHiddenTab(PixgramTab.NOTIFICATIONS, it) }
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.hairline,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                FeedTabToggleRow(
                    icon = Icons.Outlined.VideoLibrary,
                    accentColor = palette.actionBlue,
                    title = stringResource(R.string.settings_hide_library),
                    subtitle = stringResource(R.string.settings_hide_library_sub),
                    checked = PixgramTab.LIBRARY in hiddenTabs,
                    rowTag = "settings_hide_library_row",
                    switchTag = "settings_hide_library_switch",
                    onCheckedChange = { onToggleHiddenTab(PixgramTab.LIBRARY, it) }
                )
            }
        }
    }
}

@Composable
fun AllTabsHiddenPlaceholder(
    onShowAllTabs: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 24.dp)
            .testTag("all_tabs_hidden_screen"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.surfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.75.dp, palette.hairline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DuotoneIconBox(
                    icon = Icons.Outlined.VisibilityOff,
                    contentDescription = stringResource(R.string.all_tabs_hidden_title),
                    accentColor = palette.actionBlue,
                    classicTint = palette.ink,
                    containerSize = 52.dp,
                    iconSize = 26.dp
                )
                Text(
                    text = stringResource(R.string.all_tabs_hidden_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.all_tabs_hidden_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onShowAllTabs,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("all_tabs_hidden_restore_button")
                ) {
                    Text(
                        text = stringResource(R.string.settings_show_all_tabs),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("all_tabs_hidden_settings_button")
                ) {
                    Text(
                        text = stringResource(R.string.all_tabs_hidden_open_settings),
                        color = palette.ink,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedTabToggleRow(
    icon: ImageVector,
    accentColor: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    rowTag: String,
    switchTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(rowTag),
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
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(switchTag)
        )
    }
}

@Composable
fun AppUpdatesSettingsSection(
    availableUpdateVersion: String,
    onCheckAppUpdates: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_app_updates_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_app_updates_section),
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DuotoneIconBox(
                        icon = Icons.Outlined.SystemUpdate,
                        contentDescription = stringResource(R.string.settings_app_updates_section),
                        accentColor = palette.actionBlue,
                        classicTint = palette.ink,
                        containerSize = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                R.string.settings_app_updates_current_format,
                                BuildConfig.VERSION_NAME,
                                BuildConfig.VERSION_CODE
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                        Text(
                            text = stringResource(
                                R.string.settings_app_updates_latest_format,
                                availableUpdateVersion
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.actionBlue
                        )
                    }
                }

                if (onCheckAppUpdates != null) {
                    Button(
                        onClick = onCheckAppUpdates,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.actionBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("settings_app_update_button")
                    ) {
                        Text(
                            text = stringResource(R.string.settings_app_updates_check_action),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AboutPixgramSettingsSection(
    modifier: Modifier = Modifier
) {
    val palette = PixgramTheme.palette
    var showAboutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_about_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_about_section),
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { showAboutDialog = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("settings_about_row"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DuotoneIconBox(
                    icon = Icons.Outlined.Info,
                    contentDescription = stringResource(R.string.settings_about_pixgram_title),
                    accentColor = palette.actionBlue,
                    classicTint = palette.ink,
                    containerSize = 38.dp,
                    iconSize = 20.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_about_pixgram_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink
                    )
                    Text(
                        text = stringResource(R.string.settings_about_view_details),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                    Text(
                        text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${BuildConfig.APPLICATION_ID}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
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
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = palette.surfaceElevated,
            title = {
                Text(
                    text = stringResource(R.string.settings_about_pixgram_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.testTag("settings_about_dialog")
                ) {
                    Text(
                        text = stringResource(R.string.settings_about_summary),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.ink
                    )
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                    AboutDetailRow(
                        label = stringResource(R.string.settings_about_version_label),
                        value = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                    )
                    AboutDetailRow(
                        label = stringResource(R.string.settings_about_package_label),
                        value = BuildConfig.APPLICATION_ID
                    )
                    AboutDetailRow(
                        label = stringResource(R.string.settings_about_platform_label),
                        value = stringResource(R.string.settings_about_platform_value)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutDialog = false },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("settings_about_dialog_close")
                ) {
                    Text(
                        text = stringResource(android.R.string.ok),
                        color = palette.actionBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }
}

@Composable
private fun AboutDetailRow(
    label: String,
    value: String
) {
    val palette = PixgramTheme.palette
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.mutedInk
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = palette.ink
        )
    }
}
