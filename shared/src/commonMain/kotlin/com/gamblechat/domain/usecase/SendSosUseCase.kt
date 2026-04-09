package com.gamblechat.domain.usecase

import com.gamblechat.data.remote.SosResponse
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository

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
