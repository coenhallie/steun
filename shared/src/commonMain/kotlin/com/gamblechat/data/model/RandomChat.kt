package com.gamblechat.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RandomChat(
    val id: String? = null,
    @SerialName("user1_id") val user1Id: String,
    @SerialName("user2_id") val user2Id: String,
    val status: String = "active",
    @SerialName("created_at") val createdAt: Instant? = null,
    @SerialName("closed_at") val closedAt: Instant? = null,
)
