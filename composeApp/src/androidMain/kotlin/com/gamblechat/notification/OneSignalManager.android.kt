package com.gamblechat.notification

import android.content.Context
import com.onesignal.OneSignal

actual class OneSignalManager(private val context: Context) {
    actual fun initialize(appId: String) {
        OneSignal.initWithContext(context, appId)
    }

    actual fun login(externalUserId: String) {
        OneSignal.login(externalUserId)
    }

    actual fun logout() {
        OneSignal.logout()
    }
}
