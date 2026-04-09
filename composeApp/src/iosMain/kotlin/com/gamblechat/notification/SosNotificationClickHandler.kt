package com.gamblechat.notification

import com.gamblechat.navigation.NavigationEvents

object SosNotificationClickHandler {
    fun handleNotificationData(data: Map<String, Any?>) {
        val type = data["type"] as? String ?: return

        when (type) {
            "sos_chat" -> {
                val chatId = (data["chat_id"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val otherUsername = (data["other_username"] as? String)?.ifEmpty { "Support" } ?: "Support"
                NavigationEvents.emitOpenSosChat(chatId, otherUsername)
            }
            "chat_message" -> {
                val chatType = (data["chat_type"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val chatId = (data["chat_id"] as? String)?.takeIf { it.isNotEmpty() } ?: return
                val otherUsername = (data["other_username"] as? String)?.ifEmpty { "Someone" } ?: "Someone"
                NavigationEvents.emitOpenChat(chatType, chatId, otherUsername)
            }
        }
    }
}
