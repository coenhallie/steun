package com.gamblechat.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.tab.CurrentTab
import cafe.adriel.voyager.navigator.tab.LocalTabNavigator
import cafe.adriel.voyager.navigator.tab.Tab
import cafe.adriel.voyager.navigator.tab.TabNavigator
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.UserRepository
import com.gamblechat.notification.CravingAlertNotificationManager
import com.gamblechat.notification.OneSignalManager
import com.gamblechat.ui.navigation.ChatsTab
import com.gamblechat.ui.navigation.HomeTab
import com.gamblechat.ui.navigation.ProfileTab
import com.gamblechat.ui.screens.onboarding.ChooseUsernameScreen
import com.gamblechat.ui.screens.onboarding.WelcomeScreen
import com.gamblechat.ui.localization.LanguageManager
import com.gamblechat.ui.localization.LocalStrings
import com.gamblechat.ui.localization.stringsFor
import com.gamblechat.ui.theme.GambleChatTheme
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import org.koin.compose.koinInject

@Composable
fun App() {
    val language by LanguageManager.language.collectAsState()
    val strings = stringsFor(language)

    GambleChatTheme {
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
    TabNavigator(HomeTab) {
        Scaffold(
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    TabNavigationItem(HomeTab)
                    TabNavigationItem(ChatsTab)
                    TabNavigationItem(ProfileTab)
                }
            },
        ) { padding ->
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                CurrentTab()
            }
        }
    }
}

@Composable
private fun RowScope.TabNavigationItem(tab: Tab) {
    val tabNavigator = LocalTabNavigator.current

    NavigationBarItem(
        selected = tabNavigator.current == tab,
        onClick = { tabNavigator.current = tab },
        icon = {
            tab.options.icon?.let { painter ->
                Icon(painter = painter, contentDescription = tab.options.title)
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
