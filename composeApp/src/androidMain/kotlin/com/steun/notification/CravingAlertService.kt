package com.steun.notification

import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.steun.MainActivity

class CravingAlertService : Service() {

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_SEND_CRAVING_ALERT = "com.steun.ACTION_SEND_CRAVING_ALERT"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, buildNotification())
        return START_STICKY
    }

    private fun buildNotification() : android.app.Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent, PendingIntent.FLAG_IMMUTABLE,
        )

        val sendAlertIntent = Intent(this, CravingAlertReceiver::class.java).apply {
            action = ACTION_SEND_CRAVING_ALERT
        }
        val sendAlertPendingIntent = PendingIntent.getBroadcast(
            this, 0, sendAlertIntent, PendingIntent.FLAG_IMMUTABLE,
        )

        return NotificationCompat.Builder(this, NotificationChannels.CRAVING_ALERT_CHANNEL_ID)
            .setSmallIcon(com.steun.R.drawable.ic_notification)
            .setContentTitle("Steun")
            .setContentText("Tap the button below if you're having a craving")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppPendingIntent)
            .addAction(
                android.R.drawable.ic_menu_send,
                "Send Craving Alert",
                sendAlertPendingIntent,
            )
            .build()
    }
}
