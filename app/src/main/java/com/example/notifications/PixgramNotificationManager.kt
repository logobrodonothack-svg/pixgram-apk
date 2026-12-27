package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AccountPreferencesStore
import com.example.data.local.PushNotificationSoundPreset
import java.util.concurrent.atomic.AtomicInteger

object PixgramNotificationManager {
    const val CHANNEL_ACTIVITY = "pixgram_activity"
    const val CHANNEL_CREATORS = "pixgram_creators"

    private val notificationIdSeed = AtomicInteger(1000)

    fun resolveSoundUri(
        context: Context,
        soundPreset: PushNotificationSoundPreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
    ): Uri? {
        return when (soundPreset) {
            PushNotificationSoundPreset.WE_WISH_YOU_A_MERRY_CHRISTMAS ->
                Uri.parse("android.resource://${context.packageName}/${R.raw.we_wish_you_a_merry_christmas_instrumental}")
            PushNotificationSoundPreset.SYSTEM_DEFAULT ->
                Settings.System.DEFAULT_NOTIFICATION_URI
            PushNotificationSoundPreset.SILENT -> null
        }
    }

    fun ensureChannels(context: Context) {
        val activePreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
        ensureChannelsForSound(context, activePreset)
    }

    fun ensureChannelsForSound(
        context: Context,
        soundPreset: PushNotificationSoundPreset
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                    ?: return
                val soundUri = resolveSoundUri(context, soundPreset)
                val audioAttrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val activityChannelId = AccountPreferencesStore.resolveNotificationChannelId(
                    CHANNEL_ACTIVITY,
                    soundPreset
                )
                val creatorsChannelId = AccountPreferencesStore.resolveNotificationChannelId(
                    CHANNEL_CREATORS,
                    soundPreset
                )

                val activityChannel = NotificationChannel(
                    activityChannelId,
                    "${context.getString(R.string.notification_channel_activity_name)} (${soundPreset.displayName})",
                    if (soundPreset == PushNotificationSoundPreset.SILENT) {
                        NotificationManager.IMPORTANCE_LOW
                    } else {
                        NotificationManager.IMPORTANCE_DEFAULT
                    }
                ).apply {
                    description = context.getString(R.string.notification_channel_activity_desc)
                    if (soundUri != null) {
                        setSound(soundUri, audioAttrs)
                    } else {
                        setSound(null, null)
                    }
                }

                val creatorsChannel = NotificationChannel(
                    creatorsChannelId,
                    "${context.getString(R.string.notification_channel_creators_name)} (${soundPreset.displayName})",
                    if (soundPreset == PushNotificationSoundPreset.SILENT) {
                        NotificationManager.IMPORTANCE_LOW
                    } else {
                        NotificationManager.IMPORTANCE_HIGH
                    }
                ).apply {
                    description = context.getString(R.string.notification_channel_creators_desc)
                    if (soundUri != null) {
                        setSound(soundUri, audioAttrs)
                    } else {
                        setSound(null, null)
                    }
                }

                manager.createNotificationChannel(activityChannel)
                manager.createNotificationChannel(creatorsChannel)
            }
        }
    }

    fun hasSystemNotificationPermission(context: Context): Boolean {
        return runCatching {
            val managerEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED && managerEnabled
            } else {
                managerEnabled
            }
        }.getOrDefault(false)
    }

    fun shouldShowPermissionRationale(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        val activity = context.findActivity() ?: return false
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.POST_NOTIFICATIONS
        )
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        if (context.findActivity() == null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                val fallback = Intent(Settings.ACTION_SETTINGS).apply {
                    if (context.findActivity() == null) {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(fallback)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun postNotification(
        context: Context,
        channelId: String = CHANNEL_CREATORS,
        title: String,
        body: String,
        notificationId: Int = notificationIdSeed.incrementAndGet()
    ): Boolean {
        val activePreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
        ensureChannelsForSound(context, activePreset)
        if (!hasSystemNotificationPermission(context)) {
            return false
        }

        val resolvedChannelId = AccountPreferencesStore.resolveNotificationChannelId(
            baseChannelId = channelId,
            soundPreset = activePreset
        )
        val soundUri = resolveSoundUri(context, activePreset)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, resolvedChannelId)
            .setSmallIcon(R.drawable.ic_notification_pixgram)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (activePreset == PushNotificationSoundPreset.SILENT) {
                    NotificationCompat.PRIORITY_LOW
                } else {
                    NotificationCompat.PRIORITY_HIGH
                }
            )
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .apply {
                if (soundUri != null) {
                    setSound(soundUri)
                } else {
                    setSilent(true)
                }
            }

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        }.getOrDefault(false)
    }

    fun postWelcomePushAllowedNotification(context: Context): Boolean {
        val activePreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
        return postNotification(
            context = context,
            channelId = CHANNEL_CREATORS,
            title = context.getString(R.string.push_notifications_allowed),
            body = "You'll receive Pixgram alerts for followed creators, new Shorts, likes, and comments. Sound: ${activePreset.displayName}.",
            notificationId = 100
        )
    }

    fun postTestNotification(context: Context): Boolean {
        val activePreset = AccountPreferencesStore.getSavedPushNotificationSound(context)
        return postNotification(
            context = context,
            channelId = CHANNEL_CREATORS,
            title = "Pixgram Push Notifications",
            body = "Sound: ${activePreset.displayName}"
        )
    }

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
