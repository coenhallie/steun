package com.gamblechat.notification

object OneSignalBridge {
    var onInitialize: ((appId: String) -> Unit)? = null
    var onLogin: ((externalUserId: String) -> Unit)? = null
    var onLogout: (() -> Unit)? = null

    /**
     * Called from Swift when a OneSignal notification is clicked.
     * The data map should contain the notification's additional data fields.
     */
    fun handleNotificationClick(data: Map<String, Any?>) {
        SosNotificationClickHandler.handleNotificationData(data)
    }
}
