package com.steun.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.CurrentScreen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import com.steun.navigation.NavigationEvent
import com.steun.navigation.NavigationEvents
import com.steun.ui.localization.LocalStrings
import com.steun.ui.screens.chat.ChatListScreen
import com.steun.ui.screens.chat.ChatScreen
import com.steun.ui.screens.home.HomeScreen
import com.steun.ui.screens.profile.ProfileScreen
import com.steun.ui.screens.sos.SosFindingScreen

internal object TabReselection {
    private val _events = MutableSharedFlow<Tab>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()
    fun reselect(tab: Tab) { _events.tryEmit(tab) }
}

class HomeRootScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        LaunchedEffect(Unit) {
            NavigationEvents.events.collect { event ->
                when (event) {
                    is NavigationEvent.OpenSosChat -> {
                        NavigationEvents.clearPending()
                        navigator.push(
                            ChatScreen(
                                chatId = event.chatId,
                                chatType = "sos",
                                otherUsername = event.otherUsername,
                            ),
                        )
                    }
                    is NavigationEvent.OpenSosFinding -> {
                        NavigationEvents.clearPending()
                        navigator.push(
                            SosFindingScreen(
                                message = "I'm having a craving",
                                quickTag = "Craving",
                            ),
                        )
                    }
                    is NavigationEvent.OpenChat -> {
                        NavigationEvents.clearPending()
                        navigator.push(
                            ChatScreen(
                                chatId = event.chatId,
                                chatType = event.chatType,
                                otherUsername = event.otherUsername,
                            ),
                        )
                    }
                    is NavigationEvent.SwitchToChatsTab -> {} // Handled by MainApp
                }
            }
        }

        HomeScreen()
    }
}

class ChatsRootScreen : Screen {
    @Composable
    override fun Content() {
        ChatListScreen()
    }
}

class ProfileRootScreen : Screen {
    @Composable
    override fun Content() {
        ProfileScreen()
    }
}

object HomeTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.Default.Home)
            return TabOptions(
                index = 0u,
                title = LocalStrings.current.navHome,
                icon = icon,
            )
        }

    @Composable
    override fun Content() {
        Navigator(HomeRootScreen()) { navigator ->
            LaunchedEffect(Unit) {
                TabReselection.events.collect { tab ->
                    if (tab == HomeTab) navigator.popUntilRoot()
                }
            }
            CurrentScreen()
        }
    }
}

object ChatsTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.Default.Chat)
            return TabOptions(
                index = 1u,
                title = LocalStrings.current.navChats,
                icon = icon,
            )
        }

    @Composable
    override fun Content() {
        Navigator(ChatsRootScreen()) { navigator ->
            LaunchedEffect(Unit) {
                TabReselection.events.collect { tab ->
                    if (tab == ChatsTab) navigator.popUntilRoot()
                }
            }
            CurrentScreen()
        }
    }
}

object ProfileTab : Tab {
    override val options: TabOptions
        @Composable
        get() {
            val icon = rememberVectorPainter(Icons.Default.Person)
            return TabOptions(
                index = 2u,
                title = LocalStrings.current.navProfile,
                icon = icon,
            )
        }

    @Composable
    override fun Content() {
        Navigator(ProfileRootScreen()) { navigator ->
            LaunchedEffect(Unit) {
                TabReselection.events.collect { tab ->
                    if (tab == ProfileTab) navigator.popUntilRoot()
                }
            }
            CurrentScreen()
        }
    }
}
