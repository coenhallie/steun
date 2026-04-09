package com.gamblechat.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context

object NotificationChannels {
    const val CRAVING_ALERT_CHANNEL_ID = "craving_alert"
    const val SOS_RESULT_CHANNEL_ID = "sos_result"
    const val SOS_INCOMING_CHANNEL_ID = "sos_incoming"

    fun createChannels(context: Context) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val cravingChannel = NotificationChannel(
            CRAVING_ALERT_CHANNEL_ID,
            "Craving Alert",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Persistent notification for quick craving alerts"
            setShowBadge(false)
        }

        val resultChannel = NotificationChannel(
            SOS_RESULT_CHANNEL_ID,
            "SOS Results",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Confirmation and error notifications for SOS alerts"
        }

        val sosIncomingChannel = NotificationChannel(
            SOS_INCOMING_CHANNEL_ID,
            "Someone Needs Help",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notifications when a community member needs support"
            enableVibration(true)
        }

        notificationManager.createNotificationChannels(
            listOf(cravingChannel, resultChannel, sosIncomingChannel),
        )
    }
}
