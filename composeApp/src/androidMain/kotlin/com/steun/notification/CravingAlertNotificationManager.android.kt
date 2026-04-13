package com.steun.notification

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

actual class CravingAlertNotificationManager(
    private val context: Context,
) {
    companion object {
        private const val RESULT_NOTIFICATION_ID = 1002
    }

    actual fun startPersistentNotification() {
        val intent = Intent(context, CravingAlertService::class.java)
        ContextCompat.startForegroundService(context, intent)
    }

    actual fun stopPersistentNotification() {
        val intent = Intent(context, CravingAlertService::class.java)
        context.stopService(intent)
    }

    actual fun showConfirmationNotification(helperCount: Int) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification =
            NotificationCompat.Builder(context, NotificationChannels.SOS_RESULT_CHANNEL_ID)
                .setSmallIcon(com.steun.R.drawable.ic_notification)
                .setContentTitle("Craving alert sent")
                .setContentText("$helperCount supporter(s) have been notified")
                .setAutoCancel(true)
                .build()

        notificationManager.notify(RESULT_NOTIFICATION_ID, notification)
    }

    actual fun showErrorNotification(message: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification =
            NotificationCompat.Builder(context, NotificationChannels.SOS_RESULT_CHANNEL_ID)
                .setSmallIcon(com.steun.R.drawable.ic_notification)
                .setContentTitle("Failed to send alert")
                .setContentText(message)
                .setAutoCancel(true)
                .build()

        notificationManager.notify(RESULT_NOTIFICATION_ID, notification)
    }
}
