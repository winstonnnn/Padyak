package com.padyak.core.data.crash

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.padyak.core.data.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Loud "Are you okay?" notification. Tapping it opens the app, which shows the SOS screen.
 * On the lock screen it tries to open the app directly (full-screen intent).
 */
@Singleton
class CrashNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun showCountdown(secondsLeft: Int) {
        createChannel()
        val openApp = openAppIntent()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_ride)
            .setContentTitle("Crash detected. Are you okay?")
            .setContentText("Alerting your emergency contacts in $secondsLeft seconds. Tap to cancel.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openApp)
            .setFullScreenIntent(openApp, true)
            .setOnlyAlertOnce(true) // ring once, then update the text silently
            .setOngoing(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun showSent(contactCount: Int) {
        createChannel()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_ride)
            .setContentTitle("SOS sent")
            .setContentText("Your location was texted to $contactCount emergency contacts.")
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .build()
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    fun cancel() = notificationManager.cancel(NOTIFICATION_ID)

    private fun openAppIntent(): PendingIntent? {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return PendingIntent.getActivity(context, 1, launchIntent, PendingIntent.FLAG_IMMUTABLE)
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL_ID, "Crash alerts", NotificationManager.IMPORTANCE_HIGH)
        notificationManager.createNotificationChannel(channel)
    }

    private companion object {
        const val CHANNEL_ID = "crash_alerts"
        const val NOTIFICATION_ID = 2001
    }
}
