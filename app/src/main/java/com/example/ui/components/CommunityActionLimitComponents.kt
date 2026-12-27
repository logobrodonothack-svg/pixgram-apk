package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CommunityActionKind
import com.example.data.model.buildTryAgainLaterMessage
import com.example.ui.CommunityActionRateLimitPrompt
import com.example.ui.theme.PixgramTheme

@Composable
fun TryAgainLaterActionLimitDialog(
    prompt: CommunityActionRateLimitPrompt,
    onVerifyNow: () -> Unit,
    onDismissOk: () -> Unit
) {
    val palette = PixgramTheme.palette
    val message = buildTryAgainLaterMessage(
        kind = prompt.kind,
        requiresVerification = prompt.status.requiresVerification
    )
    val actionLabel = when (prompt.kind) {
        CommunityActionKind.FOLLOW -> stringResource(R.string.community_limit_action_follow)
        CommunityActionKind.UNFOLLOW -> stringResource(R.string.community_limit_action_unfollow)
        CommunityActionKind.LIKE -> stringResource(R.string.community_limit_action_like)
    }
    val waitMinutes = ((prompt.status.retryAfterSeconds + 59L) / 60L).coerceAtLeast(1L)

    AlertDialog(
        onDismissRequest = onDismissOk,
        containerColor = palette.canvas,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(palette.badgeRed.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Shield,
                    contentDescription = stringResource(R.string.try_again_later_title),
                    tint = palette.badgeRed,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = stringResource(R.string.try_again_later_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.ink,
                modifier = Modifier.testTag("try_again_later_title")
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("try_again_later_dialog_body")
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink,
                    modifier = Modifier.testTag("try_again_later_message")
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.surfaceElevated,
                    border = BorderStroke(0.75.dp, palette.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = if (prompt.status.requiresVerification) palette.actionBlue else palette.mutedInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.community_limit_counter_label,
                                    actionLabel,
                                    prompt.status.recentCount,
                                    prompt.status.limit
                                ),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = palette.ink
                            )
                            Text(
                                text = if (prompt.status.requiresVerification) {
                                    stringResource(R.string.community_limit_verify_hint)
                                } else {
                                    stringResource(R.string.community_limit_cooldown_hint, waitMinutes)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (prompt.status.requiresVerification) {
                Button(
                    onClick = onVerifyNow,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = palette.canvas
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("try_again_later_verify_button")
                ) {
                    Text(
                        text = stringResource(R.string.story_verify_account_action),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                Button(
                    onClick = onDismissOk,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("try_again_later_ok_button")
                ) {
                    Text(text = stringResource(R.string.ok_action))
                }
            }
        },
        dismissButton = {
            if (prompt.status.requiresVerification) {
                TextButton(
                    onClick = onDismissOk,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("try_again_later_ok_button")
                ) {
                    Text(
                        text = stringResource(R.string.ok_action),
                        color = palette.mutedInk,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    )
}
