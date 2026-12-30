package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AccountStandingSummary
import com.example.ui.theme.PixgramTheme
import java.util.Locale

/**
 * Error / security-check variants surfaced inside [UnableToEditDialog].
 */
enum class EditErrorReason {
    SECURITY_CHECK,
    TRY_AGAIN,
    NO_INTERNET,
    SERVER_ERROR
}

/**
 * Formats the security-check prompt shown in [UnableToEditDialog].
 */
fun formatUnableToEditMessage(accountName: String? = null): String {
    val clean = accountName?.trim().orEmpty()
    return if (clean.isEmpty()) {
        "A security check for on Pixgram is required to proceed."
    } else {
        "A security check for $clean on Pixgram is required to proceed."
    }
}

/**
 * Returns true when an edit attempt should be gated by the Pixgram security check dialog.
 */
fun requiresSecurityCheckToEdit(
    accountStanding: AccountStandingSummary?,
    editBlockedBySecurity: Boolean = false
): Boolean = editBlockedBySecurity || accountStanding?.isSuspended == true

/**
 * Resolves connectivity, error text, and security state into the matching [EditErrorReason].
 */
fun resolveEditErrorReason(
    isOnline: Boolean,
    errorMessage: String? = null,
    requiresSecurityCheck: Boolean = false
): EditErrorReason {
    if (!isOnline) return EditErrorReason.NO_INTERNET
    val msg = errorMessage.orEmpty().lowercase(Locale.US)
    if (msg.contains("no internet") ||
        msg.contains("offline") ||
        msg.contains("network") ||
        msg.contains("unable to resolve host") ||
        msg.contains("failed to connect")
    ) {
        return EditErrorReason.NO_INTERNET
    }
    if (msg.contains("server error") ||
        msg.contains("sever error") ||
        msg.contains("500") ||
        msg.contains("502") ||
        msg.contains("503") ||
        msg.contains("504") ||
        msg.contains("unavailable") ||
        msg.contains("internal error")
    ) {
        return EditErrorReason.SERVER_ERROR
    }
    if (msg.contains("try again") ||
        msg.contains("retry") ||
        msg.contains("timeout") ||
        msg.contains("timed out")
    ) {
        return EditErrorReason.TRY_AGAIN
    }
    return if (requiresSecurityCheck) EditErrorReason.SECURITY_CHECK else EditErrorReason.TRY_AGAIN
}

/**
 * Classic Material alert dialog surfaced when editing requires a Pixgram security check
 * or fails with Try again, No internet connection, or Server error.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UnableToEditDialog(
    accountName: String? = null,
    reason: EditErrorReason = EditErrorReason.SECURITY_CHECK,
    onCancel: () -> Unit,
    onGoToPixgram: () -> Unit,
    onTryAgain: (() -> Unit)? = null
) {
    val palette = PixgramTheme.palette
    val cleanAccount = accountName?.trim().orEmpty()
    val bodyMessage = if (cleanAccount.isEmpty()) {
        stringResource(R.string.unable_to_edit_security_check_message)
    } else {
        stringResource(R.string.unable_to_edit_security_check_message_for_account, cleanAccount)
    }

    val statusLabel = when (reason) {
        EditErrorReason.SECURITY_CHECK -> null
        EditErrorReason.TRY_AGAIN -> stringResource(R.string.unable_to_login_badge_try_again)
        EditErrorReason.NO_INTERNET -> stringResource(R.string.unable_to_login_badge_no_internet)
        EditErrorReason.SERVER_ERROR -> stringResource(R.string.unable_to_login_badge_server_error)
    }
    val statusIcon = when (reason) {
        EditErrorReason.SECURITY_CHECK -> null
        EditErrorReason.TRY_AGAIN -> Icons.Outlined.Refresh
        EditErrorReason.NO_INTERNET -> Icons.Outlined.WifiOff
        EditErrorReason.SERVER_ERROR -> Icons.Outlined.CloudOff
    }
    val statusTint = when (reason) {
        EditErrorReason.SECURITY_CHECK -> palette.actionBlue
        EditErrorReason.TRY_AGAIN -> palette.actionBlue
        EditErrorReason.NO_INTERNET -> palette.ink
        EditErrorReason.SERVER_ERROR -> palette.badgeRed
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = palette.canvas,
            tonalElevation = 4.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp)
                .testTag("unable_to_edit_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 22.dp, end = 16.dp, bottom = 10.dp)
            ) {
                Text(
                    text = stringResource(R.string.unable_to_edit_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 20.sp
                    ),
                    color = palette.ink,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .testTag("unable_to_edit_title")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = bodyMessage,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 23.sp
                    ),
                    color = palette.mutedInk,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .testTag("unable_to_edit_message")
                )

                if (statusLabel != null && statusIcon != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = statusTint.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("unable_to_edit_status_badge")
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusLabel,
                            tint = statusTint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = statusTint
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("unable_to_edit_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.unable_to_edit_cancel_action),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            ),
                            color = palette.badgeRed
                        )
                    }
                    TextButton(
                        onClick = onGoToPixgram,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("unable_to_edit_go_to_pixgram_button")
                    ) {
                        Text(
                            text = stringResource(R.string.unable_to_edit_go_to_pixgram_action),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.6.sp
                            ),
                            color = palette.actionBlue
                        )
                    }
                    if (onTryAgain != null && reason != EditErrorReason.SECURITY_CHECK) {
                        TextButton(
                            onClick = onTryAgain,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("unable_to_edit_try_again_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = palette.actionBlue,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.try_again_action),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = palette.actionBlue
                            )
                        }
                    }
                }
            }
        }
    }
}
