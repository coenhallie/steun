package com.gamblechat.data.remote

import com.gamblechat.data.model.Message
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.functions.functions

class MessageService {
    private val db = SupabaseProvider.client.postgrest
    private val realtime = SupabaseProvider.client.realtime
    private val functions = SupabaseProvider.client.functions

    private val realtimeJson = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    suspend fun sendMessage(chatType: String, chatId: String, senderId: String, content: String, messageType: String = "text"): Message {
        val message = Message(
            chatType = chatType,
            chatId = chatId,
            senderId = senderId,
            content = content,
            messageType = messageType,
        )
        val sent = db.from("messages")
            .insert(message) { select() }
            .decodeSingle<Message>()

        // Fire-and-forget push notification to recipient
        CoroutineScope(Dispatchers.Default).launch {
            try {
                functions.invoke("notify-message", buildJsonObject {
                    put("chat_type", chatType)
                    put("chat_id", chatId)
                    put("message_content", content)
                })
            } catch (_: Exception) {
                // Push notification is best-effort — don't fail the message send
            }
        }

        return sent
    }

    suspend fun getMessages(chatType: String, chatId: String, limit: Int = 50, offset: Int = 0): List<Message> {
        return db.from("messages")
            .select {
                filter {
                    eq("chat_type", chatType)
                    eq("chat_id", chatId)
                }
                order("created_at", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                range(offset.toLong(), (offset + limit - 1).toLong())
            }
            .decodeList<Message>()
    }

    suspend fun getMessagesBefore(chatType: String, chatId: String, before: kotlinx.datetime.Instant, limit: Int = 50): List<Message> {
        return db.from("messages")
            .select {
                filter {
                    eq("chat_type", chatType)
                    eq("chat_id", chatId)
                    lt("created_at", before.toString())
                }
                order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                limit(limit.toLong())
            }
            .decodeList<Message>()
            .reversed()
    }

    suspend fun getLastMessage(chatType: String, chatId: String): Message? {
        return db.from("messages")
            .select {
                filter {
                    eq("chat_type", chatType)
                    eq("chat_id", chatId)
                }
                order("created_at", io.github.jan.supabase.postgrest.query.Order.DESCENDING)
                limit(1)
            }
            .decodeSingleOrNull<Message>()
    }

    suspend fun getUnreadCount(chatType: String, chatId: String, userId: String): Int {
        return db.from("messages")
            .select {
                filter {
                    eq("chat_type", chatType)
                    eq("chat_id", chatId)
                    neq("sender_id", userId)
                    exact("read_at", null)
                }
                count(io.github.jan.supabase.postgrest.query.Count.EXACT)
            }
            .countOrNull()?.toInt() ?: 0
    }

    suspend fun markAsRead(messageId: String) {
        db.from("messages").update({
            set("read_at", kotlinx.datetime.Clock.System.now().toString())
        }) { filter { eq("id", messageId) } }
    }

    suspend fun markAsReadBatch(messageIds: List<String>) {
        if (messageIds.isEmpty()) return
        db.from("messages").update({
            set("read_at", kotlinx.datetime.Clock.System.now().toString())
        }) { filter { isIn("id", messageIds) } }
    }

    suspend fun subscribeToMessages(chatType: String, chatId: String): Flow<Message> {
        val channel = realtime.channel("messages:$chatType:$chatId")
        return callbackFlow {
            val postgresFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Insert>(
                schema = "public",
            ) {
                table = "messages"
                filter("chat_id", FilterOperator.EQ, chatId)
            }

            val job = launch {
                postgresFlow.collect { change ->
                    try {
                        val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                        trySend(msg)
                    } catch (_: Exception) {}
                }
            }

            // Subscribe after listener is registered to avoid missing messages
            channel.subscribe()

            awaitClose {
                job.cancel()
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Default).launch {
                    try {
                        channel.unsubscribe()
                        realtime.removeChannel(channel)
                    } catch (_: Exception) {}
                }
            }
        }
    }
}
