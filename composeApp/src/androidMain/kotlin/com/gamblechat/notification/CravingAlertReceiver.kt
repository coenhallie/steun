package com.gamblechat.notification

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.gamblechat.domain.usecase.SendCravingAlertUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class CravingAlertReceiver : BroadcastReceiver(), KoinComponent {

    private val sendCravingAlertUseCase: SendCravingAlertUseCase by inject()

    companion object {
        private const val RESULT_NOTIFICATION_ID = 1002
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != CravingAlertService.ACTION_SEND_CRAVING_ALERT) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                sendCravingAlertUseCase()
                    .onSuccess { response ->
                        showResultNotification(
                            context,
                            "Craving alert sent",
                            "${response.helperCount} supporter(s) have been notified",
                        )
                    }
                    .onFailure { error ->
                        showResultNotification(
                            context,
                            "Failed to send alert",
                            error.message ?: "Something went wrong. Please try again.",
                        )
                    }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun showResultNotification(context: Context, title: String, message: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification =
            NotificationCompat.Builder(context, NotificationChannels.SOS_RESULT_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(message)
                .setAutoCancel(true)
                .build()

        notificationManager.notify(RESULT_NOTIFICATION_ID, notification)
    }
}
