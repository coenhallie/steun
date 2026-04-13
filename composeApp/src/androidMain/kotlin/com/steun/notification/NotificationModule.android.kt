package com.steun.notification

import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val notificationModule = module {
    single { CravingAlertNotificationManager(androidContext()) }
    single { OneSignalManager(androidContext()) }
}
