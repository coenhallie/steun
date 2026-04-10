package com.gamblechat.ui.screens.chat

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.gamblechat.data.model.Message
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.ChatRepository
import com.gamblechat.data.repository.UserRepository
import com.gamblechat.domain.usecase.SendMessageUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

data class ChatState(
    val messages: List<Message> = emptyList(),
    val currentUserId: String = "",
    val userPhoneNumber: String? = null,
    val customQuickTags: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isSending: Boolean = false,
    val hasMoreMessages: Boolean = true,
    val error: String? = null,
)

class ChatScreenModel(
    private val chatRepository: ChatRepository,
    private val sendMessageUseCase: SendMessageUseCase,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ScreenModel {

    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    companion object {
        private const val PAGE_SIZE = 50
    }

    fun initialize(chatType: String, chatId: String) {
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(currentUserId = userId, isLoading = true)

        // Signal that history has been loaded so realtime can safely append
        val historyLoaded = CompletableDeferred<Unit>()

        // Load user profile (phone number + custom quick tags)
        screenModelScope.launch {
            try {
                val profile = userRepository.getProfile(userId)
                _state.value = _state.value.copy(
                    userPhoneNumber = profile?.phoneNumber,
                    customQuickTags = profile?.customQuickTags ?: emptyList(),
                )
            } catch (_: Exception) {}
        }

        // Load message history
        screenModelScope.launch {
            try {
                val messages = chatRepository.getMessages(chatType, chatId)
                _state.value = _state.value.copy(
                    messages = messages,
                    isLoading = false,
                    hasMoreMessages = messages.size >= PAGE_SIZE,
                )
                historyLoaded.complete(Unit)

                // Batch mark unread messages as read
                val unreadIds = messages
                    .filter { it.readAt == null && it.senderId != userId }
                    .mapNotNull { it.id }
                if (unreadIds.isNotEmpty()) {
                    chatRepository.markAsReadBatch(unreadIds)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load messages",
                )
                historyLoaded.complete(Unit)
            }
        }

        // Subscribe to realtime messages — waits for history to load before processing
        screenModelScope.launch {
            try {
                historyLoaded.await()
                chatRepository.subscribeToMessages(chatType, chatId).collect { newMessage ->
                    val current = _state.value.messages
                    if (current.none { it.id == newMessage.id }) {
                        _state.value = _state.value.copy(messages = current + newMessage)
                        if (newMessage.senderId != userId) {
                            newMessage.id?.let { chatRepository.markAsRead(it) }
                        }
                    }
                }
            } catch (_: Exception) {
                // Subscription error — messages will still load on re-entry
            }
        }
    }

    fun loadOlderMessages(chatType: String, chatId: String) {
        if (_state.value.isLoadingMore || !_state.value.hasMoreMessages) return

        // Find the oldest server-confirmed message (skip optimistic messages with no createdAt)
        val oldestTimestamp = _state.value.messages
            .firstOrNull { it.createdAt != null }
            ?.createdAt ?: return

        _state.value = _state.value.copy(isLoadingMore = true)

        screenModelScope.launch {
            try {
                val older = chatRepository.getMessagesBefore(chatType, chatId, oldestTimestamp, PAGE_SIZE)
                _state.value = _state.value.copy(
                    messages = older + _state.value.messages,
                    isLoadingMore = false,
                    hasMoreMessages = older.size >= PAGE_SIZE,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoadingMore = false,
                    error = e.message ?: "Failed to load older messages",
                )
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun sharePhoneNumber(chatType: String, chatId: String) {
        val phone = _state.value.userPhoneNumber ?: return
        val localId = Uuid.random().toString()

        val optimistic = Message(
            chatType = chatType,
            chatId = chatId,
            senderId = _state.value.currentUserId,
            content = phone,
            messageType = "phone_contact",
            localId = localId,
        )
        _state.value = _state.value.copy(messages = _state.value.messages + optimistic)

        screenModelScope.launch {
            try {
                val sent = chatRepository.sendMessage(chatType, chatId, _state.value.currentUserId, phone, "phone_contact")
                val updated = _state.value.messages.toMutableList()
                val idx = updated.indexOfLast { it.localId == localId }
                if (idx >= 0) updated[idx] = sent
                _state.value = _state.value.copy(messages = updated)
            } catch (e: Exception) {
                val updated = _state.value.messages.filterNot { it.localId == localId }
                _state.value = _state.value.copy(
                    messages = updated,
                    error = e.message ?: "Failed to share phone number",
                )
            }
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    fun sendMessage(chatType: String, chatId: String, content: String) {
        _state.value = _state.value.copy(isSending = true)

        val localId = Uuid.random().toString()

        // Optimistic add
        val optimistic = Message(
            chatType = chatType,
            chatId = chatId,
            senderId = _state.value.currentUserId,
            content = content,
            localId = localId,
        )
        _state.value = _state.value.copy(
            messages = _state.value.messages + optimistic,
        )

        screenModelScope.launch {
            sendMessageUseCase(chatType, chatId, content)
                .onSuccess { sent ->
                    // Replace optimistic message with server response
                    val updated = _state.value.messages.toMutableList()
                    val idx = updated.indexOfLast { it.localId == localId }
                    if (idx >= 0) updated[idx] = sent
                    _state.value = _state.value.copy(messages = updated, isSending = false)
                }
                .onFailure { e ->
                    // Remove optimistic message on failure
                    val updated = _state.value.messages.filterNot { it.localId == localId }
                    _state.value = _state.value.copy(
                        messages = updated,
                        isSending = false,
                        error = e.message ?: "Failed to send message",
                    )
                }
        }
    }
}
