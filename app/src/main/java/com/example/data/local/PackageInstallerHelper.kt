package com.example.data.local

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import com.example.data.local.AccountPreferencesStore.Companion.CURRENT_APP_UPDATE_VERSION
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class InstalledPackageDetails(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int,
    val targetSdk: Int,
    val installerPackageName: String?,
    val installerDisplayLabel: String,
    val firstInstallTimeMillis: Long,
    val lastUpdateTimeMillis: Long,
    val apkSizeBytes: Long,
    val signingSha256Short: String,
    val availableVersionName: String,
    val isUpdateAvailable: Boolean
)

sealed class ApkArchiveInspectionResult {
    data class Success(
        val fileName: String,
        val fileSizeBytes: Long,
        val sha256Short: String,
        val packageName: String,
        val versionName: String,
        val versionCode: Long,
        val minSdk: Int,
        val targetSdk: Int,
        val matchesAppPackage: Boolean,
        val isNewerVersion: Boolean,
        val isDeviceCompatible: Boolean,
        val signatureMatchesInstalled: Boolean?
    ) : ApkArchiveInspectionResult()

    data class InvalidArchive(
        val fileName: String,
        val reason: String
    ) : ApkArchiveInspectionResult()
}

data class ReleaseNoteItem(
    val title: String,
    val detail: String
)

object PackageInstallerHelper {

    val latestReleaseNotes: List<ReleaseNoteItem> = listOf(
        ReleaseNoteItem(
            title = "Update & Package Installer",
            detail = "Real package details, store update launcher, app info shortcut, and zero-permission local APK verifier."
        ),
        ReleaseNoteItem(
            title = "Profile Go Live & Auth Gate",
            detail = "Go Live directly from your Profile Page, with a Sign in / Sign up gate for guests."
        ),
        ReleaseNoteItem(
            title = "1–90 Day Upload Scheduling",
            detail = "Schedule Stories, Photos, Videos, and Shorts 1 to 90 days ahead with quick presets and a publish-now queue."
        ),
        ReleaseNoteItem(
            title = "Live Broadcast Stability",
            detail = "Fixed Android media projection foreground service startup for Camera and Screen Broadcast."
        ),
        ReleaseNoteItem(
            title = "AI Post Generator & 309 AH Calendar",
            detail = "Create single or 10-date scheduled AI posts (0921–0922, -68 days) and explore the full 309 AH Hijri calendar."
        )
    )

    fun inspectInstalledPackage(
        context: Context,
        availableVersionName: String = CURRENT_APP_UPDATE_VERSION
    ): InstalledPackageDetails {
        val pm = context.packageManager
        val pkgName = context.packageName
        val info = getPackageInfoCompat(pm, pkgName)
        val appInfo = info?.applicationInfo
        val appName = appInfo?.let { runCatching { pm.getApplicationLabel(it).toString() }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
            ?: "Pixgram"
        val versionName = info?.versionName?.takeIf { it.isNotBlank() } ?: "1.0"
        val versionCode = info?.let { extractVersionCode(it) } ?: 1L
        val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            appInfo?.minSdkVersion ?: 24
        } else {
            24
        }
        val targetSdk = appInfo?.targetSdkVersion ?: Build.VERSION.SDK_INT
        val installerPkg = getInstallerPackageNameCompat(pm, pkgName)
        val apkSizeBytes = appInfo?.sourceDir?.let { path ->
            runCatching { File(path).takeIf { it.exists() }?.length() ?: 0L }.getOrDefault(0L)
        } ?: 0L
        val signingShort = info?.let { extractFirstSigningSha256Short(it) }.orEmpty().ifBlank { "Unavailable" }
        val cleanAvailable = availableVersionName.trim().ifBlank { CURRENT_APP_UPDATE_VERSION }

        return InstalledPackageDetails(
            appName = appName,
            packageName = pkgName,
            versionName = versionName,
            versionCode = versionCode,
            minSdk = minSdk,
            targetSdk = targetSdk,
            installerPackageName = installerPkg,
            installerDisplayLabel = formatInstallerLabel(installerPkg),
            firstInstallTimeMillis = info?.firstInstallTime ?: 0L,
            lastUpdateTimeMillis = info?.lastUpdateTime ?: 0L,
            apkSizeBytes = apkSizeBytes,
            signingSha256Short = signingShort,
            availableVersionName = cleanAvailable,
            isUpdateAvailable = isVersionNewer(versionName, cleanAvailable)
        )
    }

    /**
     * Inspects a user-selected APK file via the zero-permission Storage Access Framework.
     * Copies to a temporary cache file strictly for read-only metadata parsing and SHA-256
     * verification, then deletes the temp file immediately. Never executes or installs code.
     */
    fun inspectApkArchive(context: Context, uri: Uri): ApkArchiveInspectionResult {
        val displayName = resolveDisplayName(context, uri)
        val tempFile = File.createTempFile("pixgram_verify_", ".apk", context.cacheDir)
        return try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return ApkArchiveInspectionResult.InvalidArchive(
                    fileName = displayName,
                    reason = "Could not open the selected file."
                )
            val digest = MessageDigest.getInstance("SHA-256")
            var totalBytes = 0L
            input.use { stream ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = stream.read(buffer)
                        if (read <= 0) break
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                        totalBytes += read
                    }
                }
            }

            if (totalBytes == 0L) {
                return ApkArchiveInspectionResult.InvalidArchive(
                    fileName = displayName,
                    reason = "This file is empty (0 bytes)."
                )
            }

            val pm = context.packageManager
            val archiveInfo = getPackageArchiveInfoCompat(pm, tempFile.absolutePath)
                ?: return ApkArchiveInspectionResult.InvalidArchive(
                    fileName = displayName,
                    reason = "Not a valid Android APK package archive."
                )

            val shaShort = digest.digest().joinToString(":") { "%02X".format(it) }.take(23)
            val installedInfo = getPackageInfoCompat(pm, context.packageName)
            val installedVersionCode = installedInfo?.let { extractVersionCode(it) } ?: 0L
            val installedVersionName = installedInfo?.versionName.orEmpty()
            val archiveVersionName = archiveInfo.versionName?.takeIf { it.isNotBlank() } ?: "Unknown"
            val archiveVersionCode = extractVersionCode(archiveInfo)
            val archiveAppInfo = archiveInfo.applicationInfo
            val minSdk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                archiveAppInfo?.minSdkVersion ?: 24
            } else {
                24
            }
            val targetSdk = archiveAppInfo?.targetSdkVersion ?: 0
            val matchesPkg = archiveInfo.packageName == context.packageName
            val installedSig = installedInfo?.let { extractFirstSigningSha256Short(it) }.orEmpty()
            val archiveSig = extractFirstSigningSha256Short(archiveInfo)
            val sigMatches = if (installedSig.isNotBlank() && archiveSig.isNotBlank()) {
                installedSig.equals(archiveSig, ignoreCase = true)
            } else {
                null
            }
            val newer = archiveVersionCode > installedVersionCode ||
                isVersionNewer(installedVersionName, archiveVersionName)

            ApkArchiveInspectionResult.Success(
                fileName = displayName,
                fileSizeBytes = totalBytes,
                sha256Short = shaShort,
                packageName = archiveInfo.packageName.orEmpty(),
                versionName = archiveVersionName,
                versionCode = archiveVersionCode,
                minSdk = minSdk,
                targetSdk = targetSdk,
                matchesAppPackage = matchesPkg,
                isNewerVersion = newer,
                isDeviceCompatible = Build.VERSION.SDK_INT >= minSdk,
                signatureMatchesInstalled = sigMatches
            )
        } catch (t: Throwable) {
            ApkArchiveInspectionResult.InvalidArchive(
                fileName = displayName,
                reason = t.message?.takeIf { it.isNotBlank() } ?: "Failed to verify APK archive."
            )
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    fun compareVersions(first: String, second: String): Int {
        val aParts = parseVersionNumbers(first)
        val bParts = parseVersionNumbers(second)
        val maxLen = maxOf(aParts.size, bParts.size)
        for (i in 0 until maxLen) {
            val a = aParts.getOrElse(i) { 0 }
            val b = bParts.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }

    fun isVersionNewer(installedVersion: String, candidateVersion: String): Boolean =
        compareVersions(candidateVersion, installedVersion) > 0

    fun formatInstallerLabel(installerPackage: String?): String = when (installerPackage?.trim()) {
        null, "" -> "Direct / Local Package Installer"
        "com.android.vending" -> "Google Play Store"
        "com.google.android.packageinstaller",
        "com.android.packageinstaller" -> "Android Package Installer"
        "com.amazon.venezia" -> "Amazon Appstore"
        "com.sec.android.app.samsungapps" -> "Galaxy Store"
        else -> installerPackage
    }

    fun formatBytes(bytes: Long): String = when {
        bytes <= 0L -> "Unknown"
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
    }

    fun formatTimestamp(millis: Long): String {
        if (millis <= 0L) return "Unknown"
        val fmt = SimpleDateFormat("MMM d, yyyy • HH:mm", Locale.getDefault())
        return fmt.format(Date(millis))
    }

    fun buildShareableSummary(details: InstalledPackageDetails): String = buildString {
        appendLine("${details.appName} Package Details")
        appendLine("Package: ${details.packageName}")
        appendLine("Installed: v${details.versionName} (build ${details.versionCode})")
        appendLine("Available: v${details.availableVersionName}")
        appendLine("Installer: ${details.installerDisplayLabel}")
        appendLine("APK Size: ${formatBytes(details.apkSizeBytes)}")
        appendLine("SDK: min ${details.minSdk} / target ${details.targetSdk}")
        append("Signing SHA-256: ${details.signingSha256Short}")
    }

    fun openSystemAppInfo(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openPackageInStore(context: Context): Boolean {
        val pkg = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(marketIntent); true }.getOrDefault(false)) {
            return true
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(webIntent); true }.getOrDefault(false)
    }

    private fun parseVersionNumbers(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
        if (cleaned.isEmpty()) return listOf(0)
        return cleaned.split('.', '-', '_').mapNotNull { segment ->
            val digits = segment.takeWhile { it.isDigit() }
            digits.toIntOrNull()
        }.ifEmpty { listOf(0) }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            val name = cursor.getString(idx)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
        }
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "package.apk"
    }

    @Suppress("DEPRECATION")
    private fun getPackageInfoCompat(pm: PackageManager, pkgName: String): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    pkgName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(pkgName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageInfo(pkgName, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun getPackageArchiveInfoCompat(pm: PackageManager, archivePath: String): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    archivePath,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(archivePath, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageArchiveInfo(archivePath, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun getInstallerPackageNameCompat(pm: PackageManager, pkgName: String): String? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                pm.getInstallSourceInfo(pkgName).installingPackageName
            } else {
                pm.getInstallerPackageName(pkgName)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun extractVersionCode(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            info.versionCode.toLong()
        }
    }

    @Suppress("DEPRECATION")
    private fun extractFirstSigningSha256Short(info: PackageInfo): String {
        val bytes = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = info.signingInfo ?: return ""
                val sigs = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    signingInfo.signingCertificateHistory
                }
                sigs?.firstOrNull()?.toByteArray()
            } else {
                info.signatures?.firstOrNull()?.toByteArray()
            }
        }.getOrNull() ?: return ""
        return runCatching {
            val md = MessageDigest.getInstance("SHA-256")
            md.digest(bytes).joinToString(":") { "%02X".format(it) }.take(23)
        }.getOrDefault("")
    }
}
