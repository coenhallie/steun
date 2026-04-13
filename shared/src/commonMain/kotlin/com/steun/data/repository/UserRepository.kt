package com.steun.data.repository

import com.steun.data.model.AvailabilitySchedule
import com.steun.data.model.User
import com.steun.data.remote.AvatarService
import com.steun.data.remote.UserService

class UserRepository(
    private val userService: UserService,
    private val avatarService: AvatarService,
) {
    suspend fun getProfile(userId: String): User? {
        return userService.getProfile(userId)
    }

    suspend fun updateProfile(userId: String, username: String?, avatarUrl: String?, timezone: String?) {
        userService.updateProfile(userId, username, avatarUrl, timezone)
    }

    suspend fun updateLastSeen(userId: String) {
        userService.updateLastSeen(userId)
    }

    suspend fun getAvailabilitySchedule(userId: String): List<AvailabilitySchedule> {
        return userService.getAvailabilitySchedule(userId)
    }

    suspend fun setAvailabilitySchedule(userId: String, schedules: List<AvailabilitySchedule>) {
        userService.setAvailabilitySchedule(userId, schedules)
    }

    suspend fun updateCustomQuickTags(userId: String, tags: List<String>) {
        userService.updateCustomQuickTags(userId, tags)
    }

    suspend fun updatePhoneNumber(userId: String, phoneNumber: String?) {
        userService.updatePhoneNumber(userId, phoneNumber)
    }

    suspend fun updateSosDefaultMessage(userId: String, message: String?) {
        userService.updateSosDefaultMessage(userId, message)
    }

    suspend fun updateSosOnly(userId: String, sosOnly: Boolean) {
        userService.updateSosOnly(userId, sosOnly)
    }

    suspend fun uploadAvatar(userId: String, imageBytes: ByteArray): String {
        val url = avatarService.uploadAvatar(userId, imageBytes)
        userService.updateProfile(userId, username = null, avatarUrl = url, timezone = null)
        return url
    }

}
