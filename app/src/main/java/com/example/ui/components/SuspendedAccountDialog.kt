package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.ui.screens.GOOGLE_ACCOUNT_YOUTUBE_HELP_URL
import com.example.ui.screens.normalizeProfileHandle
import com.example.ui.theme.PixgramTheme

const val PIXGRAM_SUSPENDED_HELP_URL = GOOGLE_ACCOUNT_YOUTUBE_HELP_URL

/**
 * Formats the exact body message displayed in [SuspendedAccountDialog].
 */
fun formatSuspendedAccountDialogMessage(handle: String): String {
    val cleanHandle = normalizeProfileHandle(handle).ifBlank { "username" }
    return "Your account (@$cleanHandle) is currently suspended. For more information, please log into pixgram.com."
}

/**
 * Rounded alert dialog matching the Suspended notice layout with Dismiss and Go to pixgram.com actions.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuspendedAccountDialog(
    username: String,
    helpUrl: String = PIXGRAM_SUSPENDED_HELP_URL,
    onDismiss: () -> Unit,
    onGoToPixgram: (String) -> Unit
) {
    val palette = PixgramTheme.palette
    val isDark = palette.canvas.luminance() < 0.5f
    val containerColor = if (isDark) palette.surfaceElevated else Color(0xFFF2F3F5)
    val bodyColor = if (isDark) palette.mutedInk else Color(0xFF536471)
    val cleanHandle = normalizeProfileHandle(username).ifBlank { "username" }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = containerColor,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .testTag("suspended_account_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 24.dp, end = 20.dp, bottom = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.suspended_dialog_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    ),
                    color = palette.ink,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("suspended_dialog_title")
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = stringResource(R.string.suspended_dialog_body, cleanHandle),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 24.sp,
                        fontSize = 16.sp
                    ),
                    color = bodyColor,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 4.dp)
                        .testTag("suspended_dialog_body")
                )

                Spacer(modifier = Modifier.height(22.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("suspended_dialog_dismiss_button")
                    ) {
                        Text(
                            text = stringResource(R.string.suspended_dialog_dismiss),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = palette.ink
                        )
                    }
                    TextButton(
                        onClick = { onGoToPixgram(helpUrl) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("suspended_dialog_go_to_pixgram_button")
                    ) {
                        Text(
                            text = stringResource(R.string.suspended_dialog_go_to_pixgram),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = palette.ink
                        )
                    }
                }
            }
        }
    }
}
