package com.gamblechat.domain.usecase

import com.gamblechat.data.remote.RandomMatchResponse
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository

class FindRandomMatchUseCase(
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(): Result<RandomMatchResponse> {
        return runCatching {
            val userId = authRepository.getCurrentUserId()
                ?: throw IllegalStateException("Not logged in")
            chatRepository.findRandomMatch()
        }
    }
}
