package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.ErrorOutline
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.auth.LoginErrorReason
import com.example.ui.theme.PixgramTheme

@Composable
fun UnableToLoginDialog(
    reason: LoginErrorReason,
    detailMessage: String? = null,
    onDismiss: () -> Unit,
    onTryAgain: (() -> Unit)? = null
) {
    val palette = PixgramTheme.palette

    val defaultMessage = when (reason) {
        LoginErrorReason.UNEXPECTED -> stringResource(R.string.unable_to_login_unexpected_message)
        LoginErrorReason.TRY_AGAIN -> stringResource(R.string.unable_to_login_try_again_message)
        LoginErrorReason.NO_INTERNET -> stringResource(R.string.unable_to_login_no_internet_message)
        LoginErrorReason.SERVER_ERROR -> stringResource(R.string.unable_to_login_server_error_message)
    }

    val resolvedMessage = if (reason == LoginErrorReason.NO_INTERNET ||
        reason == LoginErrorReason.SERVER_ERROR
    ) {
        defaultMessage
    } else {
        detailMessage?.takeIf { it.isNotBlank() } ?: defaultMessage
    }

    val badgeLabel = when (reason) {
        LoginErrorReason.NO_INTERNET -> stringResource(R.string.unable_to_login_badge_no_internet)
        LoginErrorReason.SERVER_ERROR -> stringResource(R.string.unable_to_login_badge_server_error)
        LoginErrorReason.TRY_AGAIN -> stringResource(R.string.unable_to_login_badge_try_again)
        LoginErrorReason.UNEXPECTED -> null
    }

    val badgeIcon = when (reason) {
        LoginErrorReason.NO_INTERNET -> Icons.Outlined.WifiOff
        LoginErrorReason.SERVER_ERROR -> Icons.Outlined.CloudOff
        LoginErrorReason.TRY_AGAIN -> Icons.Outlined.Refresh
        LoginErrorReason.UNEXPECTED -> Icons.Outlined.ErrorOutline
    }

    val badgeTint = when (reason) {
        LoginErrorReason.NO_INTERNET -> palette.ink
        LoginErrorReason.SERVER_ERROR -> palette.badgeRed
        LoginErrorReason.TRY_AGAIN -> palette.actionBlue
        LoginErrorReason.UNEXPECTED -> palette.mutedInk
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = palette.canvas,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("unable_to_login_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 22.dp, end = 16.dp, bottom = 12.dp)
            ) {
                Text(
                    text = stringResource(R.string.unable_to_login_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Normal
                    ),
                    color = palette.ink,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .testTag("unable_to_login_title")
                )

                if (badgeLabel != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = badgeTint.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .testTag("unable_to_login_badge")
                    ) {
                        Icon(
                            imageVector = badgeIcon,
                            contentDescription = badgeLabel,
                            tint = badgeTint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = badgeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = badgeTint
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = resolvedMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = palette.ink.copy(alpha = 0.88f),
                    textAlign = if (reason == LoginErrorReason.UNEXPECTED) {
                        TextAlign.Center
                    } else {
                        TextAlign.Start
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 8.dp)
                        .testTag("unable_to_login_message")
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onTryAgain != null && reason != LoginErrorReason.UNEXPECTED) {
                        TextButton(
                            onClick = onTryAgain,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("unable_to_login_try_again_button")
                        ) {
                            Text(
                                text = stringResource(R.string.try_again_action),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = palette.actionBlue
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("unable_to_login_ok_button")
                    ) {
                        Text(
                            text = stringResource(R.string.ok_action),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = palette.actionBlue
                        )
                    }
                }
            }
        }
    }
}
