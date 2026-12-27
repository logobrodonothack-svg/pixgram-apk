package com.example

import com.example.ui.components.LibraryErrorReason
import com.example.ui.components.MAX_VALID_DEVICE_EPOCH_MS
import com.example.ui.components.MIN_VALID_DEVICE_EPOCH_MS
import com.example.ui.components.formatDeviceDateTime
import com.example.ui.components.isDeviceClockLikelyInaccurate
import com.example.ui.components.resolveLibraryErrorReason
import java.util.Locale
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryErrorAndSwitchAccountUnitTest {

    private val validEpochMs = 1798300000000L // Dec 2026

    @Test
    fun isDeviceClockLikelyInaccurate_flagsPastFutureAndSkewedClocks() {
        assertFalse(isDeviceClockLikelyInaccurate(validEpochMs))
        assertTrue(isDeviceClockLikelyInaccurate(MIN_VALID_DEVICE_EPOCH_MS - 1000L))
        assertTrue(isDeviceClockLikelyInaccurate(MAX_VALID_DEVICE_EPOCH_MS + 1000L))
        assertTrue(isDeviceClockLikelyInaccurate(epochMs = validEpochMs, serverEpochMs = validEpochMs + 10 * 60 * 1000L))
        assertFalse(isDeviceClockLikelyInaccurate(epochMs = validEpochMs, serverEpochMs = validEpochMs + 60 * 1000L))
    }

    @Test
    fun resolveLibraryErrorReason_returnsAllFourRequestedStates() {
        assertEquals(
            LibraryErrorReason.INACCURATE_CLOCK,
            resolveLibraryErrorReason(
                isOnline = true,
                errorMessage = "Your device date is inaccurate! Adjust your clock and try again.",
                deviceEpochMs = validEpochMs
            )
        )
        assertEquals(
            LibraryErrorReason.INACCURATE_CLOCK,
            resolveLibraryErrorReason(
                isOnline = true,
                errorMessage = null,
                deviceEpochMs = 946684800000L // Year 2000
            )
        )
        assertEquals(
            LibraryErrorReason.NO_INTERNET,
            resolveLibraryErrorReason(
                isOnline = false,
                errorMessage = null,
                deviceEpochMs = validEpochMs
            )
        )
        assertEquals(
            LibraryErrorReason.NO_INTERNET,
            resolveLibraryErrorReason(
                isOnline = true,
                errorMessage = "No internet connection",
                deviceEpochMs = validEpochMs
            )
        )
        assertEquals(
            LibraryErrorReason.TRY_AGAIN,
            resolveLibraryErrorReason(
                isOnline = true,
                errorMessage = "Request timed out. Please try again.",
                deviceEpochMs = validEpochMs
            )
        )
        assertEquals(
            LibraryErrorReason.GENERIC,
            resolveLibraryErrorReason(
                isOnline = true,
                errorMessage = "Unexpected error",
                deviceEpochMs = validEpochMs
            )
        )
    }

    @Test
    fun formatDeviceDateTime_formatsReadableTimestamp() {
        val formatted = formatDeviceDateTime(
            epochMs = 1767225600000L, // Jan 1, 2026 00:00 UTC
            timeZone = TimeZone.getTimeZone("UTC"),
            locale = Locale.US
        )
        assertTrue(formatted.contains("2026"))
        assertTrue(formatted.contains("Jan"))
        assertTrue(formatted.contains("UTC"))
    }
}
