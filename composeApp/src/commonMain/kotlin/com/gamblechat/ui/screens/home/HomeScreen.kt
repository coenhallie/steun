package com.gamblechat.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.gamblechat.ui.components.GambleChatTopBar
import com.gamblechat.ui.components.SosButton
import com.gamblechat.ui.components.TalkToSomeoneButton
import com.gamblechat.ui.localization.LocalStrings
import com.gamblechat.ui.screens.random.RandomMatchScreen
import com.gamblechat.ui.screens.resources.CrisisResourcesScreen
import com.gamblechat.ui.screens.sos.SosFindingScreen
import com.gamblechat.ui.theme.SurfaceContainerLow
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.koin.compose.koinInject

@Composable
fun HomeScreen() {
    val navigator = LocalNavigator.currentOrThrow
    val strings = LocalStrings.current

    val hour = remember {
        Clock.System.now()
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .hour
    }
    val greeting = when {
        hour < 12 -> strings.goodMorning
        hour < 17 -> strings.goodAfternoon
        else -> strings.goodEvening
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Spacer(modifier = Modifier.height(20.dp))

        // Top bar
        val homeScreenModel = koinInject<HomeScreenModel>()
        val currentUser by homeScreenModel.user.collectAsState()

        GambleChatTopBar(
            avatarUrl = currentUser?.avatarUrl,
            nickname = currentUser?.username,
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Greeting
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineLarge,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = strings.homeSubtitle,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // SOS Support card — goes directly to connecting screen
        SosButton(
            onClick = {
                navigator.push(
                    SosFindingScreen(
                        message = currentUser?.sosDefaultMessage ?: strings.sosDefaultMessage,
                        quickTag = null,
                    ),
                )
            },
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Talk to Someone card
        TalkToSomeoneButton(onClick = { navigator.push(RandomMatchScreen()) })

        Spacer(modifier = Modifier.height(12.dp))

        // Crisis Resources card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceContainerLow)
                .clickable { navigator.push(CrisisResourcesScreen()) }
                .padding(20.dp),
        ) {
            Icon(
                Icons.Outlined.OpenInNew,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = strings.homeCrisisResources,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strings.homeCrisisDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.homeViewResources,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "\u2192",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
