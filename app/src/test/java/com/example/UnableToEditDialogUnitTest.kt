package com.example

import com.example.data.model.AccountStandingSummary
import com.example.data.model.CopyrightStrikeLevel
import com.example.ui.components.EditErrorReason
import com.example.ui.components.formatUnableToEditMessage
import com.example.ui.components.requiresSecurityCheckToEdit
import com.example.ui.components.resolveEditErrorReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnableToEditDialogUnitTest {

    @Test
    fun formatUnableToEditMessage_formatsBlankAndNamedAccounts() {
        assertEquals(
            "A security check for on Pixgram is required to proceed.",
            formatUnableToEditMessage(null)
        )
        assertEquals(
            "A security check for on Pixgram is required to proceed.",
            formatUnableToEditMessage("   ")
        )
        assertEquals(
            "A security check for Alex on Pixgram is required to proceed.",
            formatUnableToEditMessage("Alex")
        )
    }

    @Test
    fun requiresSecurityCheckToEdit_checksSuspensionAndExplicitFlag() {
        val suspended = AccountStandingSummary(
            level = CopyrightStrikeLevel.THREE,
            activeStrikeCount = 3,
            maxStrikes = 3,
            isSuspended = true,
            activeStrikes = emptyList(),
            allStrikes = emptyList(),
            copyrightSchoolCompleted = false
        )
        val healthy = AccountStandingSummary(
            level = CopyrightStrikeLevel.NONE,
            activeStrikeCount = 0,
            maxStrikes = 3,
            isSuspended = false,
            activeStrikes = emptyList(),
            allStrikes = emptyList(),
            copyrightSchoolCompleted = true
        )

        assertTrue(requiresSecurityCheckToEdit(suspended))
        assertTrue(requiresSecurityCheckToEdit(healthy, editBlockedBySecurity = true))
        assertFalse(requiresSecurityCheckToEdit(healthy, editBlockedBySecurity = false))
    }

    @Test
    fun resolveEditErrorReason_classifiesAllFourStates() {
        assertEquals(
            EditErrorReason.NO_INTERNET,
            resolveEditErrorReason(isOnline = false, errorMessage = "Server error")
        )
        assertEquals(
            EditErrorReason.NO_INTERNET,
            resolveEditErrorReason(isOnline = true, errorMessage = "No internet connection")
        )
        assertEquals(
            EditErrorReason.SERVER_ERROR,
            resolveEditErrorReason(isOnline = true, errorMessage = "Sever error 503")
        )
        assertEquals(
            EditErrorReason.SERVER_ERROR,
            resolveEditErrorReason(isOnline = true, errorMessage = "HTTP 500 Internal Error")
        )
        assertEquals(
            EditErrorReason.TRY_AGAIN,
            resolveEditErrorReason(isOnline = true, errorMessage = "Timed out, try again")
        )
        assertEquals(
            EditErrorReason.SECURITY_CHECK,
            resolveEditErrorReason(isOnline = true, errorMessage = null, requiresSecurityCheck = true)
        )
        assertEquals(
            EditErrorReason.TRY_AGAIN,
            resolveEditErrorReason(isOnline = true, errorMessage = null, requiresSecurityCheck = false)
        )
    }
}
