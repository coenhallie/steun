package com.steun.domain.usecase

import com.steun.data.remote.SosResponse
import com.steun.data.repository.AuthRepository
import com.steun.data.repository.ChatRepository

class SendSosUseCase(
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(message: String, quickTag: String?): Result<SosResponse> {
        return runCatching {
            authRepository.awaitCurrentUserId()
                ?: throw IllegalStateException("Not logged in")
            chatRepository.sendSos(message, quickTag)
        }
    }
}
