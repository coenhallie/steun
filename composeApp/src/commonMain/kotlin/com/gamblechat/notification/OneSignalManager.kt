package com.gamblechat.notification

expect class OneSignalManager {
    fun initialize(appId: String)
    fun login(externalUserId: String)
    fun logout()
}
