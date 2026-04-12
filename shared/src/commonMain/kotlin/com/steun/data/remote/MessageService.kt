package com.steun.data.remote

import com.steun.data.model.Message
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
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.functions.functions

class MessageService {
    private val db = SupabaseProvider.client.postgrest
    private val realtime = SupabaseProvider.client.realtime
    private val functions = SupabaseProvider.client.functions
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
        serviceScope.launch {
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

    suspend fun getMessagesAfter(chatType: String, chatId: String, after: kotlinx.datetime.Instant, limit: Int = 200): List<Message> {
        return db.from("messages")
            .select {
                filter {
                    eq("chat_type", chatType)
                    eq("chat_id", chatId)
                    gt("created_at", after.toString())
                }
                order("created_at", io.github.jan.supabase.postgrest.query.Order.ASCENDING)
                limit(limit.toLong())
            }
            .decodeList<Message>()
    }

    fun subscribeToMessages(chatType: String, chatId: String): Flow<Message> {
        return callbackFlow {
            val channel = realtime.channel("messages:$chatType:$chatId")

            val insertFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Insert>(
                schema = "public",
            ) {
                table = "messages"
                filter("chat_id", FilterOperator.EQ, chatId)
                filter("chat_type", FilterOperator.EQ, chatType)
            }

            val updateFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Update>(
                schema = "public",
            ) {
                table = "messages"
                filter("chat_id", FilterOperator.EQ, chatId)
                filter("chat_type", FilterOperator.EQ, chatType)
            }

            val insertJob = launch {
                insertFlow.collect { change ->
                    try {
                        val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                        println("REALTIME: received INSERT for message ${msg.id} in chat $chatId")
                        trySend(msg)
                    } catch (e: Exception) {
                        println("REALTIME: failed to decode INSERT: ${e.message}")
                    }
                }
            }

            val updateJob = launch {
                updateFlow.collect { change ->
                    try {
                        val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                        println("REALTIME: received UPDATE for message ${msg.id} in chat $chatId")
                        trySend(msg)
                    } catch (e: Exception) {
                        println("REALTIME: failed to decode UPDATE: ${e.message}")
                    }
                }
            }

            // Subscribe after listeners are registered to avoid missing messages
            println("REALTIME: subscribing to channel messages:$chatType:$chatId")
            channel.subscribe()
            println("REALTIME: channel subscribed, status=${channel.status.value}")

            awaitClose {
                println("REALTIME: closing channel messages:$chatType:$chatId")
                insertJob.cancel()
                updateJob.cancel()
                serviceScope.launch {
                    try {
                        channel.unsubscribe()
                        realtime.removeChannel(channel)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    fun subscribeToAllMessages(): Flow<Message> {
        return callbackFlow {
            val channel = realtime.channel("messages:all")

            val insertFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Insert>(
                schema = "public",
            ) {
                table = "messages"
            }

            val updateFlow = channel.postgresChangeFlow<io.github.jan.supabase.realtime.PostgresAction.Update>(
                schema = "public",
            ) {
                table = "messages"
            }

            val insertJob = launch {
                insertFlow.collect { change ->
                    try {
                        val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                        trySend(msg)
                    } catch (e: Exception) {
                        println("REALTIME chatlist: failed to decode INSERT: ${e.message}")
                    }
                }
            }

            val updateJob = launch {
                updateFlow.collect { change ->
                    try {
                        val msg = realtimeJson.decodeFromJsonElement(Message.serializer(), change.record)
                        trySend(msg)
                    } catch (e: Exception) {
                        println("REALTIME chatlist: failed to decode UPDATE: ${e.message}")
                    }
                }
            }

            channel.subscribe()

            awaitClose {
                insertJob.cancel()
                updateJob.cancel()
                serviceScope.launch {
                    try {
                        channel.unsubscribe()
                        realtime.removeChannel(channel)
                    } catch (_: Exception) {}
                }
            }
        }
    }
}
