package com.steun.data.remote

import com.steun.data.model.RandomChat
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.postgrest
import io.ktor.client.call.body
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@Serializable
data class RandomMatchResponse(
    val chatId: String,
    val matchedUserId: String,
    val matchedUsername: String,
)

class RandomChatService {
    private val db = SupabaseProvider.client.postgrest
    private val functions = SupabaseProvider.client.functions

    suspend fun findRandomMatch(): RandomMatchResponse {
        val body = buildJsonObject { }
        val response = functions.invoke("find-random-match", body)
        if (!response.status.isSuccess()) {
            val errorMsg = try {
                val json = Json.parseToJsonElement(response.bodyAsText()).jsonObject
                json["error"]?.jsonPrimitive?.content ?: "Failed to find a match"
            } catch (_: Exception) {
                "Failed to find a match"
            }
            throw IllegalStateException(errorMsg)
        }
        return response.body<RandomMatchResponse>()
    }

    suspend fun getActiveRandomChats(userId: String): List<RandomChat> {
        return db.from("random_chats")
            .select {
                filter {
                    or {
                        eq("user1_id", userId)
                        eq("user2_id", userId)
                    }
                    eq("status", "active")
                }
            }
            .decodeList<RandomChat>()
    }

    suspend fun getAllRandomChats(userId: String): List<RandomChat> {
        return db.from("random_chats")
            .select {
                filter {
                    or {
                        eq("user1_id", userId)
                        eq("user2_id", userId)
                    }
                }
            }
            .decodeList<RandomChat>()
    }

    suspend fun reopenRandomChat(chatId: String) {
        db.from("random_chats").update({
            set("status", "active")
            set("closed_at", null as String?)
        }) { filter { eq("id", chatId) } }
    }

    suspend fun closeRandomChat(chatId: String) {
        db.from("random_chats").update({
            set("status", "closed")
            set("closed_at", kotlinx.datetime.Clock.System.now().toString())
        }) { filter { eq("id", chatId) } }
    }
}
