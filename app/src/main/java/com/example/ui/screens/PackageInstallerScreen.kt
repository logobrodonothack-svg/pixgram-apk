package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AccountPreferencesStore
import com.example.data.local.ApkArchiveInspectionResult
import com.example.data.local.InstalledPackageDetails
import com.example.data.local.PackageInstallerHelper
import com.example.ui.theme.PixgramTheme
import com.example.ui.theme.StandingGreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PackageInstallerScreen(
    availableVersionName: String = AccountPreferencesStore.CURRENT_APP_UPDATE_VERSION,
    onUpdateRequested: () -> Unit = {},
    onShareText: (text: String, title: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val palette = PixgramTheme.palette
    val scope = rememberCoroutineScope()

    val details = remember(context, availableVersionName) {
        PackageInstallerHelper.inspectInstalledPackage(context, availableVersionName)
    }

    var isVerifyingApk by remember { mutableStateOf(false) }
    var inspectionResult by remember { mutableStateOf<ApkArchiveInspectionResult?>(null) }

    val apkPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isVerifyingApk = true
            inspectionResult = null
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    PackageInstallerHelper.inspectApkArchive(context, uri)
                }
                inspectionResult = result
                isVerifyingApk = false
            }
        }
    }

    Surface(
        color = palette.canvas,
        modifier = modifier.fillMaxSize()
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
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("package_installer_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.ink
                    )
                }
                Text(
                    text = stringResource(R.string.package_installer_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onShareText(
                            PackageInstallerHelper.buildShareableSummary(details),
                            context.getString(R.string.package_installer_title)
                        )
                    },
                    modifier = Modifier.testTag("package_installer_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = stringResource(R.string.share_action),
                        tint = palette.ink
                    )
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    UpdateStatusHeroCard(
                        details = details,
                        onUpdateViaStore = {
                            onUpdateRequested()
                            val opened = PackageInstallerHelper.openPackageInStore(context)
                            Toast.makeText(
                                context,
                                context.getString(
                                    if (opened) R.string.app_update_started_notice
                                    else R.string.app_update_ready_notice,
                                    details.availableVersionName
                                ),
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onOpenAppInfo = {
                            val opened = PackageInstallerHelper.openSystemAppInfo(context)
                            if (!opened) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.package_installer_app_info_unavailable),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    )

                    InstalledPackageInfoCard(
                        details = details,
                        onCopyDetails = {
                            copyPackageDetailsToClipboard(context, details)
                        }
                    )

                    LocalApkVerifierCard(
                        isVerifying = isVerifyingApk,
                        result = inspectionResult,
                        onPickApk = {
                            apkPickerLauncher.launch(
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        }
                    )

                    ReleaseNotesCard(versionName = details.availableVersionName)
                }
            }
        }
    }
}

@Composable
private fun UpdateStatusHeroCard(
    details: InstalledPackageDetails,
    onUpdateViaStore: () -> Unit,
    onOpenAppInfo: () -> Unit
) {
    val palette = PixgramTheme.palette
    val statusColor = if (details.isUpdateAvailable) palette.actionBlue else StandingGreen

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("package_installer_hero_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.InstallMobile,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = details.appName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.ink
                    )
                    Text(
                        text = "Installed v${details.versionName} (build ${details.versionCode})",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = statusColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = if (details.isUpdateAvailable) {
                            stringResource(R.string.package_installer_status_update_available)
                        } else {
                            stringResource(R.string.package_installer_status_up_to_date)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.canvas,
                border = BorderStroke(0.5.dp, palette.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.package_installer_installed_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                        Text(
                            text = "v${details.versionName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.ink
                        )
                    }
                    Text(
                        text = "→",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.mutedInk
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = stringResource(R.string.package_installer_available_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedInk
                        )
                        Text(
                            text = "v${details.availableVersionName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.actionBlue
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onUpdateViaStore,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.actionBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("package_installer_store_update_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.package_installer_update_store_action),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onOpenAppInfo,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("package_installer_app_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = palette.ink,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.package_installer_app_info_action),
                        color = palette.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledPackageInfoCard(
    details: InstalledPackageDetails,
    onCopyDetails: () -> Unit
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = palette.actionBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.package_installer_details_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = onCopyDetails,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("package_installer_copy_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        tint = palette.actionBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.package_installer_copy_action),
                        color = palette.actionBlue
                    )
                }
            }

            PackageDetailRow(label = "Package ID", value = details.packageName, monospace = true)
            PackageDetailRow(label = "Installer Source", value = details.installerDisplayLabel)
            PackageDetailRow(
                label = "APK Size",
                value = PackageInstallerHelper.formatBytes(details.apkSizeBytes)
            )
            PackageDetailRow(
                label = "SDK Range",
                value = "minSdk ${details.minSdk} • targetSdk ${details.targetSdk}"
            )
            PackageDetailRow(
                label = "First Installed",
                value = PackageInstallerHelper.formatTimestamp(details.firstInstallTimeMillis)
            )
            PackageDetailRow(
                label = "Last Updated",
                value = PackageInstallerHelper.formatTimestamp(details.lastUpdateTimeMillis)
            )
            PackageDetailRow(
                label = "Signing SHA-256",
                value = details.signingSha256Short,
                monospace = true
            )
        }
    }
}

@Composable
private fun LocalApkVerifierCard(
    isVerifying: Boolean,
    result: ApkArchiveInspectionResult?,
    onPickApk: () -> Unit
) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("package_installer_verifier_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.FileOpen,
                    contentDescription = null,
                    tint = palette.ink,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.package_installer_verifier_title),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }
            Text(
                text = stringResource(R.string.package_installer_verifier_desc),
                style = MaterialTheme.typography.bodySmall,
                color = palette.mutedInk
            )

            OutlinedButton(
                onClick = onPickApk,
                enabled = !isVerifying,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.actionBlue.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("package_installer_verify_apk_button")
            ) {
                if (isVerifying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = palette.actionBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Verifying APK…", color = palette.actionBlue)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.FileOpen,
                        contentDescription = null,
                        tint = palette.actionBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.package_installer_verify_apk_action),
                        color = palette.actionBlue
                    )
                }
            }

            when (result) {
                is ApkArchiveInspectionResult.Success -> {
                    val isOk = result.matchesAppPackage && result.isDeviceCompatible
                    val accent = if (isOk) StandingGreen else palette.badgeRed
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accent.copy(alpha = 0.08f),
                        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("package_installer_verify_success")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isOk) Icons.Outlined.CheckCircle else Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOk) "Valid APK archive verified" else "Package mismatch or incompatible SDK",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = accent
                                )
                            }
                            PackageDetailRow(label = "File", value = result.fileName)
                            PackageDetailRow(
                                label = "Size",
                                value = PackageInstallerHelper.formatBytes(result.fileSizeBytes)
                            )
                            PackageDetailRow(label = "Package", value = result.packageName, monospace = true)
                            PackageDetailRow(
                                label = "Version",
                                value = "v${result.versionName} (build ${result.versionCode})"
                            )
                            PackageDetailRow(
                                label = "Compatibility",
                                value = "minSdk ${result.minSdk} • targetSdk ${result.targetSdk}"
                            )
                            PackageDetailRow(
                                label = "Matches Pixgram",
                                value = if (result.matchesAppPackage) "Yes" else "No (different package ID)"
                            )
                            result.signatureMatchesInstalled?.let { matches ->
                                PackageDetailRow(
                                    label = "Signature",
                                    value = if (matches) "Matches installed app" else "Different signer key"
                                )
                            }
                            PackageDetailRow(
                                label = "SHA-256",
                                value = result.sha256Short,
                                monospace = true
                            )
                        }
                    }
                }
                is ApkArchiveInspectionResult.InvalidArchive -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.badgeRed.copy(alpha = 0.08f),
                        border = BorderStroke(0.75.dp, palette.badgeRed.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("package_installer_verify_error")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = palette.badgeRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = result.fileName,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.badgeRed
                                )
                                Text(
                                    text = result.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.ink
                                )
                            }
                        }
                    }
                }
                null -> Unit
            }

            Text(
                text = stringResource(R.string.package_installer_policy_note),
                style = MaterialTheme.typography.labelSmall,
                color = palette.mutedInk
            )
        }
    }
}

@Composable
private fun ReleaseNotesCard(versionName: String) {
    val palette = PixgramTheme.palette
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceElevated,
        border = BorderStroke(0.75.dp, palette.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.NewReleases,
                    contentDescription = null,
                    tint = palette.actionBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.package_installer_whats_new_title, versionName),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.ink
                )
            }

            PackageInstallerHelper.latestReleaseNotes.forEachIndexed { index, note ->
                if (index > 0) {
                    HorizontalDivider(thickness = 0.5.dp, color = palette.hairline)
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.ink
                    )
                    Text(
                        text = note.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
            }
        }
    }
}

@Composable
private fun PackageDetailRow(
    label: String,
    value: String,
    monospace: Boolean = false
) {
    val palette = PixgramTheme.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.mutedInk,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.Default
            ),
            color = palette.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun copyPackageDetailsToClipboard(context: Context, details: InstalledPackageDetails) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(
        ClipData.newPlainText(
            "Pixgram Package Details",
            PackageInstallerHelper.buildShareableSummary(details)
        )
    )
    Toast.makeText(
        context,
        context.getString(R.string.package_installer_copied_notice),
        Toast.LENGTH_SHORT
    ).show()
}
