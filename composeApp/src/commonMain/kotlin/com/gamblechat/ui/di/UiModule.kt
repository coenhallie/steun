package com.gamblechat.ui.di

import com.gamblechat.di.sharedModule
import com.gamblechat.notification.notificationModule
import com.gamblechat.ui.screens.chat.ChatListScreenModel
import com.gamblechat.ui.screens.chat.ChatScreenModel
import com.gamblechat.ui.screens.home.HomeScreenModel
import com.gamblechat.ui.screens.profile.ProfileScreenModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val uiModule = module {
    includes(sharedModule)
    includes(notificationModule)

    factoryOf(::HomeScreenModel)
    factoryOf(::ChatListScreenModel)
    factoryOf(::ChatScreenModel)
    factoryOf(::ProfileScreenModel)
}
