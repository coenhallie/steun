package com.gamblechat.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SosChat(
    val id: String? = null,
    @SerialName("session_id") val sessionId: String,
    @SerialName("helper_id") val helperId: String,
    val status: String = "active",
    @SerialName("created_at") val createdAt: Instant? = null,
)
