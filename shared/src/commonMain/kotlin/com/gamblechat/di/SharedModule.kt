package com.gamblechat.di

import com.gamblechat.data.remote.AvatarService
import com.gamblechat.data.remote.AuthService
import com.gamblechat.data.remote.MessageService
import com.gamblechat.data.remote.RandomChatService
import com.gamblechat.data.remote.SosService
import com.gamblechat.data.remote.UserService
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository
import com.gamblechat.data.repository.UserRepository
import com.gamblechat.domain.usecase.FindRandomMatchUseCase
import com.gamblechat.domain.usecase.SendMessageUseCase
import com.gamblechat.domain.usecase.SendCravingAlertUseCase
import com.gamblechat.domain.usecase.SendSosUseCase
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
