package com.steun.data.model

import kotlinx.datetime.Instant
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val username: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    val timezone: String = "UTC",
    @SerialName("people_helped") val peopleHelped: Int = 0,
    @SerialName("sos_sent") val sosSent: Int = 0,
    @SerialName("last_seen_at") val lastSeenAt: Instant? = null,
    @SerialName("created_at") val createdAt: Instant? = null,
    @SerialName("custom_quick_tags") val customQuickTags: List<String> = emptyList(),
    @SerialName("phone_number") val phoneNumber: String? = null,
    @SerialName("sos_default_message") val sosDefaultMessage: String? = null,
    @SerialName("sos_only") val sosOnly: Boolean = false,
)
