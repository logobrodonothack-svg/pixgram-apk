package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.PixgramTheme
import com.example.ui.theme.StrikeAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

/**
 * Error variants surfaced on the Pixgram Library page.
 */
enum class LibraryErrorReason {
    GENERIC,
    TRY_AGAIN,
    NO_INTERNET,
    INACCURATE_CLOCK
}

// Sanity bounds (Jan 1, 2025 UTC .. Jan 1, 2035 UTC) to flag grossly inaccurate system clocks.
const val MIN_VALID_DEVICE_EPOCH_MS: Long = 1735689600000L
const val MAX_VALID_DEVICE_EPOCH_MS: Long = 2051222400000L
const val MAX_ALLOWED_CLOCK_SKEW_MS: Long = 5L * 60L * 1000L

fun isDeviceClockLikelyInaccurate(
    epochMs: Long,
    serverEpochMs: Long? = null,
    minValidEpochMs: Long = MIN_VALID_DEVICE_EPOCH_MS,
    maxValidEpochMs: Long = MAX_VALID_DEVICE_EPOCH_MS
): Boolean {
    if (epochMs < minValidEpochMs || epochMs > maxValidEpochMs) return true
    if (serverEpochMs != null && abs(epochMs - serverEpochMs) > MAX_ALLOWED_CLOCK_SKEW_MS) return true
    return false
}

fun formatDeviceDateTime(
    epochMs: Long,
    timeZone: TimeZone = TimeZone.getDefault(),
    locale: Locale = Locale.getDefault()
): String {
    val formatter = SimpleDateFormat("EEE, MMM d, yyyy h:mm a z", locale)
    formatter.timeZone = timeZone
    return formatter.format(Date(epochMs))
}

fun resolveLibraryErrorReason(
    isOnline: Boolean,
    errorMessage: String? = null,
    deviceEpochMs: Long = System.currentTimeMillis(),
    serverEpochMs: Long? = null
): LibraryErrorReason {
    val msg = errorMessage.orEmpty().lowercase(Locale.US)
    if (isDeviceClockLikelyInaccurate(deviceEpochMs, serverEpochMs) ||
        msg.contains("device date") ||
        msg.contains("clock") ||
        msg.contains("date is inaccurate") ||
        msg.contains("ssl") ||
        msg.contains("certificate")
    ) {
        return LibraryErrorReason.INACCURATE_CLOCK
    }
    if (!isOnline ||
        msg.contains("no internet") ||
        msg.contains("offline") ||
        msg.contains("wi-fi") ||
        msg.contains("network") ||
        msg.contains("unable to resolve host")
    ) {
        return LibraryErrorReason.NO_INTERNET
    }
    if (msg.contains("try again") ||
        msg.contains("retry") ||
        msg.contains("timed out") ||
        msg.contains("timeout")
    ) {
        return LibraryErrorReason.TRY_AGAIN
    }
    return LibraryErrorReason.GENERIC
}

fun openDeviceDateSettings(context: Context): Boolean = runCatching {
    val intent = Intent(Settings.ACTION_DATE_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
    true
}.getOrDefault(false)

@Composable
fun LibraryErrorBannerCard(
    reason: LibraryErrorReason,
    deviceDateTimeText: String,
    isRetrying: Boolean,
    onRetry: () -> Unit,
    onDismiss: (() -> Unit)? = null,
    customDetailMessage: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = PixgramTheme.palette

    val icon = when (reason) {
        LibraryErrorReason.GENERIC -> Icons.Outlined.ErrorOutline
        LibraryErrorReason.TRY_AGAIN -> Icons.Filled.Refresh
        LibraryErrorReason.NO_INTERNET -> Icons.Outlined.WifiOff
        LibraryErrorReason.INACCURATE_CLOCK -> Icons.Outlined.Schedule
    }
    val accentColor = when (reason) {
        LibraryErrorReason.INACCURATE_CLOCK -> StrikeAmber
        else -> palette.badgeRed
    }
    val titleText = stringResource(R.string.library_error_title)
    val detailText = when (reason) {
        LibraryErrorReason.GENERIC -> customDetailMessage?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.library_error_generic_sub)
        LibraryErrorReason.TRY_AGAIN -> stringResource(R.string.library_error_try_again_sub)
        LibraryErrorReason.NO_INTERNET -> stringResource(R.string.library_error_no_internet_sub)
        LibraryErrorReason.INACCURATE_CLOCK -> stringResource(R.string.library_error_clock_sub, deviceDateTimeText)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.28f)),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("library_error_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isRetrying) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = palette.actionBlue,
                    trackColor = palette.hairline
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                DuotoneIconBox(
                    icon = icon,
                    contentDescription = titleText,
                    accentColor = accentColor,
                    classicTint = accentColor,
                    containerSize = 42.dp,
                    iconSize = 22.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink,
                        modifier = Modifier.testTag("library_error_title_text")
                    )
                    Text(
                        text = if (isRetrying) stringResource(R.string.library_refreshing_label) else detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .testTag("library_error_detail_text")
                    )
                }
                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("library_error_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = palette.mutedInk
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (reason == LibraryErrorReason.INACCURATE_CLOCK) {
                    OutlinedButton(
                        onClick = { openDeviceDateSettings(context) },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("library_error_clock_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = null,
                            tint = palette.actionBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.library_error_clock_settings_action),
                            color = palette.actionBlue
                        )
                    }
                }

                Button(
                    onClick = onRetry,
                    enabled = !isRetrying,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.ink,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("library_error_retry_button")
                ) {
                    if (isRetrying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = palette.canvas
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.library_error_retry_button),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
