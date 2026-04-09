package com.gamblechat.data.repository

import com.gamblechat.data.model.Message
import com.gamblechat.data.remote.MessageService
import com.gamblechat.data.remote.RandomChatService
import com.gamblechat.data.remote.RandomMatchResponse
import com.gamblechat.data.remote.SosResponse
import com.gamblechat.data.remote.SosService
import kotlinx.coroutines.flow.Flow

class ChatRepository(
    private val sosService: SosService,
    private val randomChatService: RandomChatService,
    private val messageService: MessageService,
) {
    // SOS
    suspend fun sendSos(message: String, quickTag: String?): SosResponse {
        return sosService.sendSos(message, quickTag)
    }

    suspend fun closeSosSession(sessionId: String) {
        sosService.closeSosSession(sessionId)
    }

    // Random chat
    suspend fun findRandomMatch(): RandomMatchResponse {
        return randomChatService.findRandomMatch()
    }

    suspend fun closeRandomChat(chatId: String) {
        randomChatService.closeRandomChat(chatId)
    }

    // Messages
    suspend fun sendMessage(chatType: String, chatId: String, senderId: String, content: String, messageType: String = "text"): Message {
        return messageService.sendMessage(chatType, chatId, senderId, content, messageType)
    }

    suspend fun getMessages(chatType: String, chatId: String, limit: Int = 50, offset: Int = 0): List<Message> {
        return messageService.getMessages(chatType, chatId, limit, offset)
    }

    suspend fun getMessagesBefore(chatType: String, chatId: String, before: kotlinx.datetime.Instant, limit: Int = 50): List<Message> {
        return messageService.getMessagesBefore(chatType, chatId, before, limit)
    }

    suspend fun getLastMessage(chatType: String, chatId: String): Message? {
        return messageService.getLastMessage(chatType, chatId)
    }

    suspend fun getUnreadCount(chatType: String, chatId: String, userId: String): Int {
        return messageService.getUnreadCount(chatType, chatId, userId)
    }

    suspend fun subscribeToMessages(chatType: String, chatId: String): Flow<Message> {
        return messageService.subscribeToMessages(chatType, chatId)
    }

    suspend fun markAsRead(messageId: String) {
        messageService.markAsRead(messageId)
    }

    suspend fun markAsReadBatch(messageIds: List<String>) {
        messageService.markAsReadBatch(messageIds)
    }
}
