package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import com.example.R
import com.example.ui.theme.PixgramTheme

const val CHROME_PACKAGE_NAME = "com.android.chrome"
const val RECOMMENDED_CHROME_MAJOR = 128

enum class ChromeUpdateStatus {
    UP_TO_DATE,
    UPDATE_RECOMMENDED,
    DISABLED,
    NOT_INSTALLED
}

data class ChromeInstallInfo(
    val installed: Boolean,
    val enabled: Boolean,
    val versionName: String?,
    val versionCode: Long,
    val status: ChromeUpdateStatus
)

fun parseChromeMajorVersion(versionName: String?): Int? {
    val firstSegment = versionName?.trim()?.substringBefore('.')?.takeWhile { it.isDigit() }
    return firstSegment?.takeIf { it.isNotEmpty() }?.toIntOrNull()
}

fun classifyChromeVersion(
    installed: Boolean,
    enabled: Boolean,
    versionName: String?,
    recommendedMajor: Int = RECOMMENDED_CHROME_MAJOR
): ChromeUpdateStatus {
    if (!installed) return ChromeUpdateStatus.NOT_INSTALLED
    if (!enabled) return ChromeUpdateStatus.DISABLED
    val major = parseChromeMajorVersion(versionName)
    return if (major != null && major >= recommendedMajor) {
        ChromeUpdateStatus.UP_TO_DATE
    } else {
        ChromeUpdateStatus.UPDATE_RECOMMENDED
    }
}

fun inspectInstalledChrome(context: Context): ChromeInstallInfo {
    val pm = context.packageManager
    return try {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(CHROME_PACKAGE_NAME, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(CHROME_PACKAGE_NAME, 0)
        }
        val enabled = packageInfo.applicationInfo?.enabled ?: true
        val versionName = packageInfo.versionName
        val versionCode = PackageInfoCompat.getLongVersionCode(packageInfo)
        ChromeInstallInfo(
            installed = true,
            enabled = enabled,
            versionName = versionName,
            versionCode = versionCode,
            status = classifyChromeVersion(
                installed = true,
                enabled = enabled,
                versionName = versionName
            )
        )
    } catch (_: PackageManager.NameNotFoundException) {
        ChromeInstallInfo(
            installed = false,
            enabled = false,
            versionName = null,
            versionCode = 0L,
            status = ChromeUpdateStatus.NOT_INSTALLED
        )
    } catch (_: Throwable) {
        ChromeInstallInfo(
            installed = false,
            enabled = false,
            versionName = null,
            versionCode = 0L,
            status = ChromeUpdateStatus.NOT_INSTALLED
        )
    }
}

fun openChromeInPlayStore(context: Context): Boolean {
    val marketIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("market://details?id=$CHROME_PACKAGE_NAME")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(marketIntent) }.isSuccess) {
        return true
    }
    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$CHROME_PACKAGE_NAME")
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching { context.startActivity(webIntent) }.isSuccess
}

fun openChromeBrowser(context: Context): Boolean {
    val launchIntent = context.packageManager.getLaunchIntentForPackage(CHROME_PACKAGE_NAME)
        ?.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        ?: return false
    return runCatching { context.startActivity(launchIntent) }.isSuccess
}

fun openChromeAppInfo(context: Context): Boolean {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", CHROME_PACKAGE_NAME, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching { context.startActivity(intent) }.isSuccess
}

@Composable
fun chromeStatusLabel(status: ChromeUpdateStatus): String = when (status) {
    ChromeUpdateStatus.UP_TO_DATE -> stringResource(R.string.update_chrome_status_up_to_date)
    ChromeUpdateStatus.UPDATE_RECOMMENDED -> stringResource(R.string.update_chrome_status_recommended)
    ChromeUpdateStatus.DISABLED -> stringResource(R.string.update_chrome_status_disabled)
    ChromeUpdateStatus.NOT_INSTALLED -> stringResource(R.string.update_chrome_status_not_installed)
}

@Composable
fun UpdateChromeDialog(
    onDismiss: () -> Unit,
    onChromeInfoChanged: ((ChromeInstallInfo) -> Unit)? = null
) {
    val context = LocalContext.current
    val palette = PixgramTheme.palette
    var chromeInfo by remember(context) { mutableStateOf(inspectInstalledChrome(context)) }
    var isOnline by remember(context) { mutableStateOf(isNetworkAvailable(context)) }
    var noticeText by remember { mutableStateOf<String?>(null) }

    val statusColor = when (chromeInfo.status) {
        ChromeUpdateStatus.UP_TO_DATE -> Color(0xFF1F9D55)
        ChromeUpdateStatus.UPDATE_RECOMMENDED,
        ChromeUpdateStatus.DISABLED -> Color(0xFFD97706)
        ChromeUpdateStatus.NOT_INSTALLED -> palette.badgeRed
    }
    val statusIcon = when (chromeInfo.status) {
        ChromeUpdateStatus.UP_TO_DATE -> Icons.Outlined.CheckCircle
        ChromeUpdateStatus.UPDATE_RECOMMENDED -> Icons.Outlined.WarningAmber
        ChromeUpdateStatus.DISABLED,
        ChromeUpdateStatus.NOT_INSTALLED -> Icons.Outlined.ErrorOutline
    }

    val primaryButtonLabel = when (chromeInfo.status) {
        ChromeUpdateStatus.UP_TO_DATE -> stringResource(R.string.update_chrome_action_open_play)
        ChromeUpdateStatus.UPDATE_RECOMMENDED -> stringResource(R.string.update_chrome_action_update)
        ChromeUpdateStatus.DISABLED -> stringResource(R.string.update_chrome_action_enable)
        ChromeUpdateStatus.NOT_INSTALLED -> stringResource(R.string.update_chrome_action_install)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surfaceElevated,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DuotoneIconBox(
                    icon = Icons.Outlined.Language,
                    contentDescription = stringResource(R.string.update_chrome_title),
                    accentColor = palette.actionBlue,
                    classicTint = palette.ink,
                    containerSize = 40.dp,
                    iconSize = 22.dp
                )
                Text(
                    text = stringResource(R.string.update_chrome_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("update_chrome_dialog"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = statusColor.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.75.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = chromeStatusLabel(chromeInfo.status),
                            tint = statusColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chromeStatusLabel(chromeInfo.status),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = statusColor
                            )
                            if (chromeInfo.installed && !chromeInfo.versionName.isNullOrBlank()) {
                                Text(
                                    text = stringResource(
                                        R.string.update_chrome_version_detail_format,
                                        chromeInfo.versionName!!,
                                        chromeInfo.versionCode
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.ink
                                )
                            } else {
                                Text(
                                    text = stringResource(
                                        R.string.update_chrome_recommended_format,
                                        RECOMMENDED_CHROME_MAJOR
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }

                if (chromeInfo.installed) {
                    Text(
                        text = stringResource(
                            R.string.update_chrome_recommended_format,
                            RECOMMENDED_CHROME_MAJOR
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }

                Text(
                    text = stringResource(R.string.update_chrome_reason),
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.ink
                )

                if (!isOnline) {
                    Text(
                        text = stringResource(R.string.update_chrome_offline_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.badgeRed,
                        modifier = Modifier.testTag("update_chrome_offline_notice")
                    )
                }

                if (noticeText != null) {
                    Text(
                        text = noticeText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.actionBlue,
                        modifier = Modifier.testTag("update_chrome_notice")
                    )
                }

                HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val opened = if (chromeInfo.status == ChromeUpdateStatus.DISABLED) {
                                openChromeAppInfo(context)
                            } else {
                                openChromeInPlayStore(context)
                            }
                            if (!opened) {
                                noticeText = context.getString(R.string.update_chrome_no_store_notice)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.actionBlue,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("update_chrome_primary_button")
                    ) {
                        Text(
                            text = primaryButtonLabel,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val updated = inspectInstalledChrome(context)
                                chromeInfo = updated
                                isOnline = isNetworkAvailable(context)
                                noticeText = context.getString(R.string.update_chrome_checked_just_now)
                                onChromeInfoChanged?.invoke(updated)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("update_chrome_recheck_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                tint = palette.ink,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.update_chrome_action_recheck),
                                color = palette.ink
                            )
                        }

                        if (chromeInfo.installed && chromeInfo.enabled) {
                            OutlinedButton(
                                onClick = {
                                    if (!openChromeBrowser(context)) {
                                        noticeText = context.getString(R.string.update_chrome_no_store_notice)
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("update_chrome_open_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.update_chrome_action_open_browser),
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("update_chrome_close_button")
            ) {
                Text(
                    text = stringResource(android.R.string.cancel),
                    color = palette.mutedInk,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}
