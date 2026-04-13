package com.steun.notification

expect class OneSignalManager {
    fun initialize(appId: String)
    fun login(externalUserId: String)
    fun logout()
}
