package com.example

import com.example.ui.components.PIXGRAM_SUSPENDED_HELP_URL
import com.example.ui.components.formatSuspendedAccountDialogMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class SuspendedAccountDialogUnitTest {

    @Test
    fun formatSuspendedAccountDialogMessage_normalizesHandleFormats() {
        assertEquals(
            "Your account (@logodoehddsln36) is currently suspended. For more information, please log into pixgram.com.",
            formatSuspendedAccountDialogMessage("logodoehddsln36")
        )
        assertEquals(
            "Your account (@logodoehddsln36) is currently suspended. For more information, please log into pixgram.com.",
            formatSuspendedAccountDialogMessage("@logodoehddsln36")
        )
        assertEquals(
            "Your account (@logodoehddsln36) is currently suspended. For more information, please log into pixgram.com.",
            formatSuspendedAccountDialogMessage("/u/logodoehddsln36")
        )
        assertEquals(
            "Your account (@username) is currently suspended. For more information, please log into pixgram.com.",
            formatSuspendedAccountDialogMessage("   ")
        )
    }

    @Test
    fun helpUrl_matchesRequestedGoogleSupportLink() {
        assertEquals(
            "https://support.google.com/accounts/answer/40039?hl=en&p=youtube",
            PIXGRAM_SUSPENDED_HELP_URL
        )
    }
}
