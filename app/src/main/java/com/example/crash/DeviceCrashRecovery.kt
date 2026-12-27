package com.example.crash

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale

/**
 * Supported OEM crash/error recovery dialog styles.
 */
enum class DeviceErrorBrand(val key: String, val displayLabel: String) {
    SAMSUNG("samsung", "Samsung"),
    XIAOMI("xiaomi", "Xiaomi / Redmi / Poco");

    companion object {
        fun fromKey(key: String?): DeviceErrorBrand = when (key?.lowercase(Locale.US)) {
            XIAOMI.key, "redmi", "poco" -> XIAOMI
            else -> SAMSUNG
        }
    }
}

/**
 * Error variants surfaced in device-styled crash/error recovery dialogs.
 */
enum class DeviceErrorReason(val key: String, val displayLabel: String) {
    BUG_CLOSED("bug_closed", "Standard"),
    TRY_AGAIN("try_again", "Try again"),
    NO_INTERNET("no_internet", "No internet connection"),
    SERVER_ERROR("server_error", "Server error");

    companion object {
        fun fromKey(key: String?): DeviceErrorReason = when (key?.lowercase(Locale.US)) {
            TRY_AGAIN.key -> TRY_AGAIN
            NO_INTERNET.key -> NO_INTERNET
            SERVER_ERROR.key -> SERVER_ERROR
            else -> BUG_CLOSED
        }
    }
}

/**
 * Persisted or triggered error recovery payload rendered to the user.
 */
data class PendingCrashReport(
    val brand: DeviceErrorBrand,
    val reason: DeviceErrorReason,
    val summary: String = "",
    val timestampMs: Long = System.currentTimeMillis()
)

/**
 * Detects whether the current handset matches Samsung One UI or Xiaomi/Redmi/Poco MIUI/HyperOS.
 */
fun detectDeviceErrorBrand(
    manufacturer: String? = Build.MANUFACTURER,
    brand: String? = Build.BRAND
): DeviceErrorBrand {
    val combined = "${manufacturer.orEmpty()} ${brand.orEmpty()}".lowercase(Locale.US)
    return when {
        combined.contains("xiaomi") ||
            combined.contains("redmi") ||
            combined.contains("poco") -> DeviceErrorBrand.XIAOMI

        combined.contains("samsung") -> DeviceErrorBrand.SAMSUNG
        else -> DeviceErrorBrand.SAMSUNG
    }
}

/**
 * Maps runtime connectivity and error messages/exceptions to the matching recovery reason.
 */
fun resolveDeviceErrorReason(
    isOnline: Boolean,
    message: String? = null
): DeviceErrorReason {
    val msg = message.orEmpty().lowercase(Locale.US)
    if (!isOnline ||
        msg.contains("no internet") ||
        msg.contains("offline") ||
        msg.contains("unknownhost") ||
        msg.contains("unable to resolve host") ||
        msg.contains("network is unreachable") ||
        msg.contains("failed to connect") ||
        msg.contains("no address associated")
    ) {
        return DeviceErrorReason.NO_INTERNET
    }
    if (msg.contains("server error") ||
        msg.contains("sever error") ||
        msg.contains("500") ||
        msg.contains("502") ||
        msg.contains("503") ||
        msg.contains("504") ||
        msg.contains("bad gateway") ||
        msg.contains("service unavailable") ||
        msg.contains("internal error") ||
        msg.contains("firestore") ||
        msg.contains("backend")
    ) {
        return DeviceErrorReason.SERVER_ERROR
    }
    if (msg.contains("try again") ||
        msg.contains("retry") ||
        msg.contains("timed out") ||
        msg.contains("timeout") ||
        msg.contains("temporary")
    ) {
        return DeviceErrorReason.TRY_AGAIN
    }
    return DeviceErrorReason.BUG_CLOSED
}

/**
 * Classifies a thrown exception safely into a [DeviceErrorReason].
 */
fun classifyThrowableReason(isOnline: Boolean, throwable: Throwable?): DeviceErrorReason {
    if (!isOnline) return DeviceErrorReason.NO_INTERNET
    var current: Throwable? = throwable
    var depth = 0
    while (current != null && depth < 6) {
        when (current) {
            is UnknownHostException -> return DeviceErrorReason.NO_INTERNET
            is SocketTimeoutException -> return DeviceErrorReason.TRY_AGAIN
            is IOException -> {
                val resolved = resolveDeviceErrorReason(isOnline = true, message = current.message)
                if (resolved != DeviceErrorReason.BUG_CLOSED) return resolved
            }
        }
        val msgResolved = resolveDeviceErrorReason(isOnline = true, message = current.message)
        if (msgResolved != DeviceErrorReason.BUG_CLOSED) return msgResolved
        current = current.cause
        depth++
    }
    return DeviceErrorReason.BUG_CLOSED
}

/**
 * Persists uncaught crash details across restarts and exposes an active recovery flow
 * so Pixgram can present Samsung or Xiaomi/Redmi/Poco styled recovery dialogs.
 */
object CrashRecoveryStore {
    private const val PREFS_NAME = "pixgram_crash_recovery"
    private const val KEY_PENDING = "pending_crash"
    private const val KEY_BRAND = "crash_brand"
    private const val KEY_REASON = "crash_reason"
    private const val KEY_SUMMARY = "crash_summary"
    private const val KEY_TIMESTAMP = "crash_timestamp_ms"
    private const val MAX_SUMMARY_CHARS = 180

    @Volatile
    private var handlerInstalled = false

    private val _activeReport = MutableStateFlow<PendingCrashReport?>(null)
    val activeReport: StateFlow<PendingCrashReport?> = _activeReport.asStateFlow()

    fun installGlobalHandler(application: Application) {
        if (handlerInstalled) return
        handlerInstalled = true
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val online = isNetworkConnectedSafely(application)
                val report = PendingCrashReport(
                    brand = detectDeviceErrorBrand(),
                    reason = classifyThrowableReason(online, throwable),
                    summary = sanitizeSummary(throwable),
                    timestampMs = System.currentTimeMillis()
                )
                saveReport(application, report, emitImmediately = false)
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    fun showRecoveryDialog(
        context: Context,
        brand: DeviceErrorBrand = detectDeviceErrorBrand(),
        reason: DeviceErrorReason,
        summary: String = "",
        persist: Boolean = false
    ) {
        val report = PendingCrashReport(
            brand = brand,
            reason = reason,
            summary = summary.trim().take(MAX_SUMMARY_CHARS),
            timestampMs = System.currentTimeMillis()
        )
        if (persist) {
            saveReport(context, report, emitImmediately = true)
        } else {
            _activeReport.value = report
        }
    }

    fun saveReport(
        context: Context,
        report: PendingCrashReport,
        emitImmediately: Boolean = true
    ) {
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putBoolean(KEY_PENDING, true)
                .putString(KEY_BRAND, report.brand.key)
                .putString(KEY_REASON, report.reason.key)
                .putString(KEY_SUMMARY, report.summary.take(MAX_SUMMARY_CHARS))
                .putLong(KEY_TIMESTAMP, report.timestampMs)
                .commit()
        }
        if (emitImmediately) {
            _activeReport.value = report
        }
    }

    fun loadPendingReport(context: Context): PendingCrashReport? {
        return runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(KEY_PENDING, false)) return null
            val report = PendingCrashReport(
                brand = DeviceErrorBrand.fromKey(prefs.getString(KEY_BRAND, null)),
                reason = DeviceErrorReason.fromKey(prefs.getString(KEY_REASON, null)),
                summary = prefs.getString(KEY_SUMMARY, "").orEmpty(),
                timestampMs = prefs.getLong(KEY_TIMESTAMP, System.currentTimeMillis())
            )
            _activeReport.value = report
            report
        }.getOrNull()
    }

    fun clearPendingReport(context: Context) {
        runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
        }
        _activeReport.value = null
    }

    private fun sanitizeSummary(throwable: Throwable?): String {
        if (throwable == null) return ""
        val typeName = throwable.javaClass.simpleName.ifBlank { "Error" }
        val message = throwable.message
            .orEmpty()
            .replace(Regex("\\s+"), " ")
            .trim()
        return if (message.isBlank()) {
            typeName
        } else {
            "$typeName: $message".take(MAX_SUMMARY_CHARS)
        }
    }

    private fun isNetworkConnectedSafely(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching true
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(true)
}
