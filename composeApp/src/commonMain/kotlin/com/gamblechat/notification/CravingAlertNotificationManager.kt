package com.gamblechat.notification

expect class CravingAlertNotificationManager {
    fun startPersistentNotification()
    fun stopPersistentNotification()
    fun showConfirmationNotification(helperCount: Int)
    fun showErrorNotification(message: String)
}
