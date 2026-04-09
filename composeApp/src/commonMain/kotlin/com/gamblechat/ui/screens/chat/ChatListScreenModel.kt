package com.gamblechat.ui.screens.chat

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.gamblechat.data.model.ChatListItem
import com.gamblechat.data.model.User
import com.gamblechat.data.remote.MessageService
import com.gamblechat.data.remote.RandomChatService
import com.gamblechat.data.remote.SosService
import com.gamblechat.data.remote.UserService
import com.gamblechat.data.repository.AuthRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatListState(
    val chats: List<ChatListItem> = emptyList(),
    val filter: String = "all",
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentUserAvatarUrl: String? = null,
    val currentUserNickname: String? = null,
) {
    val filteredChats: List<ChatListItem>
        get() = when (filter) {
            "sos" -> chats.filter { it.chatType == "sos" }
            "random" -> chats.filter { it.chatType == "random" }
            else -> chats
        }
}

class ChatListScreenModel(
    private val authRepository: AuthRepository,
    private val sosService: SosService,
    private val randomChatService: RandomChatService,
    private val messageService: MessageService,
    private val userService: UserService,
) : ScreenModel {

    private val _state = MutableStateFlow(ChatListState())
    val state: StateFlow<ChatListState> = _state.asStateFlow()

    init {
        loadCurrentUser()
        loadChats()
    }

    private fun loadCurrentUser() {
        screenModelScope.launch {
            val userId = authRepository.awaitCurrentUserId() ?: return@launch
            val profile = userService.getProfile(userId)
            _state.value = _state.value.copy(
                currentUserAvatarUrl = profile?.avatarUrl,
                currentUserNickname = profile?.username,
            )
        }
    }

    fun setFilter(filter: String) {
        _state.value = _state.value.copy(filter = filter)
    }

    fun loadChats() {
        val userId = authRepository.getCurrentUserId() ?: return

        _state.value = _state.value.copy(isLoading = true, error = null)

        screenModelScope.launch {
            try {
                val chatItems = coroutineScope {
                    // Wave 1: Fetch all chat sources in parallel
                    val sosSessionsDeferred = async { sosService.getActiveSosSessions(userId) }
                    val helperChatsDeferred = async { sosService.getSosChatsForHelper(userId) }
                    val randomChatsDeferred = async { randomChatService.getActiveRandomChats(userId) }

                    val sosSessions = sosSessionsDeferred.await()
                    val helperChats = helperChatsDeferred.await()
                    val randomChats = randomChatsDeferred.await()

                    // Wave 2: Expand SOS sessions into individual chats (parallel per session)
                    val sosChatPairs = sosSessions.mapNotNull { session ->
                        session.id?.let { sessionId ->
                            async { sosService.getSosChatsForSession(sessionId) }
                        }
                    }.awaitAll().flatten()

                    // Collect all user IDs we need to fetch
                    val userIdsToFetch = mutableSetOf<String>()
                    sosChatPairs.forEach { userIdsToFetch.add(it.helperId) }
                    for (sosChat in helperChats) {
                        val session = sosSessions.find { it.id == sosChat.sessionId }
                            ?: sosService.getSession(sosChat.sessionId)
                        session?.let { userIdsToFetch.add(it.senderId) }
                    }
                    randomChats.forEach { chat ->
                        val otherId = if (chat.user1Id == userId) chat.user2Id else chat.user1Id
                        userIdsToFetch.add(otherId)
                    }

                    // Wave 3: Batch-fetch all user profiles in parallel
                    val profileMap: Map<String, User?> = userIdsToFetch.map { uid ->
                        async { uid to userService.getProfile(uid) }
                    }.awaitAll().toMap()

                    // Wave 4: Build chat items — fetch last message + unread count per chat in parallel
                    data class ChatItemSource(
                        val chatId: String,
                        val chatType: String,
                        val otherUserId: String,
                        val isSosSender: Boolean,
                    )

                    val sources = mutableListOf<ChatItemSource>()

                    // SOS chats where user is sender
                    for (sosChat in sosChatPairs) {
                        val chatId = sosChat.id ?: continue
                        sources.add(ChatItemSource(chatId, "sos", sosChat.helperId, isSosSender = true))
                    }

                    // SOS chats where user is helper
                    for (sosChat in helperChats) {
                        val chatId = sosChat.id ?: continue
                        val session = sosSessions.find { it.id == sosChat.sessionId }
                            ?: sosService.getSession(sosChat.sessionId)
                        val senderId = session?.senderId ?: continue
                        sources.add(ChatItemSource(chatId, "sos", senderId, isSosSender = false))
                    }

                    // Random chats
                    for (chat in randomChats) {
                        val chatId = chat.id ?: continue
                        val otherId = if (chat.user1Id == userId) chat.user2Id else chat.user1Id
                        sources.add(ChatItemSource(chatId, "random", otherId, isSosSender = false))
                    }

                    // Parallel fetch of last message + unread count for each chat
                    sources.map { source ->
                        async {
                            val lastMsg = messageService.getLastMessage(source.chatType, source.chatId)
                            val unread = messageService.getUnreadCount(source.chatType, source.chatId, userId)
                            val other = profileMap[source.otherUserId]
                            ChatListItem(
                                chatId = source.chatId,
                                chatType = source.chatType,
                                otherUsername = other?.username ?: if (source.chatType == "sos") "Helper" else "Anonymous",
                                otherAvatarUrl = other?.avatarUrl,
                                lastMessage = lastMsg?.content,
                                lastMessageAt = lastMsg?.createdAt,
                                unreadCount = unread,
                                isSosSender = source.isSosSender,
                            )
                        }
                    }.awaitAll()
                }

                _state.value = _state.value.copy(
                    chats = chatItems.sortedByDescending { it.lastMessageAt },
                    isLoading = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load chats",
                )
            }
        }
    }
}
