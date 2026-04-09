package com.gamblechat.notification

import com.gamblechat.domain.usecase.SendCravingAlertUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import platform.UserNotifications.UNNotification
import platform.UserNotifications.UNNotificationResponse
import platform.UserNotifications.UNUserNotificationCenter
import platform.UserNotifications.UNUserNotificationCenterDelegateProtocol
import platform.darwin.NSObject

class CravingAlertNotificationDelegate(
    private val sendCravingAlertUseCase: SendCravingAlertUseCase,
) : NSObject(), UNUserNotificationCenterDelegateProtocol {

    private val scope = CoroutineScope(Dispatchers.Default)

    var notificationManager: CravingAlertNotificationManager? = null

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        didReceiveNotificationResponse: UNNotificationResponse,
        withCompletionHandler: () -> Unit,
    ) {
        val actionId = didReceiveNotificationResponse.actionIdentifier
        if (actionId == CravingAlertNotificationManager.ACTION_ID) {
            scope.launch {
                sendCravingAlertUseCase()
                    .onSuccess { response ->
                        notificationManager?.showConfirmationNotification(response.helperCount)
                    }
                    .onFailure { error ->
                        notificationManager?.showErrorNotification(
                            error.message ?: "Something went wrong. Please try again."
                        )
                    }
            }
        }
        withCompletionHandler()
    }

    override fun userNotificationCenter(
        center: UNUserNotificationCenter,
        willPresentNotification: UNNotification,
        withCompletionHandler: (platform.UserNotifications.UNNotificationPresentationOptions) -> Unit,
    ) {
        withCompletionHandler(
            platform.UserNotifications.UNNotificationPresentationOptionBanner or
                platform.UserNotifications.UNNotificationPresentationOptionSound
        )
    }
}
