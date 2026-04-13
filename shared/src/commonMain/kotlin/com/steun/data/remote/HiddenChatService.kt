package com.steun.data.remote

import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class HiddenChatService {
    private val db = SupabaseProvider.client.postgrest

    suspend fun hideChat(userId: String, chatType: String, chatId: String) {
        db.from("hidden_chats").upsert(buildJsonObject {
            put("user_id", userId)
            put("chat_type", chatType)
            put("chat_id", chatId)
        })
    }

    suspend fun unhideChat(userId: String, chatType: String, chatId: String) {
        db.from("hidden_chats").delete {
            filter {
                eq("user_id", userId)
                eq("chat_type", chatType)
                eq("chat_id", chatId)
            }
        }
    }

    suspend fun getHiddenChatIds(userId: String): Set<Pair<String, String>> {
        @Serializable
        data class HiddenChat(
            @SerialName("chat_type") val chatType: String,
            @SerialName("chat_id") val chatId: String,
        )

        return db.from("hidden_chats")
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeList<HiddenChat>()
            .map { it.chatType to it.chatId }
            .toSet()
    }
}
