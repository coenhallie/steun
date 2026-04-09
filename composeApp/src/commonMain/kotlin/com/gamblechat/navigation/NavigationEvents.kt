package com.gamblechat.navigation

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class NavigationEvent {
    data class OpenSosChat(val chatId: String, val otherUsername: String) : NavigationEvent()
    data object OpenSosFinding : NavigationEvent()
}

object NavigationEvents {
    // replay = 1 ensures the event survives cold-start: if the notification click
    // fires before HomeRootScreen is composed, the event is replayed on collection.
    private val _events = MutableSharedFlow<NavigationEvent>(replay = 1, extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    fun emitOpenSosChat(chatId: String, otherUsername: String) {
        _events.tryEmit(NavigationEvent.OpenSosChat(chatId, otherUsername))
    }

    fun emitOpenSosFinding() {
        _events.tryEmit(NavigationEvent.OpenSosFinding)
    }

    fun clearPending() {
        _events.resetReplayCache()
    }
}
