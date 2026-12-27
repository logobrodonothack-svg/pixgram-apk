package com.example

import com.example.crash.DeviceErrorBrand
import com.example.crash.DeviceErrorReason
import com.example.crash.classifyThrowableReason
import com.example.crash.detectDeviceErrorBrand
import com.example.crash.resolveDeviceErrorReason
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class DeviceCrashRecoveryUnitTest {

    @Test
    fun detectDeviceErrorBrand_identifiesSamsungAndXiaomiFamilies() {
        assertEquals(DeviceErrorBrand.SAMSUNG, detectDeviceErrorBrand("samsung", "samsung"))
        assertEquals(DeviceErrorBrand.SAMSUNG, detectDeviceErrorBrand("Samsung", "SM-S928B"))
        assertEquals(DeviceErrorBrand.XIAOMI, detectDeviceErrorBrand("Xiaomi", "Xiaomi"))
        assertEquals(DeviceErrorBrand.XIAOMI, detectDeviceErrorBrand("Xiaomi", "Redmi"))
        assertEquals(DeviceErrorBrand.XIAOMI, detectDeviceErrorBrand("Redmi", "redmi"))
        assertEquals(DeviceErrorBrand.XIAOMI, detectDeviceErrorBrand("Xiaomi", "POCO"))
        assertEquals(DeviceErrorBrand.XIAOMI, detectDeviceErrorBrand("POCO", "poco"))
        assertEquals(DeviceErrorBrand.SAMSUNG, detectDeviceErrorBrand("Google", "pixel"))
    }

    @Test
    fun resolveDeviceErrorReason_classifiesAllFourVariants() {
        assertEquals(
            DeviceErrorReason.NO_INTERNET,
            resolveDeviceErrorReason(isOnline = false, message = null)
        )
        assertEquals(
            DeviceErrorReason.NO_INTERNET,
            resolveDeviceErrorReason(isOnline = true, message = "No internet connection")
        )
        assertEquals(
            DeviceErrorReason.SERVER_ERROR,
            resolveDeviceErrorReason(isOnline = true, message = "HTTP 503 Service Unavailable")
        )
        assertEquals(
            DeviceErrorReason.SERVER_ERROR,
            resolveDeviceErrorReason(isOnline = true, message = "Sever error occurred")
        )
        assertEquals(
            DeviceErrorReason.TRY_AGAIN,
            resolveDeviceErrorReason(isOnline = true, message = "Request timed out, please try again")
        )
        assertEquals(
            DeviceErrorReason.BUG_CLOSED,
            resolveDeviceErrorReason(isOnline = true, message = "NullPointerException in feed")
        )
    }

    @Test
    fun classifyThrowableReason_handlesNetworkTimeoutAndServerCauses() {
        assertEquals(
            DeviceErrorReason.NO_INTERNET,
            classifyThrowableReason(isOnline = false, throwable = IllegalStateException("boom"))
        )
        assertEquals(
            DeviceErrorReason.NO_INTERNET,
            classifyThrowableReason(isOnline = true, throwable = UnknownHostException("api.pixgram.app"))
        )
        assertEquals(
            DeviceErrorReason.TRY_AGAIN,
            classifyThrowableReason(isOnline = true, throwable = SocketTimeoutException("timeout"))
        )
        assertEquals(
            DeviceErrorReason.SERVER_ERROR,
            classifyThrowableReason(
                isOnline = true,
                throwable = RuntimeException("outer", IllegalStateException("500 internal server error"))
            )
        )
        assertEquals(
            DeviceErrorReason.BUG_CLOSED,
            classifyThrowableReason(isOnline = true, throwable = IllegalArgumentException("bad state"))
        )
    }

    @Test
    fun brandAndReasonKeys_roundTripAllEightCombinations() {
        val brands = DeviceErrorBrand.entries
        val reasons = DeviceErrorReason.entries
        assertEquals(2, brands.size)
        assertEquals(4, reasons.size)
        for (brand in brands) {
            assertEquals(brand, DeviceErrorBrand.fromKey(brand.key))
        }
        assertEquals(DeviceErrorBrand.XIAOMI, DeviceErrorBrand.fromKey("redmi"))
        assertEquals(DeviceErrorBrand.XIAOMI, DeviceErrorBrand.fromKey("poco"))
        for (reason in reasons) {
            assertEquals(reason, DeviceErrorReason.fromKey(reason.key))
        }
    }
}
