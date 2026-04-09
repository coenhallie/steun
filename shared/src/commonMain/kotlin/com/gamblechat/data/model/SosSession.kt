package com.gamblechat.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SosSession(
    val id: String? = null,
    @SerialName("sender_id") val senderId: String,
    val message: String,
    @SerialName("quick_tag") val quickTag: String? = null,
    val status: String = "active",
    @SerialName("created_at") val createdAt: Instant? = null,
    @SerialName("closed_at") val closedAt: Instant? = null,
)
