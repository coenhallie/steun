package com.gamblechat.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabOptions
import com.gamblechat.navigation.NavigationEvent
import com.gamblechat.navigation.NavigationEvents
import com.gamblechat.ui.localization.LocalStrings
import com.gamblechat.ui.screens.chat.ChatListScreen
import com.gamblechat.ui.screens.chat.ChatScreen
import com.gamblechat.ui.screens.home.HomeScreen
import com.gamblechat.ui.screens.profile.ProfileScreen
import com.gamblechat.ui.screens.sos.SosFindingScreen

class HomeRootScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        LaunchedEffect(Unit) {
            NavigationEvents.events.collect { event ->
                NavigationEvents.clearPending()
                when (event) {
                    is NavigationEvent.OpenSosChat -> {
                        navigator.push(
                            ChatScreen(
                                chatId = event.chatId,
                                chatType = "sos",
                                otherUsername = event.otherUsername,
                            ),
                        )
                    }
                    is NavigationEvent.OpenSosFinding -> {
                        navigator.push(
                            SosFindingScreen(
                                message = "I'm having a craving",
                                quickTag = "Craving",
                            ),
                        )
                    }
                    is NavigationEvent.OpenChat -> {
                        navigator.push(
                            ChatScreen(
                                chatId = event.chatId,
                                chatType = event.chatType,
                                otherUsername = event.otherUsername,
                            ),
                        )
                    }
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
        Navigator(HomeRootScreen())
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
        Navigator(ChatsRootScreen())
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
        Navigator(ProfileRootScreen())
    }
}
