package com.gamblechat.notification

import com.gamblechat.navigation.NavigationEvents

object SosNotificationClickHandler {
    fun handleNotificationData(data: Map<String, Any?>) {
        val type = data["type"] as? String ?: return
        if (type != "sos_chat") return

        val chatId = (data["chat_id"] as? String)?.takeIf { it.isNotEmpty() } ?: return
        val otherUsername = (data["other_username"] as? String)?.ifEmpty { "Support" } ?: "Support"

        NavigationEvents.emitOpenSosChat(chatId, otherUsername)
    }
}
