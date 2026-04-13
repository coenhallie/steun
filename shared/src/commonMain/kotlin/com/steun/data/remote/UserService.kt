package com.steun.data.remote

import com.steun.data.model.AvailabilitySchedule
import com.steun.data.model.User
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.datetime.Clock
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.add

class UserService {
    private val db = SupabaseProvider.client.postgrest

    suspend fun createProfile(userId: String, username: String, timezone: String): User {
        val user = User(
            id = userId,
            username = username,
            timezone = timezone,
        )
        db.from("users").insert(user)
        return user
    }

    suspend fun getProfile(userId: String): User? {
        return db.from("users")
            .select { filter { eq("id", userId) } }
            .decodeSingleOrNull<User>()
    }

    suspend fun updateLastSeen(userId: String) {
        db.from("users").update({
            set("last_seen_at", Clock.System.now().toString())
        }) { filter { eq("id", userId) } }
    }

    suspend fun updateProfile(userId: String, username: String?, avatarUrl: String?, timezone: String?) {
        db.from("users").update({
            username?.let { set("username", it) }
            avatarUrl?.let { set("avatar_url", it) }
            timezone?.let { set("timezone", it) }
        }) { filter { eq("id", userId) } }
    }

    suspend fun getAvailabilitySchedule(userId: String): List<AvailabilitySchedule> {
        return db.from("availability_schedules")
            .select { filter { eq("user_id", userId) } }
            .decodeList<AvailabilitySchedule>()
    }

    suspend fun setAvailabilitySchedule(userId: String, schedules: List<AvailabilitySchedule>) {
        // Delete existing and insert new
        db.from("availability_schedules")
            .delete { filter { eq("user_id", userId) } }
        if (schedules.isNotEmpty()) {
            db.from("availability_schedules").insert(schedules)
        }
    }


    suspend fun updateCustomQuickTags(userId: String, tags: List<String>) {
        db.from("users").update(buildJsonObject {
            putJsonArray("custom_quick_tags") { tags.forEach { add(it) } }
        }) { filter { eq("id", userId) } }
    }

    suspend fun updatePhoneNumber(userId: String, phoneNumber: String?) {
        db.from("users").update({
            set("phone_number", phoneNumber)
        }) { filter { eq("id", userId) } }
    }

    suspend fun updateSosDefaultMessage(userId: String, message: String?) {
        db.from("users").update({
            set("sos_default_message", message)
        }) { filter { eq("id", userId) } }
    }

    suspend fun updateSosOnly(userId: String, sosOnly: Boolean) {
        db.from("users").update({
            set("sos_only", sosOnly)
        }) { filter { eq("id", userId) } }
    }

}
