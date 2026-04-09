package com.gamblechat

import android.app.Application
import com.gamblechat.notification.NotificationChannels
import com.gamblechat.notification.SosNotificationClickHandler
import com.gamblechat.ui.di.uiModule
import com.onesignal.OneSignal
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GambleChatApplication : Application() {

    companion object {
        const val ONESIGNAL_APP_ID = "16c366eb-9286-4b10-99fe-79c88252476a"
    }

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@GambleChatApplication)
            modules(uiModule)
        }

        NotificationChannels.createChannels(this)

        // Initialize OneSignal
        OneSignal.initWithContext(this, ONESIGNAL_APP_ID)
        OneSignal.Notifications.addClickListener(SosNotificationClickHandler())
    }
}
