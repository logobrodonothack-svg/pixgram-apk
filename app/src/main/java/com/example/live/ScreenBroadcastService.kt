package com.example.live

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.IBinder
import android.util.DisplayMetrics
import android.util.Log
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import kotlin.math.max

data class ScreenBroadcastTelemetry(
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val title: String = "",
    val startedAtMillis: Long = 0L,
    val captureWidth: Int = 0,
    val captureHeight: Int = 0,
    val framesCaptured: Long = 0L,
    val latestFrame: Bitmap? = null,
    val errorMessage: String? = null
)

class ScreenBroadcastService : Service() {

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null
    private var lastFrameEmitMillis: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopBroadcast()
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_PAUSE -> {
                val current = _telemetry.value
                _telemetry.value = current.copy(isPaused = !current.isPaused)
                updateNotification(current.title, !current.isPaused)
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Live Screen Broadcast" }
                val dataIntent = readResultData(intent)
                if (resultCode != Activity.RESULT_OK || dataIntent == null) {
                    _telemetry.value = _telemetry.value.copy(
                        isRunning = false,
                        errorMessage = "Screen capture permission was not granted."
                    )
                    stopSelf()
                    return START_NOT_STICKY
                }
                val started = startForegroundCompat(title, isPaused = false)
                if (!started) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                startProjection(resultCode, dataIntent, title)
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        stopBroadcast(preserveError = true)
        super.onDestroy()
    }

    private fun readResultData(intent: Intent): Intent? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(EXTRA_RESULT_DATA)
        }
    }

    private fun startForegroundCompat(title: String, isPaused: Boolean): Boolean {
        return try {
            ensureNotificationChannel()
            val notification = buildNotification(title, isPaused)
            val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            } else {
                0
            }
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                serviceType
            )
            true
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to promote ScreenBroadcastService to mediaProjection foreground", t)
            _telemetry.value = ScreenBroadcastTelemetry(
                isRunning = false,
                errorMessage = t.localizedMessage
                    ?: "Could not start media projection foreground service."
            )
            false
        }
    }

    private fun updateNotification(title: String, isPaused: Boolean) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.notify(NOTIFICATION_ID, buildNotification(title, isPaused))
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.go_live_notification_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = getString(R.string.go_live_notification_channel_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun buildNotification(title: String, isPaused: Boolean): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, ScreenBroadcastService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            102,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusText = if (isPaused) {
            "Screen broadcast preview paused"
        } else {
            "Screen broadcast active • Tap to return"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(statusText)
            .setOngoing(true)
            .setContentIntent(openPending)
            .addAction(0, getString(R.string.go_live_stop_action), stopPending)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    @SuppressLint("WrongConstant")
    private fun startProjection(resultCode: Int, dataIntent: Intent, title: String) {
        // Only release prior capture resources here — do NOT call stopForeground() before getMediaProjection()
        // because Android 14+ requires FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION to remain active.
        releaseProjectionResources()
        try {
            val projectionManager =
                getSystemService(Context.MEDIA_PROJECTION_SERVICE) as? MediaProjectionManager
            val projection = projectionManager?.getMediaProjection(resultCode, dataIntent)
            if (projection == null) {
                _telemetry.value = ScreenBroadcastTelemetry(
                    isRunning = false,
                    errorMessage = "MediaProjection service is unavailable on this device."
                )
                stopBroadcast(preserveError = true)
                stopSelf()
                return
            }

            val windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.getRealMetrics(metrics)
            val maxDim = 720
            val scale = minOf(
                1f,
                maxDim.toFloat() / max(metrics.widthPixels, metrics.heightPixels).coerceAtLeast(1)
            )
            val capWidth = (metrics.widthPixels * scale).toInt().coerceAtLeast(320)
            val capHeight = (metrics.heightPixels * scale).toInt().coerceAtLeast(320)
            val densityDpi = metrics.densityDpi.coerceAtLeast(120)

            val thread = HandlerThread("pixgram_screen_broadcast").apply { start() }
            val handler = Handler(thread.looper)
            captureThread = thread
            captureHandler = handler

            projection.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    stopBroadcast()
                    stopSelf()
                }
            }, handler)

            val reader = ImageReader.newInstance(capWidth, capHeight, PixelFormat.RGBA_8888, 2)
            reader.setOnImageAvailableListener({ ir ->
                val image = runCatching { ir.acquireLatestImage() }.getOrNull() ?: return@setOnImageAvailableListener
                try {
                    val state = _telemetry.value
                    if (!state.isRunning || state.isPaused) return@setOnImageAvailableListener

                    val now = System.currentTimeMillis()
                    // Keep lightweight preview updates (~3 fps) to preserve smooth battery & memory usage
                    if (now - lastFrameEmitMillis < 320L && state.framesCaptured > 0L) {
                        _telemetry.value = state.copy(framesCaptured = state.framesCaptured + 1L)
                        return@setOnImageAvailableListener
                    }
                    lastFrameEmitMillis = now

                    val plane = image.planes.firstOrNull() ?: return@setOnImageAvailableListener
                    val buffer: ByteBuffer = plane.buffer
                    val pixelStride = plane.pixelStride
                    val rowStride = plane.rowStride
                    val rowPadding = rowStride - pixelStride * image.width
                    val rawWidth = image.width + (rowPadding / pixelStride)
                    val tempBitmap = Bitmap.createBitmap(
                        rawWidth.coerceAtLeast(image.width),
                        image.height,
                        Bitmap.Config.ARGB_8888
                    )
                    tempBitmap.copyPixelsFromBuffer(buffer)
                    val cropped = if (tempBitmap.width != image.width) {
                        Bitmap.createBitmap(tempBitmap, 0, 0, image.width, image.height).also {
                            tempBitmap.recycle()
                        }
                    } else {
                        tempBitmap
                    }

                    _telemetry.value = _telemetry.value.copy(
                        framesCaptured = state.framesCaptured + 1L,
                        latestFrame = cropped
                    )
                } catch (t: Throwable) {
                    Log.w(TAG, "Frame capture skipped", t)
                } finally {
                    runCatching { image.close() }
                }
            }, handler)

            imageReader = reader
            mediaProjection = projection
            virtualDisplay = projection.createVirtualDisplay(
                "PixgramScreenBroadcast",
                capWidth,
                capHeight,
                densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                reader.surface,
                null,
                handler
            )

            _telemetry.value = ScreenBroadcastTelemetry(
                isRunning = true,
                isPaused = false,
                title = title,
                startedAtMillis = System.currentTimeMillis(),
                captureWidth = capWidth,
                captureHeight = capHeight,
                framesCaptured = 0L,
                latestFrame = null,
                errorMessage = null
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start MediaProjection screen broadcast", t)
            _telemetry.value = ScreenBroadcastTelemetry(
                isRunning = false,
                errorMessage = t.localizedMessage ?: "Unable to start screen broadcast."
            )
            stopBroadcast(preserveError = true)
            stopSelf()
        }
    }

    private fun releaseProjectionResources(preserveError: Boolean = true) {
        runCatching { virtualDisplay?.release() }
        virtualDisplay = null
        runCatching { imageReader?.close() }
        imageReader = null
        runCatching { mediaProjection?.stop() }
        mediaProjection = null
        runCatching { captureThread?.quitSafely() }
        captureThread = null
        captureHandler = null
        val prev = _telemetry.value
        _telemetry.value = prev.copy(
            isRunning = false,
            isPaused = false,
            errorMessage = if (preserveError) prev.errorMessage else null
        )
    }

    private fun stopBroadcast(preserveError: Boolean = false) {
        releaseProjectionResources(preserveError = preserveError)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
    }

    companion object {
        private const val TAG = "ScreenBroadcastSvc"
        private const val CHANNEL_ID = "pixgram_live_broadcast"
        private const val NOTIFICATION_ID = 4910
        const val ACTION_START = "com.example.live.ACTION_START_SCREEN_BROADCAST"
        const val ACTION_STOP = "com.example.live.ACTION_STOP_SCREEN_BROADCAST"
        const val ACTION_TOGGLE_PAUSE = "com.example.live.ACTION_TOGGLE_PAUSE_SCREEN_BROADCAST"
        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_RESULT_DATA = "extra_result_data"
        const val EXTRA_TITLE = "extra_title"

        private val _telemetry = MutableStateFlow(ScreenBroadcastTelemetry())
        val telemetry: StateFlow<ScreenBroadcastTelemetry> = _telemetry.asStateFlow()

        fun start(context: Context, resultCode: Int, data: Intent, title: String) {
            val intent = Intent(context, ScreenBroadcastService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
                putExtra(EXTRA_TITLE, title)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun togglePause(context: Context) {
            val intent = Intent(context, ScreenBroadcastService::class.java).apply {
                action = ACTION_TOGGLE_PAUSE
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, ScreenBroadcastService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }

        fun clearError() {
            _telemetry.value = _telemetry.value.copy(errorMessage = null)
        }
    }
}
