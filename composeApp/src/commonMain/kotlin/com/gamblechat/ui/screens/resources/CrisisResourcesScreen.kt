package com.gamblechat.ui.screens.resources

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.gamblechat.ui.localization.Language
import com.gamblechat.ui.localization.LanguageManager
import com.gamblechat.ui.localization.LocalStrings
import com.gamblechat.ui.theme.SosColor
import com.gamblechat.ui.theme.SurfaceContainer
import com.gamblechat.ui.theme.SurfaceContainerLow

class CrisisResourcesScreen : Screen {

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val strings = LocalStrings.current
        val uriHandler = LocalUriHandler.current
        val isNl = LanguageManager.language.value == Language.NL

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Back button
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { navigator.pop() }
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.crisisBack,
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.crisisBack,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Title
            Text(
                text = strings.crisisScreenTitle,
                style = MaterialTheme.typography.headlineLarge,
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = strings.crisisScreenSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Emergency banner
            EmergencyBanner(strings.crisisEmergencyTitle, strings.crisisEmergencyDesc, uriHandler)

            Spacer(modifier = Modifier.height(16.dp))

            // Helplines
            ResourceSection(
                title = strings.crisisHelplinesTitle,
                icon = Icons.Outlined.Phone,
            ) {
                if (isNl) NlHelplines(strings, uriHandler) else EnHelplines(strings, uriHandler)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Organizations
            ResourceSection(
                title = strings.crisisOrganizationsTitle,
                icon = Icons.Outlined.Groups,
            ) {
                if (isNl) NlOrganizations(strings, uriHandler) else EnOrganizations(strings, uriHandler)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Self-exclusion
            ResourceSection(
                title = strings.crisisSelfExclusionTitle,
                icon = Icons.Outlined.Block,
                subtitle = strings.crisisSelfExclusionDesc,
            ) {
                if (isNl) NlSelfExclusion(strings, uriHandler) else EnSelfExclusion(strings, uriHandler)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Financial help
            ResourceSection(
                title = strings.crisisFinancialHelpTitle,
                icon = Icons.Outlined.AccountBalance,
            ) {
                if (isNl) NlFinancialHelp(strings, uriHandler) else EnFinancialHelp(strings, uriHandler)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Recovery tips
            ResourceSection(
                title = strings.crisisTipsTitle,
                icon = Icons.Outlined.Lightbulb,
            ) {
                RecoveryTips(strings)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Disclaimer
            Text(
                text = strings.crisisDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// ── Emergency banner ──

@Composable
private fun EmergencyBanner(
    title: String,
    description: String,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SosColor.copy(alpha = 0.08f))
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Warning,
                contentDescription = null,
                tint = SosColor,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = SosColor,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(SosColor)
                .clickable { uriHandler.openUri("tel:112") }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "112",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

// ── Expandable section ──

@Composable
private fun ResourceSection(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    content: @Composable () -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = if (expanded) "\u2212" else "+",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
                content()
            }
        }
    }
}

// ── Resource card ──

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResourceCard(
    name: String,
    description: String,
    phone: String? = null,
    website: String? = null,
    badges: List<String> = emptyList(),
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainer)
            .padding(16.dp),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (badges.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                badges.forEach { badge ->
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (phone != null || website != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (phone != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { uriHandler.openUri("tel:${phone.filter { it.isDigit() || it == '+' }}") }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.Phone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = phone,
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp),
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
                if (website != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .clickable { uriHandler.openUri(website) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.crisisVisitWebsite,
                            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

// ── Tip card ──

@Composable
private fun TipCard(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceContainer)
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp,
        )
    }
}

// ── NL Resources ──

@Composable
private fun NlHelplines(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "OpenOverGokken",
        description = "Centraal steunpunt voor gokproblemen. Bellen, chatten en WhatsApp beschikbaar.",
        phone = "0800-24 000 22",
        website = "https://openovergokken.nl/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "AGOG",
        description = "Anonieme Gokkers Omgeving Gokkers. De grootste zelfhulporganisatie voor gokverslaafden in Nederland.",
        phone = "0800-22 777 22",
        website = "https://www.agog.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "113 Zelfmoordpreventie",
        description = "Bij gok-gerelateerde crisis en su\u00efcidale gedachten. Anoniem en gratis per telefoon, e-mail of chat.",
        phone = "0800-0113",
        website = "https://www.113.nl/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SOS Spelen (Belgi\u00eb)",
        description = "Gratis, anonieme gokhulplijn voor Belgi\u00eb.",
        phone = "0800 35 777",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "De DrugLijn (Belgi\u00eb)",
        description = "Informatie en begeleiding over behandeling van gokproblemen in Vlaanderen.",
        phone = "078 15 10 20",
        website = "https://www.druglijn.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Tele-Onthaal (Belgi\u00eb)",
        description = "Algemene crisislijn die ook gok-gerelateerde nood behandelt. Chat en telefoon.",
        phone = "106",
        website = "https://www.tele-onthaal.be/",
        badges = listOf(strings.crisisAvailable247),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun NlOrganizations(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "AGOG Zelfhulpgroepen",
        description = "Wekelijkse bijeenkomsten door heel Nederland. Gratis, anoniem, geen wachtlijsten. AG-groep (voor gokkers) en OG-groep (voor naasten).",
        website = "https://www.agog.nl/zelfhulpgroepen/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Hervitas",
        description = "Gespecialiseerd in gok- en gameverslaving. 3 weken intensieve dagbehandeling in kleine groepen (5 personen). 4 op de 5 cli\u00ebnten stopt met gokken. Vergoed door zorgverzekering. Locatie: Zeist.",
        phone = "030-21 02 641",
        website = "https://www.hervitas.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Jellinek",
        description = "Een van de grootste verslavingszorginstellingen in Nederland. CGT-behandeling voor gokverslaving. Locaties in Amsterdam, Utrecht en omgeving.",
        phone = "088 505 1220",
        website = "https://www.jellinek.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Trimbos-instituut",
        description = "Nationaal kennisinstituut voor mentale gezondheid en verslaving. Expertisecentrum Gokken, onafhankelijk van de goksector.",
        website = "https://www.trimbos.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gokhulp.be (Belgi\u00eb)",
        description = "Online zelfhulpprogramma, 24/7, gratis en anoniem. Wekelijks contact met een persoonlijke hulpverlener via beveiligde chat.",
        website = "https://gokhulp.be/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Therapy (Internationaal)",
        description = "Gratis praktisch advies en emotionele steun in elke taal. Live ondersteuning via tekst.",
        website = "https://gamblingtherapy.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun NlSelfExclusion(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "CRUKS",
        description = "Centraal Register Uitsluiting Kansspelen. Schrijf je in via DigiD. Minimaal 6 maanden, maximaal 99 jaar. Alle legale Nederlandse gokpartijen nemen deel.",
        website = "https://www.cruks.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "EPIS (Belgi\u00eb)",
        description = "Zelfuitsluiting via de Kansspelcommissie. Registratie via Itsme app of schriftelijke aanvraag. Geldt voor casino\u2019s, speelhallen en online platforms.",
        website = "https://www.gamingcommission.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BetBlocker",
        description = "Gratis software die 85.000+ goksites blokkeert. Beschikbaar op alle apparaten. Kan niet worden verwijderd tot de ingestelde periode afloopt.",
        website = "https://www.betblocker.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamban",
        description = "Blokkeert duizenden goksites en apps wereldwijd. Opzettelijk moeilijk te verwijderen na installatie.",
        website = "https://gamban.com/",
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun NlFinancialHelp(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gemeentelijke Schuldhulpverlening",
        description = "Elke gemeente biedt gratis schuldhulpverlening. Reactie binnen 4 weken, bij noodgevallen binnen 3 dagen.",
        website = "https://www.rijksoverheid.nl/onderwerpen/schulden/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Nibud",
        description = "Nationaal Instituut voor Budgetvoorlichting. Gratis persoonlijk budgetadvies en handige hulpmiddelen voor je huishoudfinanciën.",
        website = "https://www.nibud.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NVVK",
        description = "Branchevereniging voor schuldhulpverlening. Diensten: schuldsanering, budgetbeheer en beschermingsbewind.",
        website = "https://www.nvvk.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Het Juridisch Loket",
        description = "Gratis juridisch advies over schulden en schuldhulpverleningsprocedures.",
        website = "https://www.juridischloket.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CAW (Belgi\u00eb)",
        description = "Centra Algemeen Welzijnswerk in Vlaanderen. Budgetbegeleiding en schuldbemiddeling.",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

// ── EN Resources ──

@Composable
private fun EnHelplines(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "National Problem Gambling Helpline (US)",
        description = "Call, text, and chat support. Translation services in 240+ languages. Connects callers to local resources across all 50 states.",
        phone = "1-800-697-3738",
        website = "https://www.ncpgambling.org/help-treatment/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "1-800-GAMBLER (US)",
        description = "Connects to a live, master\u2019s-level counselor any time of day.",
        phone = "1-800-426-2537",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "988 Suicide & Crisis Lifeline (US)",
        description = "For gambling-related crisis and suicidal thoughts. Call or text.",
        phone = "988",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GamCare (UK)",
        description = "Free phone and live chat support for gambling problems in the United Kingdom.",
        phone = "0808 80 20 133",
        website = "https://www.gamcare.org.uk/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help (Australia)",
        description = "24/7 helpline and online chat for problem gambling in Australia.",
        phone = "1800 858 858",
        website = "https://www.gamblinghelponline.org.au/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Therapy (International)",
        description = "Global service offering free practical advice and emotional support. Live helpline via text in any language.",
        website = "https://gamblingtherapy.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnOrganizations(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gamblers Anonymous",
        description = "12-step recovery program. In-person, virtual (Zoom), and telephone meetings worldwide. No dues or fees.",
        website = "https://gamblersanonymous.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gam-Anon",
        description = "Support program for friends and family of problem gamblers. In-person and online meetings.",
        website = "https://www.gam-anon.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SMART Recovery",
        description = "Science-based, secular alternative to 12-step programs. Uses CBT approach with a 4-point program. Online and in-person meetings.",
        website = "https://smartrecovery.org/gambling-addiction",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GambleAware (UK)",
        description = "Free, confidential advice, tools, and support. Service finder for local support across the UK.",
        website = "https://www.gambleaware.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gordon Moody (UK)",
        description = "Residential gambling treatment. 6 to 14 week intensive programs combining CBT, DBT, and ACT. Treatment is free.",
        website = "https://gordonmoody.org.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnSelfExclusion(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "GAMSTOP (UK)",
        description = "Free self-exclusion scheme. Choose 6 months, 1 year, or 5 years. All licensed UK operators participate.",
        website = "https://www.gamstop.co.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BetStop (Australia)",
        description = "National self-exclusion register for online gambling in Australia.",
        website = "https://www.betstop.gov.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BetBlocker",
        description = "Free software that blocks 85,000+ gambling sites. Available on all devices. Cannot be removed until your chosen period ends.",
        website = "https://www.betblocker.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamban",
        description = "Blocks thousands of gambling sites and apps globally. Intentionally difficult to remove once installed.",
        website = "https://gamban.com/",
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnFinancialHelp(
    strings: com.gamblechat.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "GamFin",
        description = "Financial counselors specializing in gambling-related debt. Non-judgmental, practical guidance.",
        website = "https://www.gamfin.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Foundation for Credit Counseling",
        description = "Free or low-cost credit counseling. Debt Management Plans to organize repayment and lower interest.",
        website = "https://www.nfcc.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "StepChange (UK)",
        description = "Free, expert debt advice. Specialized in helping people with gambling-related financial problems.",
        website = "https://www.stepchange.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

// ── Recovery Tips ──

@Composable
private fun RecoveryTips(strings: com.gamblechat.ui.localization.AppStrings) {
    TipCard(strings.crisisTipUrgeSurfing, strings.crisisTipUrgeSurfingDesc)
    Spacer(modifier = Modifier.height(8.dp))
    TipCard(strings.crisisTipDelay, strings.crisisTipDelayDesc)
    Spacer(modifier = Modifier.height(8.dp))
    TipCard(strings.crisisTipTriggers, strings.crisisTipTriggersDesc)
    Spacer(modifier = Modifier.height(8.dp))
    TipCard(strings.crisisTipDistortions, strings.crisisTipDistortionsDesc)
    Spacer(modifier = Modifier.height(8.dp))
    TipCard(strings.crisisTipReframe, strings.crisisTipReframeDesc)
}
