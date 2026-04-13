package com.steun.data.model

import kotlinx.datetime.Instant

data class ChatListItem(
    val chatId: String,
    val chatType: String, // "sos" or "random"
    val otherUsername: String,
    val otherAvatarUrl: String?,
    val lastMessage: String?,
    val lastMessageAt: Instant?,
    val unreadCount: Int = 0,
    val isSosSender: Boolean = false,
    val isClosed: Boolean = false,
)
