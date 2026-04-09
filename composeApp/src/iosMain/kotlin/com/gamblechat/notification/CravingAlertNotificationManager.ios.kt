package com.gamblechat.notification

import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionBadge
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationAction
import platform.UserNotifications.UNNotificationActionOptionForeground
import platform.UserNotifications.UNNotificationCategory
import platform.UserNotifications.UNNotificationCategoryOptionNone
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

actual class CravingAlertNotificationManager(
    private val delegate: CravingAlertNotificationDelegate,
) {
    companion object {
        const val CATEGORY_ID = "CRAVING_ALERT"
        const val ACTION_ID = "SEND_CRAVING_ALERT"
        const val PERSISTENT_REQUEST_ID = "craving_alert_persistent"
        const val RESULT_REQUEST_ID = "craving_alert_result"
    }

    private val center = UNUserNotificationCenter.currentNotificationCenter()

    private fun registerCategory() {
        val action = UNNotificationAction.actionWithIdentifier(
            identifier = ACTION_ID,
            title = "Send Craving Alert",
            options = UNNotificationActionOptionForeground,
        )
        val category = UNNotificationCategory.categoryWithIdentifier(
            identifier = CATEGORY_ID,
            actions = listOf(action),
            intentIdentifiers = emptyList<String>(),
            options = UNNotificationCategoryOptionNone,
        )
        center.setNotificationCategories(setOf(category))
        center.delegate = delegate
    }

    actual fun startPersistentNotification() {
        center.requestAuthorizationWithOptions(
            UNAuthorizationOptionAlert or UNAuthorizationOptionSound or UNAuthorizationOptionBadge,
        ) { granted, _ ->
            if (granted) {
                registerCategory()
                postNotification()
            }
        }
    }

    actual fun stopPersistentNotification() {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(PERSISTENT_REQUEST_ID))
        center.removeDeliveredNotificationsWithIdentifiers(listOf(PERSISTENT_REQUEST_ID))
    }

    actual fun showConfirmationNotification(helperCount: Int) {
        val content = UNMutableNotificationContent().apply {
            setTitle("Craving alert sent")
            setBody("$helperCount supporter(s) have been notified")
            setSound(platform.UserNotifications.UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = RESULT_REQUEST_ID,
            content = content,
            trigger = null,
        )
        center.addNotificationRequest(request, withCompletionHandler = null)
    }

    actual fun showErrorNotification(message: String) {
        val content = UNMutableNotificationContent().apply {
            setTitle("Failed to send alert")
            setBody(message)
            setSound(platform.UserNotifications.UNNotificationSound.defaultSound)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = RESULT_REQUEST_ID,
            content = content,
            trigger = null,
        )
        center.addNotificationRequest(request, withCompletionHandler = null)
    }

    private fun postNotification() {
        val content = UNMutableNotificationContent().apply {
            setTitle("GambleChat")
            setBody("Tap the button below if you're having a craving")
            setCategoryIdentifier(CATEGORY_ID)
        }
        val request = UNNotificationRequest.requestWithIdentifier(
            identifier = PERSISTENT_REQUEST_ID,
            content = content,
            trigger = null,
        )
        center.addNotificationRequest(request, withCompletionHandler = null)
    }
}
