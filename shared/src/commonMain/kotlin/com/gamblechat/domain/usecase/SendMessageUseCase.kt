package com.gamblechat.domain.usecase

import com.gamblechat.data.model.Message
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository

class SendMessageUseCase(
    private val chatRepository: ChatRepository,
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(chatType: String, chatId: String, content: String): Result<Message> {
        return runCatching {
            val userId = authRepository.getCurrentUserId()
                ?: throw IllegalStateException("Not logged in")
            chatRepository.sendMessage(chatType, chatId, userId, content)
        }
    }
}
