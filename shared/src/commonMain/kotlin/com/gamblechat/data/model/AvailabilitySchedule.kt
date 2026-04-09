package com.gamblechat.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AvailabilitySchedule(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("day_of_week") val dayOfWeek: Int, // 0 = Sunday, 6 = Saturday
    @SerialName("start_time") val startTime: String, // "HH:mm:ss"
    @SerialName("end_time") val endTime: String, // "HH:mm:ss"
)
