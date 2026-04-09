package com.gamblechat.notification

actual class OneSignalManager {
    actual fun initialize(appId: String) {
        OneSignalBridge.onInitialize?.invoke(appId)
    }

    actual fun login(externalUserId: String) {
        OneSignalBridge.onLogin?.invoke(externalUserId)
    }

    actual fun logout() {
        OneSignalBridge.onLogout?.invoke()
    }
}
