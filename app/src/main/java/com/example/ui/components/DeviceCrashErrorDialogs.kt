package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.crash.DeviceErrorBrand
import com.example.crash.DeviceErrorReason
import com.example.crash.PendingCrashReport
import com.example.crash.detectDeviceErrorBrand
import com.example.ui.theme.PixgramTheme
import com.example.ui.theme.StrikeAmber

@Composable
fun deviceErrorStatusLabel(reason: DeviceErrorReason): String? = when (reason) {
    DeviceErrorReason.BUG_CLOSED -> null
    DeviceErrorReason.TRY_AGAIN -> stringResource(R.string.device_error_try_again)
    DeviceErrorReason.NO_INTERNET -> stringResource(R.string.device_error_no_internet)
    DeviceErrorReason.SERVER_ERROR -> stringResource(R.string.device_error_server_error)
}

fun deviceErrorStatusIcon(reason: DeviceErrorReason): ImageVector = when (reason) {
    DeviceErrorReason.BUG_CLOSED -> Icons.Outlined.BugReport
    DeviceErrorReason.TRY_AGAIN -> Icons.Outlined.Refresh
    DeviceErrorReason.NO_INTERNET -> Icons.Outlined.WifiOff
    DeviceErrorReason.SERVER_ERROR -> Icons.Outlined.CloudOff
}

@Composable
fun DeviceErrorRecoveryDialogHost(
    report: PendingCrashReport?,
    onDismiss: () -> Unit,
    onTryAgain: (PendingCrashReport) -> Unit,
    onCloseApp: () -> Unit
) {
    if (report == null) return
    when (report.brand) {
        DeviceErrorBrand.SAMSUNG -> SamsungErrorRecoveryDialog(
            report = report,
            onGotIt = onDismiss,
            onTryAgain = { onTryAgain(report) }
        )

        DeviceErrorBrand.XIAOMI -> XiaomiErrorRecoveryDialog(
            report = report,
            onCancel = onDismiss,
            onConfirmClose = onCloseApp,
            onTryAgain = { onTryAgain(report) }
        )
    }
}

@Composable
fun SamsungErrorRecoveryDialog(
    report: PendingCrashReport,
    onGotIt: () -> Unit,
    onTryAgain: () -> Unit
) {
    val palette = PixgramTheme.palette
    val statusLabel = deviceErrorStatusLabel(report.reason)
    val accentColor = when (report.reason) {
        DeviceErrorReason.NO_INTERNET -> StrikeAmber
        DeviceErrorReason.SERVER_ERROR -> palette.badgeRed
        DeviceErrorReason.TRY_AGAIN -> palette.actionBlue
        DeviceErrorReason.BUG_CLOSED -> palette.badgeRed
    }

    Dialog(
        onDismissRequest = onGotIt,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.surfaceElevated,
            border = BorderStroke(0.75.dp, palette.hairline),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("samsung_error_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DuotoneIconBox(
                        icon = deviceErrorStatusIcon(report.reason),
                        contentDescription = stringResource(R.string.device_error_samsung_title),
                        accentColor = accentColor,
                        classicTint = accentColor,
                        containerSize = 44.dp,
                        iconSize = 22.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.device_error_samsung_brand),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.mutedInk
                        )
                        Text(
                            text = stringResource(R.string.device_error_samsung_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink,
                            modifier = Modifier.testTag("samsung_error_title")
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.device_error_samsung_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                    modifier = Modifier.testTag("samsung_error_body")
                )

                if (statusLabel != null) {
                    ErrorStatusBannerPill(
                        label = statusLabel,
                        icon = deviceErrorStatusIcon(report.reason),
                        accentColor = accentColor,
                        testTag = "samsung_error_status_badge"
                    )
                }

                if (report.summary.isNotBlank()) {
                    Text(
                        text = report.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("samsung_error_summary")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (report.reason != DeviceErrorReason.BUG_CLOSED) {
                        OutlinedButton(
                            onClick = onGotIt,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, palette.hairline),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("samsung_error_got_it_button")
                        ) {
                            Text(
                                text = stringResource(R.string.device_error_got_it),
                                color = palette.ink,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = onTryAgain,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.ink,
                                contentColor = palette.canvas
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("samsung_error_try_again_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.device_error_try_again),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    } else {
                        Button(
                            onClick = onGotIt,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.ink,
                                contentColor = palette.canvas
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("samsung_error_got_it_button")
                        ) {
                            Text(
                                text = stringResource(R.string.device_error_got_it),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun XiaomiErrorRecoveryDialog(
    report: PendingCrashReport,
    onCancel: () -> Unit,
    onConfirmClose: () -> Unit,
    onTryAgain: () -> Unit
) {
    val palette = PixgramTheme.palette
    val statusLabel = deviceErrorStatusLabel(report.reason)
    val accentColor = when (report.reason) {
        DeviceErrorReason.NO_INTERNET -> StrikeAmber
        DeviceErrorReason.SERVER_ERROR -> palette.badgeRed
        DeviceErrorReason.TRY_AGAIN -> palette.actionBlue
        DeviceErrorReason.BUG_CLOSED -> palette.badgeRed
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surfaceElevated,
            border = BorderStroke(0.75.dp, palette.hairline),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .testTag("xiaomi_error_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DuotoneIconBox(
                    icon = deviceErrorStatusIcon(report.reason),
                    contentDescription = stringResource(R.string.device_error_xiaomi_title),
                    accentColor = accentColor,
                    classicTint = accentColor,
                    containerSize = 48.dp,
                    iconSize = 24.dp
                )

                Text(
                    text = stringResource(R.string.device_error_xiaomi_brand),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.mutedInk
                )

                Text(
                    text = stringResource(R.string.device_error_xiaomi_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("xiaomi_error_title")
                )

                Text(
                    text = stringResource(R.string.device_error_xiaomi_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.mutedInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("xiaomi_error_body")
                )

                if (statusLabel != null) {
                    ErrorStatusBannerPill(
                        label = statusLabel,
                        icon = deviceErrorStatusIcon(report.reason),
                        accentColor = accentColor,
                        testTag = "xiaomi_error_status_badge"
                    )
                }

                if (report.summary.isNotBlank()) {
                    Text(
                        text = report.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("xiaomi_error_summary")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.hairline),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("xiaomi_error_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.device_error_cancel),
                            color = palette.ink,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Button(
                        onClick = onConfirmClose,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.actionBlue,
                            contentColor = palette.canvas
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("xiaomi_error_ok_button")
                    ) {
                        Text(
                            text = stringResource(R.string.device_error_ok),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                if (report.reason != DeviceErrorReason.BUG_CLOSED) {
                    TextButton(
                        onClick = onTryAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("xiaomi_error_try_again_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            tint = palette.actionBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.device_error_try_again),
                            color = palette.actionBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorStatusBannerPill(
    label: String,
    icon: ImageVector,
    accentColor: androidx.compose.ui.graphics.Color,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = accentColor.copy(alpha = 0.12f),
        border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = accentColor
            )
        }
    }
}

@Composable
fun DeviceErrorRecoverySettingsSection(
    onPreviewDialog: (DeviceErrorBrand, DeviceErrorReason) -> Unit
) {
    val palette = PixgramTheme.palette
    val detectedBrand = remember { detectDeviceErrorBrand() }
    var selectedBrand by remember { mutableStateOf(detectedBrand) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("settings_error_recovery_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.device_error_diagnostics_title),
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
                        icon = Icons.Outlined.PhoneAndroid,
                        contentDescription = stringResource(R.string.device_error_diagnostics_title),
                        accentColor = palette.badgeRed,
                        classicTint = palette.ink,
                        containerSize = 38.dp,
                        iconSize = 20.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.device_error_diagnostics_title),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.ink
                        )
                        Text(
                            text = stringResource(R.string.device_error_diagnostics_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk
                        )
                        Text(
                            text = stringResource(R.string.device_error_detected_format, detectedBrand.displayLabel),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.actionBlue,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedBrand == DeviceErrorBrand.SAMSUNG,
                        onClick = { selectedBrand = DeviceErrorBrand.SAMSUNG },
                        label = {
                            Text(
                                text = "Samsung",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.ink,
                            selectedLabelColor = palette.canvas
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_error_brand_samsung_chip")
                    )
                    FilterChip(
                        selected = selectedBrand == DeviceErrorBrand.XIAOMI,
                        onClick = { selectedBrand = DeviceErrorBrand.XIAOMI },
                        label = {
                            Text(
                                text = "Xiaomi / Redmi / Poco",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.ink,
                            selectedLabelColor = palette.canvas
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_error_brand_xiaomi_chip")
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

                val actionSuffix = if (selectedBrand == DeviceErrorBrand.SAMSUNG) {
                    stringResource(R.string.device_error_got_it)
                } else {
                    "${stringResource(R.string.device_error_cancel)} • ${stringResource(R.string.device_error_ok)}"
                }

                ErrorRecoveryPreviewRow(
                    icon = Icons.Outlined.ErrorOutline,
                    title = stringResource(R.string.device_error_preview_row_standard),
                    subtitle = actionSuffix,
                    accentColor = palette.badgeRed,
                    testTag = "settings_error_preview_standard",
                    onClick = { onPreviewDialog(selectedBrand, DeviceErrorReason.BUG_CLOSED) }
                )
                ErrorRecoveryPreviewRow(
                    icon = Icons.Outlined.Refresh,
                    title = stringResource(R.string.device_error_preview_row_try_again),
                    subtitle = "$actionSuffix • ${stringResource(R.string.device_error_try_again)}",
                    accentColor = palette.actionBlue,
                    testTag = "settings_error_preview_try_again",
                    onClick = { onPreviewDialog(selectedBrand, DeviceErrorReason.TRY_AGAIN) }
                )
                ErrorRecoveryPreviewRow(
                    icon = Icons.Outlined.WifiOff,
                    title = stringResource(R.string.device_error_preview_row_no_internet),
                    subtitle = "$actionSuffix • ${stringResource(R.string.device_error_no_internet)}",
                    accentColor = StrikeAmber,
                    testTag = "settings_error_preview_no_internet",
                    onClick = { onPreviewDialog(selectedBrand, DeviceErrorReason.NO_INTERNET) }
                )
                ErrorRecoveryPreviewRow(
                    icon = Icons.Outlined.CloudOff,
                    title = stringResource(R.string.device_error_preview_row_server),
                    subtitle = "$actionSuffix • ${stringResource(R.string.device_error_server_error)}",
                    accentColor = palette.badgeRed,
                    testTag = "settings_error_preview_server",
                    onClick = { onPreviewDialog(selectedBrand, DeviceErrorReason.SERVER_ERROR) }
                )
            }
        }
    }
}

@Composable
private fun ErrorRecoveryPreviewRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    testTag: String,
    onClick: () -> Unit
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = palette.ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )
        }
    }
}
