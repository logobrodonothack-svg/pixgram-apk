package com.example

import com.example.data.model.AccountStandingSummary
import com.example.data.model.CopyrightStrikeLevel
import com.example.ui.screens.GOOGLE_ACCOUNT_YOUTUBE_HELP_URL
import com.example.ui.screens.isAccountHandleSuspended
import com.example.ui.screens.normalizeProfileHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuspendedAccountProfileUnitTest {

    @Test
    fun normalizeProfileHandle_stripsPrefixesAndWhitespace() {
        assertEquals("logodoehddsln36", normalizeProfileHandle("/u/logodoehddsln36"))
        assertEquals("logodoehddsln36", normalizeProfileHandle("u/logodoehddsln36"))
        assertEquals("logodoehddsln36", normalizeProfileHandle("@logodoehddsln36"))
        assertEquals("username", normalizeProfileHandle("  /u/@username/posts?ref=1  "))
        assertEquals("", normalizeProfileHandle("   "))
    }

    @Test
    fun isAccountHandleSuspended_honorsExplicitFlagAndOwnStanding() {
        val suspendedStanding = AccountStandingSummary(
            level = CopyrightStrikeLevel.THREE,
            activeStrikeCount = 3,
            maxStrikes = 3,
            isSuspended = true,
            activeStrikes = emptyList(),
            allStrikes = emptyList(),
            copyrightSchoolCompleted = false
        )
        val healthyStanding = AccountStandingSummary(
            level = CopyrightStrikeLevel.NONE,
            activeStrikeCount = 0,
            maxStrikes = 3,
            isSuspended = false,
            activeStrikes = emptyList(),
            allStrikes = emptyList(),
            copyrightSchoolCompleted = true
        )

        assertTrue(
            isAccountHandleSuspended(
                handle = "logodoehddsln36",
                isOwnProfile = false,
                accountStanding = healthyStanding,
                explicitSuspended = true
            )
        )
        assertTrue(
            isAccountHandleSuspended(
                handle = "myhandle",
                isOwnProfile = true,
                accountStanding = suspendedStanding,
                explicitSuspended = false
            )
        )
        assertFalse(
            isAccountHandleSuspended(
                handle = "othercreator",
                isOwnProfile = false,
                accountStanding = suspendedStanding,
                explicitSuspended = false
            )
        )
        assertFalse(
            isAccountHandleSuspended(
                handle = "myhandle",
                isOwnProfile = true,
                accountStanding = healthyStanding,
                explicitSuspended = false
            )
        )
    }

    @Test
    fun rulesSupportUrl_matchesExpectedGoogleAccountsHelpLink() {
        assertEquals(
            "https://support.google.com/accounts/answer/40039?hl=en&p=youtube",
            GOOGLE_ACCOUNT_YOUTUBE_HELP_URL
        )
    }
}
