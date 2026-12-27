package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.PackageInstallerHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PackageInstallerUnitTest {

    @Test
    fun compareVersions_ordersSemanticVersionsCorrectly() {
        assertTrue(PackageInstallerHelper.compareVersions("2.5.0", "1.0") > 0)
        assertTrue(PackageInstallerHelper.compareVersions("1.10.0", "1.2.9") > 0)
        assertEquals(0, PackageInstallerHelper.compareVersions("v2.5.0", "2.5"))
        assertTrue(PackageInstallerHelper.isVersionNewer("1.0", "2.5.0"))
        assertFalse(PackageInstallerHelper.isVersionNewer("2.5.0", "2.5.0"))
        assertFalse(PackageInstallerHelper.isVersionNewer("3.0.0", "2.5.0"))
    }

    @Test
    fun formatInstallerLabel_mapsKnownStoresAndFallback() {
        assertEquals("Google Play Store", PackageInstallerHelper.formatInstallerLabel("com.android.vending"))
        assertEquals(
            "Android Package Installer",
            PackageInstallerHelper.formatInstallerLabel("com.google.android.packageinstaller")
        )
        assertEquals("Direct / Local Package Installer", PackageInstallerHelper.formatInstallerLabel(null))
        assertEquals("Direct / Local Package Installer", PackageInstallerHelper.formatInstallerLabel(""))
    }

    @Test
    fun formatBytes_handlesBytesKilobytesAndMegabytes() {
        assertEquals("Unknown", PackageInstallerHelper.formatBytes(0L))
        assertEquals("512 B", PackageInstallerHelper.formatBytes(512L))
        assertEquals("2.0 KB", PackageInstallerHelper.formatBytes(2048L))
        assertEquals("1.50 MB", PackageInstallerHelper.formatBytes(1_572_864L))
    }

    @Test
    fun inspectInstalledPackage_returnsRealMetadataAndShareSummary() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val details = PackageInstallerHelper.inspectInstalledPackage(context, "2.5.0")

        assertEquals(context.packageName, details.packageName)
        assertEquals("2.5.0", details.availableVersionName)
        val summary = PackageInstallerHelper.buildShareableSummary(details)
        assertTrue(summary.contains(details.packageName))
        assertTrue(summary.contains("2.5.0"))
    }
}
