package com.example

import com.example.ui.components.ChromeUpdateStatus
import com.example.ui.components.RECOMMENDED_CHROME_MAJOR
import com.example.ui.components.classifyChromeVersion
import com.example.ui.components.parseChromeMajorVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChromeAndControlCenterUnitTest {

    @Test
    fun parseChromeMajorVersion_extractsLeadingIntegerSafely() {
        assertEquals(131, parseChromeMajorVersion("131.0.6778.104"))
        assertEquals(120, parseChromeMajorVersion(" 120.0.6099.43 "))
        assertEquals(128, parseChromeMajorVersion("128"))
        assertNull(parseChromeMajorVersion(null))
        assertNull(parseChromeMajorVersion(""))
        assertNull(parseChromeMajorVersion("unknown"))
    }

    @Test
    fun classifyChromeVersion_reportsExpectedInstallStates() {
        assertEquals(
            ChromeUpdateStatus.NOT_INSTALLED,
            classifyChromeVersion(installed = false, enabled = false, versionName = null)
        )
        assertEquals(
            ChromeUpdateStatus.DISABLED,
            classifyChromeVersion(installed = true, enabled = false, versionName = "131.0.6778.104")
        )
        assertEquals(
            ChromeUpdateStatus.UPDATE_RECOMMENDED,
            classifyChromeVersion(
                installed = true,
                enabled = true,
                versionName = "${RECOMMENDED_CHROME_MAJOR - 1}.0.0.0"
            )
        )
        assertEquals(
            ChromeUpdateStatus.UP_TO_DATE,
            classifyChromeVersion(
                installed = true,
                enabled = true,
                versionName = "$RECOMMENDED_CHROME_MAJOR.0.6613.88"
            )
        )
        assertEquals(
            ChromeUpdateStatus.UPDATE_RECOMMENDED,
            classifyChromeVersion(installed = true, enabled = true, versionName = "invalid")
        )
    }
}
