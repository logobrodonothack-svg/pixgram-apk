package com.example

import com.example.auth.AuthManager
import com.example.auth.LoginErrorReason
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginErrorUnitTest {

    @Test
    fun classifySignInError_unexpectedErrorMapsToUnexpectedReason() {
        val result = AuthManager.classifySignInError(IllegalStateException("Unmapped crash 42"))
        assertEquals(LoginErrorReason.UNEXPECTED, result.loginErrorReason)
        assertEquals(AuthManager.UNABLE_TO_LOGIN_UNEXPECTED_MESSAGE, result.message)
    }

    @Test
    fun classifySignInError_timeoutMapsToTryAgainReason() {
        val timeout = AuthManager.classifySignInError(SocketTimeoutException("Timed out"))
        assertEquals(LoginErrorReason.TRY_AGAIN, timeout.loginErrorReason)
        assertTrue(timeout.message.contains("try again", ignoreCase = true))

        val temporary = AuthManager.classifySignInError(
            IllegalStateException("Something went wrong. Please try again.")
        )
        assertEquals(LoginErrorReason.TRY_AGAIN, temporary.loginErrorReason)
        assertTrue(temporary.message.contains("Google Account Help"))
    }

    @Test
    fun classifySignInError_offlineMapsToNoInternetReason() {
        val unknownHost = AuthManager.classifySignInError(UnknownHostException("Unable to resolve host"))
        assertEquals(LoginErrorReason.NO_INTERNET, unknownHost.loginErrorReason)
        assertTrue(unknownHost.message.contains("internet connection", ignoreCase = true))

        val internalTypo = AuthManager.classifySignInError(
            RuntimeException("Please check your Internal connection and Try again.")
        )
        assertEquals(LoginErrorReason.NO_INTERNET, internalTypo.loginErrorReason)
    }

    @Test
    fun classifySignInError_serverFailureMapsToServerErrorReason() {
        val serverErr = AuthManager.classifySignInError(RuntimeException("503 Service Unavailable"))
        assertEquals(LoginErrorReason.SERVER_ERROR, serverErr.loginErrorReason)
        assertTrue(serverErr.message.contains("Server error", ignoreCase = true))

        val severTypo = AuthManager.classifySignInError(RuntimeException("Sever Error"))
        assertEquals(LoginErrorReason.SERVER_ERROR, severTypo.loginErrorReason)
    }
}
