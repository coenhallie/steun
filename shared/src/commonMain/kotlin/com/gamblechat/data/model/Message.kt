package com.gamblechat.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String? = null,
    @SerialName("chat_type") val chatType: String, // "sos" or "random"
    @SerialName("chat_id") val chatId: String,
    @SerialName("sender_id") val senderId: String,
    val content: String,
    @SerialName("message_type") val messageType: String = "text", // "text" or "phone_contact"
    @SerialName("read_at") val readAt: Instant? = null,
    @SerialName("created_at") val createdAt: Instant? = null,
    @kotlinx.serialization.Transient val localId: String? = null,
)
