package com.steun.data.remote

import com.steun.data.model.SosChat
import com.steun.data.model.SosSession
import io.github.jan.supabase.functions.functions
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.datetime.Instant
import io.ktor.client.call.body
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

@Serializable
data class SosResponse(
    val sessionId: String,
    val chatIds: List<String>,
    val helperCount: Int,
)

class SosService {
    private val db = SupabaseProvider.client.postgrest
    private val functions = SupabaseProvider.client.functions

    suspend fun sendSos(message: String, quickTag: String?): SosResponse {
        val body = buildJsonObject {
            put("message", message)
            quickTag?.let { put("quick_tag", it) }
        }
        val response = functions.invoke("send-sos", body)
        if (!response.status.isSuccess()) {
            val errorMsg = try {
                val json = Json.parseToJsonElement(response.bodyAsText()).jsonObject
                json["error"]?.jsonPrimitive?.content ?: "Failed to send SOS"
            } catch (_: Exception) {
                "Failed to send SOS"
            }
            throw IllegalStateException(errorMsg)
        }
        return response.body<SosResponse>()
    }

    suspend fun getSession(sessionId: String): SosSession? {
        return db.from("sos_sessions")
            .select { filter { eq("id", sessionId) } }
            .decodeSingleOrNull<SosSession>()
    }

    suspend fun getActiveSosSessions(userId: String): List<SosSession> {
        return db.from("sos_sessions")
            .select {
                filter {
                    eq("sender_id", userId)
                    eq("status", "active")
                }
            }
            .decodeList<SosSession>()
    }

    suspend fun getSosChatsForHelper(helperId: String): List<SosChat> {
        return db.from("sos_chats")
            .select {
                filter {
                    eq("helper_id", helperId)
                    eq("status", "active")
                }
            }
            .decodeList<SosChat>()
    }

    suspend fun getSosChatsForSession(sessionId: String): List<SosChat> {
        return db.from("sos_chats")
            .select { filter { eq("session_id", sessionId) } }
            .decodeList<SosChat>()
    }

    suspend fun getAllSosSessions(userId: String): List<SosSession> {
        return db.from("sos_sessions")
            .select {
                filter {
                    eq("sender_id", userId)
                }
            }
            .decodeList<SosSession>()
    }

    suspend fun getAllSosChatsForHelper(helperId: String, createdAfter: Instant? = null): List<SosChat> {
        return db.from("sos_chats")
            .select {
                filter {
                    eq("helper_id", helperId)
                    if (createdAfter != null) {
                        gte("created_at", createdAfter.toString())
                    }
                }
            }
            .decodeList<SosChat>()
    }

    suspend fun reopenSosChat(chatId: String) {
        db.from("sos_chats").update({
            set("status", "active")
        }) { filter { eq("id", chatId) } }
    }

    suspend fun closeSosChat(chatId: String) {
        db.from("sos_chats").update({
            set("status", "closed")
        }) { filter { eq("id", chatId) } }
    }

    suspend fun closeSosSession(sessionId: String) {
        db.from("sos_sessions").update({
            set("status", "closed")
            set("closed_at", kotlinx.datetime.Clock.System.now().toString())
        }) { filter { eq("id", sessionId) } }
    }
}
