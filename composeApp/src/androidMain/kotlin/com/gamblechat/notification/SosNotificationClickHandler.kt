package com.gamblechat.notification

import com.gamblechat.navigation.NavigationEvents
import com.onesignal.notifications.INotificationClickEvent
import com.onesignal.notifications.INotificationClickListener

class SosNotificationClickHandler : INotificationClickListener {
    override fun onClick(event: INotificationClickEvent) {
        val data = event.notification.additionalData ?: return
        val type = data.optString("type")

        when (type) {
            "sos_chat" -> {
                val chatId = data.optString("chat_id").takeIf { it.isNotEmpty() } ?: return
                val otherUsername = data.optString("other_username").ifEmpty { "Support" }
                NavigationEvents.emitOpenSosChat(chatId, otherUsername)
            }
            "chat_message" -> {
                val chatType = data.optString("chat_type").takeIf { it.isNotEmpty() } ?: return
                val chatId = data.optString("chat_id").takeIf { it.isNotEmpty() } ?: return
                val otherUsername = data.optString("other_username").ifEmpty { "Someone" }
                NavigationEvents.emitOpenChat(chatType, chatId, otherUsername)
            }
        }
    }
}
