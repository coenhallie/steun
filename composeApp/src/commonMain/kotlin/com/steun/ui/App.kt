package com.steun.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.steun.data.repository.AuthRepository
import com.steun.data.repository.UserRepository
import com.steun.notification.CravingAlertNotificationManager
import com.steun.notification.OneSignalManager
import com.steun.ui.badge.UnreadBadgeManager
import com.steun.ui.navigation.ChatsTab
import com.steun.ui.navigation.HomeTab
import com.steun.ui.navigation.ProfileTab
import com.steun.ui.navigation.TabReselection
import com.steun.ui.screens.chat.ChatListScreenModel
import com.steun.ui.screens.onboarding.ChooseUsernameScreen
import com.steun.ui.screens.onboarding.WelcomeScreen
import com.steun.navigation.NavigationEvent
import com.steun.navigation.NavigationEvents
import com.steun.ui.localization.LanguageManager
import com.steun.ui.localization.LocalStrings
import com.steun.ui.localization.stringsFor
import com.steun.ui.theme.SteunTheme
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@Composable
fun App() {
    val language by LanguageManager.language.collectAsState()
    val strings = stringsFor(language)

    SteunTheme {
    androidx.compose.runtime.CompositionLocalProvider(LocalStrings provides strings) {
        val authRepository = koinInject<AuthRepository>()
        val userRepository = koinInject<UserRepository>()
        val notificationManager = koinInject<CravingAlertNotificationManager>()
        val oneSignalManager = koinInject<OneSignalManager>()
        val sessionStatus by authRepository.sessionStatus.collectAsState()
        var needsUsername by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            authRepository.sessionStatus.collect { status ->
                when (status) {
                    is SessionStatus.Authenticated -> {
                        notificationManager.startPersistentNotification()
                        val userId = authRepository.getCurrentUserId()
                        if (userId != null) {
                            try {
                                val isNew = authRepository.ensureProfileExists()
                                if (isNew) needsUsername = true
                            } catch (_: Exception) {
                                // Profile creation may fail on network error; non-blocking
                            }
                            oneSignalManager.login(userId)
                            userRepository.updateLastSeen(userId)
                        }
                    }
                    is SessionStatus.NotAuthenticated,
                    is SessionStatus.RefreshFailure -> {
                        notificationManager.stopPersistentNotification()
                        oneSignalManager.logout()
                        NavigationEvents.clearPending()
                    }
                    else -> {}
                }
            }
        }

        // Separate heartbeat — only one instance ever runs
        LaunchedEffect(Unit) {
            while (true) {
                delay(5 * 60 * 1000L)
                val userId = authRepository.getCurrentUserId()
                if (userId != null && authRepository.isLoggedIn()) {
                    try { userRepository.updateLastSeen(userId) } catch (_: Exception) {}
                }
            }
        }

        when {
            sessionStatus is SessionStatus.Authenticated && needsUsername ->
                ChooseUsernameScreen(onDone = { needsUsername = false })
            sessionStatus is SessionStatus.Authenticated -> MainApp()
            sessionStatus is SessionStatus.NotAuthenticated ||
            sessionStatus is SessionStatus.RefreshFailure -> Navigator(WelcomeScreen())
            sessionStatus is SessionStatus.Initializing -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    }
}

@Composable
private fun MainApp() {
    // Eagerly initialize ChatListScreenModel so unread counts load immediately
    koinInject<ChatListScreenModel>()
    val badgeManager = koinInject<UnreadBadgeManager>()
    val totalUnread by badgeManager.totalUnread.collectAsState()

    TabNavigator(HomeTab) {
        val tabNavigator = LocalTabNavigator.current

        LaunchedEffect(Unit) {
            NavigationEvents.events.collect { event ->
                when (event) {
                    is NavigationEvent.SwitchToChatsTab -> {
                        NavigationEvents.clearPending()
                        tabNavigator.current = ChatsTab
                    }
                    else -> {} // Other events handled by HomeRootScreen
                }
            }
        }

        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    TabNavigationItem(HomeTab)
                    TabNavigationItem(ChatsTab, badgeCount = totalUnread)
                    TabNavigationItem(ProfileTab)
                }
            },
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                CurrentTab()
            }
        }
    }
}

@Composable
private fun RowScope.TabNavigationItem(tab: Tab, badgeCount: Int = 0) {
    val tabNavigator = LocalTabNavigator.current

    NavigationBarItem(
        selected = tabNavigator.current == tab,
        onClick = {
            if (tabNavigator.current == tab) {
                TabReselection.reselect(tab)
            } else {
                tabNavigator.current = tab
            }
        },
        icon = {
            Box {
                tab.options.icon?.let { painter ->
                    Icon(painter = painter, contentDescription = tab.options.title)
                }
                if (badgeCount > 0) {
                    val label = if (badgeCount > 99) "99+" else "$badgeCount"
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-4).dp)
                            .size(width = if (label.length > 1) 20.dp else 16.dp, height = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.error),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = MaterialTheme.colorScheme.onError,
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                        )
                    }
                }
            }
        },
        label = { Text(tab.options.title) },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}
