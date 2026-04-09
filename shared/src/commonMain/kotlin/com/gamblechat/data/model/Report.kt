package com.gamblechat.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Report(
    val id: String? = null,
    @SerialName("reporter_id") val reporterId: String,
    @SerialName("reported_user_id") val reportedUserId: String,
    @SerialName("chat_type") val chatType: String? = null,
    @SerialName("chat_id") val chatId: String? = null,
    val reason: String,
    val status: String = "pending",
    @SerialName("created_at") val createdAt: Instant? = null,
)
