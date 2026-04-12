package com.steun.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class NavigationEvent {
    data class OpenSosChat(val chatId: String, val otherUsername: String) : NavigationEvent()
    data class OpenChat(val chatType: String, val chatId: String, val otherUsername: String) : NavigationEvent()
    data object OpenSosFinding : NavigationEvent()
    data object SwitchToChatsTab : NavigationEvent()
}

object NavigationEvents {
    // replay = 1 ensures the event survives cold-start: if the notification click
    // fires before HomeRootScreen is composed, the event is replayed on collection.
    private val _events = MutableSharedFlow<NavigationEvent>(replay = 1, extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun emitOpenSosChat(chatId: String, otherUsername: String) {
        _events.tryEmit(NavigationEvent.OpenSosChat(chatId, otherUsername))
    }

    fun emitOpenChat(chatType: String, chatId: String, otherUsername: String) {
        _events.tryEmit(NavigationEvent.OpenChat(chatType, chatId, otherUsername))
    }

    fun emitOpenSosFinding() {
        _events.tryEmit(NavigationEvent.OpenSosFinding)
    }

    fun emitSwitchToChatsTab() {
        _events.tryEmit(NavigationEvent.SwitchToChatsTab)
    }

    fun clearPending() {
        _events.resetReplayCache()
    }
}
