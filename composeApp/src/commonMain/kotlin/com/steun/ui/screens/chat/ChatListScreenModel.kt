package com.steun.ui.screens.chat

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.steun.data.model.ChatListItem
import com.steun.data.model.User
import com.steun.data.remote.HiddenChatService
import com.steun.data.remote.MessageService
import com.steun.data.remote.RandomChatService
import com.steun.data.remote.SosService
import com.steun.data.remote.UserService
import com.steun.data.repository.AuthRepository
import com.steun.ui.badge.UnreadBadgeManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatListState(
    val chats: List<ChatListItem> = emptyList(),
    val filter: String = "all",
    val isLoading: Boolean = true,
    val error: String? = null,
    val currentUserAvatarUrl: String? = null,
    val currentUserNickname: String? = null,
    val deletedChat: ChatListItem? = null,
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
    private val hiddenChatService: HiddenChatService,
    private val unreadBadgeManager: UnreadBadgeManager,
) : ScreenModel {

    private val _state = MutableStateFlow(ChatListState())
    val state: StateFlow<ChatListState> = _state.asStateFlow()
    private var reloadJob: Job? = null
    private val seenMessageIds = mutableSetOf<String>()

    init {
        loadCurrentUser()
        loadChats()
        subscribeToMessages()
    }

    private fun updateBadge() {
        unreadBadgeManager.update(_state.value.chats.sumOf { it.unreadCount })
    }

    fun markChatAsRead(chatId: String, chatType: String) {
        val current = _state.value.chats
        val updated = current.map {
            if (it.chatId == chatId && it.chatType == chatType) it.copy(unreadCount = 0) else it
        }
        _state.value = _state.value.copy(chats = updated)
        updateBadge()
    }

    private fun subscribeToMessages() {
        screenModelScope.launch {
            val userId = authRepository.awaitCurrentUserId() ?: return@launch

            messageService.subscribeToAllMessages().collect { message ->
                val currentChats = _state.value.chats
                val matchingChat = currentChats.find {
                    it.chatId == message.chatId && it.chatType == message.chatType
                }

                if (matchingChat != null) {
                    val isFromOther = message.senderId != userId
                    val msgId = message.id
                    val isNewMessage = msgId != null && seenMessageIds.add(msgId)
                    val updatedChat = matchingChat.copy(
                        lastMessage = message.content,
                        lastMessageAt = message.createdAt,
                        unreadCount = if (isFromOther && isNewMessage) matchingChat.unreadCount + 1 else matchingChat.unreadCount,
                    )
                    val updatedChats = currentChats.map {
                        if (it.chatId == matchingChat.chatId && it.chatType == matchingChat.chatType) updatedChat else it
                    }.sortedByDescending { it.lastMessageAt }

                    _state.value = _state.value.copy(chats = updatedChats)
                    updateBadge()
                } else {
                    // New chat we don't know about yet — debounce reload to avoid storm
                    reloadJob?.cancel()
                    reloadJob = screenModelScope.launch {
                        delay(500)
                        loadChats(showLoading = false)
                    }
                }
            }
        }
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

    fun loadChats(showLoading: Boolean = true) {
        if (showLoading) {
            _state.value = _state.value.copy(isLoading = true, error = null)
        }

        screenModelScope.launch {
            val userId = authRepository.awaitCurrentUserId() ?: run {
                _state.value = _state.value.copy(isLoading = false)
                return@launch
            }
            try {
                val chatItems = coroutineScope {
                    // Fetch user profile first to get account creation time
                    val userCreatedAt = userService.getProfile(userId)?.createdAt

                    // Wave 1: Fetch all chat sources in parallel (active + closed)
                    val sosSessionsDeferred = async { sosService.getAllSosSessions(userId) }
                    val helperChatsDeferred = async { sosService.getAllSosChatsForHelper(userId, createdAfter = userCreatedAt) }
                    val randomChatsDeferred = async { randomChatService.getAllRandomChats(userId) }
                    val hiddenIdsDeferred = async { hiddenChatService.getHiddenChatIds(userId) }

                    val sosSessions = sosSessionsDeferred.await()
                    val helperChats = helperChatsDeferred.await()
                    val randomChats = randomChatsDeferred.await()

                    // Wave 2: Expand SOS sessions into individual chats (parallel per session)
                    val sosChatPairs = sosSessions.mapNotNull { session ->
                        session.id?.let { sessionId ->
                            async { sosService.getSosChatsForSession(sessionId) }
                        }
                    }.awaitAll().flatten()

                    // Batch-fetch sessions for helper chats (user is helper, not sender)
                    val missingSessionIds = helperChats.map { it.sessionId }
                        .filter { sessionId -> sosSessions.none { it.id == sessionId } }
                        .distinct()
                    val fetchedSessions = missingSessionIds.map { sessionId ->
                        async { sosService.getSession(sessionId) }
                    }.awaitAll().filterNotNull()
                    val allSessions = sosSessions + fetchedSessions

                    // Collect all user IDs we need to fetch
                    val userIdsToFetch = mutableSetOf<String>()
                    sosChatPairs.forEach { userIdsToFetch.add(it.helperId) }
                    for (sosChat in helperChats) {
                        val session = allSessions.find { it.id == sosChat.sessionId }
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
                        val isClosed: Boolean,
                    )

                    val sources = mutableListOf<ChatItemSource>()

                    // SOS chats where user is sender
                    for (sosChat in sosChatPairs) {
                        val chatId = sosChat.id ?: continue
                        sources.add(ChatItemSource(chatId, "sos", sosChat.helperId, isSosSender = true, isClosed = sosChat.status == "closed"))
                    }

                    // SOS chats where user is helper
                    for (sosChat in helperChats) {
                        val chatId = sosChat.id ?: continue
                        val session = allSessions.find { it.id == sosChat.sessionId }
                        val senderId = session?.senderId ?: continue
                        sources.add(ChatItemSource(chatId, "sos", senderId, isSosSender = false, isClosed = sosChat.status == "closed"))
                    }

                    // Random chats
                    for (chat in randomChats) {
                        val chatId = chat.id ?: continue
                        val otherId = if (chat.user1Id == userId) chat.user2Id else chat.user1Id
                        sources.add(ChatItemSource(chatId, "random", otherId, isSosSender = false, isClosed = chat.status == "closed"))
                    }

                    val hiddenIds = hiddenIdsDeferred.await()
                    val visibleSources = sources.filter { (it.chatType to it.chatId) !in hiddenIds }

                    // Parallel fetch of last message + unread count for each chat
                    visibleSources.map { source ->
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
                                isClosed = source.isClosed,
                            )
                        }
                    }.awaitAll()
                }

                _state.value = _state.value.copy(
                    chats = chatItems.sortedByDescending { it.lastMessageAt },
                    isLoading = false,
                )
                updateBadge()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load chats",
                )
            }
        }
    }

    fun deleteChat(item: ChatListItem) {
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(
            chats = _state.value.chats.filter { it.chatId != item.chatId || it.chatType != item.chatType },
            deletedChat = item,
        )
        updateBadge()
        screenModelScope.launch {
            try {
                // Close the chat for both sides (other person sees "ended" state)
                when (item.chatType) {
                    "random" -> randomChatService.closeRandomChat(item.chatId)
                    "sos" -> sosService.closeSosChat(item.chatId)
                }
                // Hide from this user's list
                hiddenChatService.hideChat(userId, item.chatType, item.chatId)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    chats = (_state.value.chats + item).sortedByDescending { it.lastMessageAt },
                    deletedChat = null,
                )
            }
        }
    }

    fun undoDeleteChat() {
        val item = _state.value.deletedChat ?: return
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(
            chats = (_state.value.chats + item).sortedByDescending { it.lastMessageAt },
            deletedChat = null,
        )
        updateBadge()
        screenModelScope.launch {
            try {
                // Reopen the chat
                when (item.chatType) {
                    "random" -> randomChatService.reopenRandomChat(item.chatId)
                    "sos" -> sosService.reopenSosChat(item.chatId)
                }
                // Unhide from this user's list
                hiddenChatService.unhideChat(userId, item.chatType, item.chatId)
            } catch (_: Exception) {
                // Best effort — item is already restored in UI
            }
        }
    }

    fun clearDeletedChat() {
        _state.value = _state.value.copy(deletedChat = null)
    }
}
