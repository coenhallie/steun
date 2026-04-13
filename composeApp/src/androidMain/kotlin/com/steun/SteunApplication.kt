package com.steun

import android.app.Application
import com.steun.notification.NotificationChannels
import com.steun.notification.SosNotificationClickHandler
import com.steun.ui.di.uiModule
import com.onesignal.OneSignal
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class SteunApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@SteunApplication)
            modules(uiModule)
        }

        NotificationChannels.createChannels(this)

        // Initialize OneSignal
        OneSignal.initWithContext(this, BuildConfig.ONESIGNAL_APP_ID)
        OneSignal.Notifications.addClickListener(SosNotificationClickHandler())
    }
}
