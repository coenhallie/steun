package com.steun.di

import com.steun.data.remote.AvatarService
import com.steun.data.remote.HiddenChatService
import com.steun.data.remote.AuthService
import com.steun.data.remote.MessageService
import com.steun.data.remote.RandomChatService
import com.steun.data.remote.SosService
import com.steun.data.remote.UserService
import com.steun.data.repository.AuthRepository
import com.steun.data.repository.ChatRepository
import com.steun.data.repository.UserRepository
import com.steun.domain.usecase.FindRandomMatchUseCase
import com.steun.domain.usecase.SendMessageUseCase
import com.steun.domain.usecase.SendCravingAlertUseCase
import com.steun.domain.usecase.SendSosUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val sharedModule = module {
    // Services
    singleOf(::AuthService)
    singleOf(::UserService)
    singleOf(::SosService)
    singleOf(::RandomChatService)
    singleOf(::MessageService)
    singleOf(::AvatarService)
    singleOf(::HiddenChatService)

    // Repositories
    singleOf(::AuthRepository)
    singleOf(::UserRepository)
    singleOf(::ChatRepository)

    // Use cases
    singleOf(::SendSosUseCase)
    singleOf(::SendCravingAlertUseCase)
    singleOf(::FindRandomMatchUseCase)
    singleOf(::SendMessageUseCase)
}
