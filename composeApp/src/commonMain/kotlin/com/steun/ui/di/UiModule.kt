package com.steun.ui.di

import com.steun.di.sharedModule
import com.steun.notification.notificationModule
import com.steun.ui.badge.UnreadBadgeManager
import com.steun.ui.screens.chat.ChatListScreenModel
import com.steun.ui.screens.chat.ChatScreenModel
import com.steun.ui.screens.home.HomeScreenModel
import com.steun.ui.screens.profile.ProfileScreenModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val uiModule = module {
    includes(sharedModule)
    includes(notificationModule)

    singleOf(::UnreadBadgeManager)
    factoryOf(::HomeScreenModel)
    singleOf(::ChatListScreenModel)
    factoryOf(::ChatScreenModel)
    factoryOf(::ProfileScreenModel)
}
