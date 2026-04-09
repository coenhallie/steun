package com.gamblechat.notification

import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual val notificationModule = module {
    singleOf(::CravingAlertNotificationDelegate)
    single {
        CravingAlertNotificationManager(get<CravingAlertNotificationDelegate>()).also { manager ->
            get<CravingAlertNotificationDelegate>().notificationManager = manager
        }
    }
    single { OneSignalManager() }
}
