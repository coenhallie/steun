package com.steun.ui.screens.resources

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
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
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
import com.steun.ui.localization.Language
import com.steun.ui.localization.LanguageManager
import com.steun.ui.localization.LocalStrings
import com.steun.ui.theme.SosColor
import com.steun.ui.theme.SurfaceContainer
import com.steun.ui.theme.SurfaceContainerLow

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

            // Regional addiction care
            ResourceSection(
                title = strings.crisisRegionalTitle,
                icon = Icons.Outlined.Place,
                subtitle = strings.crisisRegionalDesc,
            ) {
                if (isNl) NlRegionalHelp(strings, uriHandler) else EnRegionalHelp(strings, uriHandler)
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

            // Online help & therapy
            ResourceSection(
                title = strings.crisisOnlineTitle,
                icon = Icons.Outlined.Language,
                subtitle = strings.crisisOnlineDesc,
            ) {
                if (isNl) NlOnlineTherapy(strings, uriHandler) else EnOnlineTherapy(strings, uriHandler)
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
    strings: com.steun.ui.localization.AppStrings,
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

// ── Region header (used within expandable sections) ──

@Composable
private fun RegionHeader(name: String) {
    Text(
        text = name,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 14.dp, bottom = 6.dp),
    )
}

// ── NL Resources ──

@Composable
private fun NlHelplines(
    strings: com.steun.ui.localization.AppStrings,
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
        name = "Sensoor / De Luisterlijn",
        description = "Anoniem luisterend oor bij emotionele nood, eenzaamheid of crisis. Telefoon, chat en e-mail. Ook voor gok-gerelateerde problemen.",
        phone = "0088-076 7000",
        website = "https://www.sensoor.nl/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Kansspelautoriteit (KSA)",
        description = "Informatiepunt van de goktoezichthouder. Vragen over gokregulering, meldingen van illegaal aanbod, en hulp bij CRUKS-registratie.",
        phone = "070-302 1300",
        website = "https://www.kansspelautoriteit.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "MIND Hulplijn (voorheen Korrelatie)",
        description = "Landelijke hulplijn voor vragen over psychische gezondheid en verslaving. Gratis, anoniem 30-minuten consult met psychologen en maatschappelijk werkers. Bel, chat, WhatsApp of mail.",
        phone = "0900-1450",
        website = "https://mindhulplijn.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SOS Spelen (Belgi\u00eb)",
        description = "Gratis, anonieme gokhulplijn voor Belgi\u00eb. 24/7 bereikbaar per telefoon.",
        phone = "0800 35 777",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "De DrugLijn (Belgi\u00eb)",
        description = "Informatie en begeleiding over behandeling van gokproblemen in Vlaanderen. Anoniem en gratis.",
        phone = "078 15 10 20",
        website = "https://www.druglijn.be/",
        badges = listOf(strings.crisisFree),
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
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Zelfmoordlijn 1813 (Belgi\u00eb)",
        description = "Hulplijn bij su\u00efcidale gedachten en crisis, ook gok-gerelateerd. Telefoon en chat.",
        phone = "1813",
        website = "https://www.zelfmoord1813.be/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun NlOrganizations(
    strings: com.steun.ui.localization.AppStrings,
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
        name = "Gamblers Anonymous Nederland",
        description = "12-stappen zelfhulpgroepen, los van AGOG. Fysieke bijeenkomsten in o.a. Amsterdam, Arnhem, Breda, Doetinchem, Hengelo, Meppel, Oss en Zwolle. Online bijeenkomst elke maandag 19:00.",
        website = "https://www.gamblersanonymous.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gam-Anon Nederland",
        description = "Steungroep voor partners, familie en vrienden van gokverslaafden. Online bijeenkomst elke maandag 19:00\u201320:00. Onderdeel van Gamblers Anonymous.",
        website = "https://www.gamblersanonymous.nl/gam-anon",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Stichting Naast",
        description = "Voor naasten van verslaafden. Informatiebijeenkomsten, telefonisch advies, workshops en individuele begeleiding. Sinds 2005 actief in heel Nederland.",
        phone = "070-416 17 81",
        website = "https://helpmijndierbareisverslaafd.nl/",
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
        name = "HandsOff!",
        description = "Online zelfhulpprogramma van Jellinek, specifiek voor gokverslaving. 8 weken, op eigen tempo, met professionele begeleiding.",
        website = "https://www.jellinek.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Verslavingskunde Nederland (VKN)",
        description = "Brancheorganisatie van alle verslavingszorginstellingen in Nederland. Zoek een instelling bij jou in de buurt via de website.",
        website = "https://www.vfrnn.nl/",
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
        name = "De Sleutel (Belgi\u00eb)",
        description = "Preventie, begeleiding en behandeling van verslavingsproblemen in Vlaanderen. Ambulante en residenti\u00eble zorg.",
        phone = "09-234 10 00",
        website = "https://www.desleutel.be/",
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
private fun NlRegionalHelp(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    Text(
        text = "Elke regio in Nederland heeft een eigen verslavingszorginstelling. Vraag je huisarts om een verwijzing of neem rechtstreeks contact op.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 18.sp,
    )

    // ── Nederland ──

    RegionHeader("Groningen \u00b7 Friesland \u00b7 Drenthe")
    ResourceCard(
        name = "VNN (Verslavingszorg Noord Nederland)",
        description = "Ambulante en klinische behandeling van gokverslaving voor heel Noord-Nederland. Locaties in Groningen, Leeuwarden, Assen, Emmen, Drachten en Heerenveen.",
        phone = "088-234 3434",
        website = "https://www.vfrnn.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Overijssel \u00b7 Flevoland")
    ResourceCard(
        name = "Tactus Verslavingszorg",
        description = "Gespecialiseerde verslavingszorg met gokverslavingsprogramma \u2018Gokken de Baas\u2019. Locaties in Zwolle, Enschede, Deventer, Hengelo, Almere en Lelystad. Ambulant, klinisch en 100% online.",
        phone = "0900-283 0909",
        website = "https://www.tactus.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Dimence (Verslavingspsychiatrie)",
        description = "Team verslavingspsychiatrie in Zwolle. Voor gokverslaving met co-morbide psychiatrische problematiek.",
        website = "https://www.dimence.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Gelderland")
    ResourceCard(
        name = "IrisZorg",
        description = "Verslavingszorg, beschermd wonen en maatschappelijke opvang. Behandeling gokverslaving met CGT en motiverende gespreksvoering. Locaties in Arnhem, Nijmegen, Ede, Apeldoorn, Doetinchem en Tiel.",
        phone = "088-606 1600",
        website = "https://www.iriszorg.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Verslavingszorg Achterhoek (VZA-GGZ)",
        description = "Dagbehandeling in Doetinchem voor gokverslaving. Persoonlijke, kleinschalige aanpak.",
        website = "https://verslavingszorgachterhoek.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Utrecht")
    ResourceCard(
        name = "Jellinek Utrecht (Arkin)",
        description = "Vestiging van Jellinek voor de regio Utrecht. Individuele behandeling, groepstherapie en e-health voor gokverslaving. Verwijzing via huisarts of rechtstreeks aanmelden.",
        phone = "088 505 1220",
        website = "https://www.jellinek.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Hervitas (Zeist)",
        description = "Gespecialiseerd in gok- en gameverslaving. 3 weken intensieve dagbehandeling in kleine groepen (5 personen). 4 op de 5 cli\u00ebnten stopt met gokken. Vergoed door zorgverzekering.",
        phone = "030-21 02 641",
        website = "https://www.hervitas.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Altrecht (Psychiatrie & Verslaving)",
        description = "3 klinische units voor psychiatrie en verslaving in Utrecht. Gespecialiseerd in dubbeldiagnose.",
        website = "https://www.altrecht.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Noord-Holland")
    ResourceCard(
        name = "Jellinek Amsterdam (Arkin)",
        description = "Grootste verslavingszorginstelling in de regio Amsterdam. Gespecialiseerd gokverslavingsprogramma met CGT, groepstherapie en terugvalpreventie.",
        phone = "088 505 1220",
        website = "https://www.jellinek.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Brijder Verslavingszorg (Parnassia Groep)",
        description = "Vestigingen in Haarlem, Alkmaar, Den Helder, Zaandam en Hoofddorp. Ambulante en klinische behandeling. Specifiek programma voor gok- en gameproblematiek.",
        phone = "088-358 2900",
        website = "https://www.bfrrijder.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Triora Verslavingszorg",
        description = "Gokverslaving-module gebaseerd op CGT. Gemiddelde beoordeling 8,8 op ZorgkaartNederland. Vestigingen in Haarlem en Amsterdam.",
        website = "https://triora.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SolutionS Center (Bussum)",
        description = "Gokverslaving-specifieke groepsbehandeling (12 weken, 1 dag/week). 20+ jaar ervaring. Vergoed door zorgverzekering.",
        phone = "033-204 85 50",
        website = "https://solutions-center.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Zuid-Holland")
    ResourceCard(
        name = "Antes (Parnassia Groep)",
        description = "Verslavingszorg voor Rotterdam, Dordrecht, Gouda en omgeving. Ambulante behandeling, dagbehandeling en klinische opname voor gokverslaving.",
        phone = "088-358 2900",
        website = "https://www.antfrres.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Brijder Den Haag \u00b7 Leiden (Parnassia Groep)",
        description = "Vestigingen in Den Haag, Leiden, Alphen aan den Rijn en Delft. Behandeling gokverslaving met individuele therapie en groepsprogramma\u2019s.",
        phone = "088-358 2900",
        website = "https://www.bfrrijder.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Triora (Den Haag \u00b7 Rotterdam)",
        description = "Ambulante en klinische behandeling gokverslaving. CGT-module. Hoge pati\u00ebntbeoordeling.",
        website = "https://triora.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Ready for Change (Rotterdam)",
        description = "Ambulante verslavingszorg met CGT. Werkt samen met Centrum voor Verantwoord Gokken. 100% vergoed door basisverzekering.",
        phone = "088-732 3942",
        website = "https://readyforchange.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Youz Verslavingszorg (Jongeren, Parnassia Groep)",
        description = "Jeugdverslavingszorg tot 23 jaar. Locaties in Rotterdam, Dordrecht, Spijkenisse. Kliniek in Capelle aan den IJssel (15-24 jaar). Behandelt gok- en gameverslaving bij jongeren.",
        website = "https://youz.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Zeeland")
    ResourceCard(
        name = "Emergis Verslavingszorg",
        description = "Verslavingszorg voor heel Zeeland. Locaties in Goes, Terneuzen en Middelburg. Ambulante behandeling en preventie voor gokproblematiek.",
        phone = "0113-267 000",
        website = "https://www.emergis.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Noord-Brabant")
    ResourceCard(
        name = "Novadic-Kentron",
        description = "Verslavingszorg voor heel Noord-Brabant. Behandeling gokverslaving met CGT, EMDR en systeemtherapie. Online zelfhulpmodules beschikbaar. Locaties in Eindhoven, Tilburg, Breda, \u2019s-Hertogenbosch, Helmond en Oss.",
        phone = "076-525 8800",
        website = "https://www.novadic-kentron.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Connection SGGZ (Eindhoven)",
        description = "Klinische opname, ambulant en nazorg voor gokverslaving. Familiesessies beschikbaar. Geen eigen bijdrage.",
        phone = "040-303 5023",
        website = "https://connection-sggz.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Changes GGZ (Breda \u00b7 Weert)",
        description = "Ambulante behandeling gokverslaving. Klinisch voor complexe gevallen. Vestigingen in Breda, Halsteren en Weert.",
        phone = "088-242 6437",
        website = "https://changesggz.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Limburg")
    ResourceCard(
        name = "Mondriaan",
        description = "Gespecialiseerde verslavingszorg met specifiek gokverslavingsprogramma. Locaties in Heerlen, Maastricht, Sittard-Geleen, Venlo en Roermond. Ambulant, dagbehandeling en klinisch.",
        phone = "088-506 8000",
        website = "https://www.mondriaan.eu/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Vincent Verslavingszorg (Vincent van Gogh GGZ)",
        description = "Online, ambulante en klinische behandeling gokverslaving. Locaties in Venray, Venlo, Roermond, Sittard en Weert.",
        phone = "0478-52 77 00",
        website = "https://www.vincentverslavingszorg.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Landelijk \u2014 Priv\u00e9klinieken")
    ResourceCard(
        name = "GGZ Interventie",
        description = "Residenti\u00eble programma\u2019s van 2 of 5 weken. G\u00e9\u00e9n wachtlijsten. 100% vergoed door basisverzekering. Vestigingen in Bilthoven, Amsterdam, Breda, Eindhoven, Nijmegen en Leeuwarden.",
        phone = "020-231 00 00",
        website = "https://ggzinterventie.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Trubendorffer",
        description = "Ambulante en online therapie voor gokverslaving. Locaties in Amsterdam, Utrecht, Tiel, Den Haag en meer. 100% vergoed (excl. eigen risico).",
        website = "https://www.trubendorffer.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Yes We Can Clinics (Jongeren 13-27)",
        description = "Kliniek en dagbehandeling voor jongeren met verslaving en gedragsproblemen. Focust op onderliggende oorzaken.",
        website = "https://www.yeswecanclinics.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Belgi\u00eb ──

    RegionHeader("Belgi\u00eb \u2014 Antwerpen")
    ResourceCard(
        name = "CGG VAGGA (Gokverslaving-specialist)",
        description = "Centraal aanmeldpunt voor verslavingszorg in Antwerpen. Medewerkers gespecialiseerd in gokverslaving (gemarkeerd door Kansspelcommissie). Ambulante behandeling.",
        phone = "03-256 91 00",
        website = "https://www.vagga.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Adviespunt Verslaving Antwerpen",
        description = "Gratis inloopspreekuur voor verslaving (inclusief gokken) in Berchem. Laagdrempelig, zonder afspraak. Doorverwijzing naar gespecialiseerde hulp.",
        phone = "03-361 86 74",
        website = "https://www.adviespuntverslaving.be/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CGG Kempen",
        description = "Verslavingszorgteam in Turnhout. Behandelt gokken, gamen en middelengebruik. Groepsprogramma\u2019s voor familieleden. Gemarkeerd als gokspecialist door Kansspelcommissie.",
        phone = "014-41 09 67",
        website = "https://www.cggkempen.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Zorggroep Multiversum (Boechout)",
        description = "Psychiatrisch ziekenhuis met CADENZA-cluster voor verslaving en dubbeldiagnose. Behandelt gokverslaving. Crisisopname, residentieel, ambulant en mobiel team.",
        website = "https://multiversum.be/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Belgi\u00eb \u2014 Oost-Vlaanderen")
    ResourceCard(
        name = "De Sleutel (Gent \u00b7 Mechelen)",
        description = "Ambulante en residenti\u00eble verslavingszorg. Preventie, begeleiding en behandeling. Specifieke groep voor gokverslaving.",
        phone = "09-234 10 00",
        website = "https://www.desleutel.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CGG Adentro (Gent)",
        description = "Verslavingszorgteam voor regio Gent-Deinze-Eeklo. Ambulante behandeling van gokverslaving.",
        phone = "09-235 22 41",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Belgi\u00eb \u2014 West-Vlaanderen")
    ResourceCard(
        name = "De Sleutel (Brugge \u00b7 Kortrijk)",
        description = "Vestigingen in Brugge en Kortrijk. Ambulant en residentieel. Gokverslavingsbehandeling beschikbaar.",
        website = "https://www.desleutel.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CGG Largo (Roeselare \u00b7 Ieper \u00b7 Veurne)",
        description = "Expert in preventie van verslaving waaronder gokken. Ambulante zorg in Centraal- en Zuid-West-Vlaanderen.",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Belgi\u00eb \u2014 Vlaams-Brabant \u00b7 Brussel")
    ResourceCard(
        name = "CGG PassAnt (Leuven)",
        description = "Centrum voor Geestelijke Gezondheidszorg. Verslavingsteam voor de regio Leuven. Ambulante behandeling gokproblematiek.",
        phone = "016-60 99 99",
        website = "https://passant.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "UPC KU Leuven",
        description = "Universitair Psychiatrisch Centrum. Consulten voor verslaving aan gokken en gamen (18-65 jaar). Residentieel en ambulant.",
        phone = "016-34 80 01",
        website = "https://www.upckuleuven.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CGG Ahasverus (Asse \u00b7 Brussel)",
        description = "Nederlandstalig CGG voor Vlaams-Brabant West en Brussel. Verslavingszorgteam beschikbaar.",
        phone = "02-80 101 80",
        website = "https://www.ahasverus.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Clinique du Jeu Dostoievski (Brussel)",
        description = "Gespecialiseerde gokverslavingskliniek van CHU Brugmann. Individuele opvolging met gespecialiseerde psycholoog. Vanaf 16 jaar. Ook ondersteuning voor naasten.",
        phone = "+32 2 477 27 77",
        website = "https://cliniquedujeu.be/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Belgi\u00eb \u2014 Limburg")
    ResourceCard(
        name = "Integra Limburg",
        description = "Multidisciplinaire ambulante verslavingszorg (voorheen CAD Limburg + CGG LITP). Behandelt alcohol, drugs, gokken en gamen. Vestigingen in Hasselt, Genk, Beringen, Tongeren, Sint-Truiden, Maaseik en meer. Sinds 1958.",
        phone = "011-27 42 98",
        website = "https://www.integra-limburg.be/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "PZ Asster / Zorggroep Myna (Sint-Truiden)",
        description = "Libra-zorgcluster behandelt alcohol, medicatie \u00e9n gokproblemen. Korte crisisopname (3 weken) en langere modulaire behandeling.",
        phone = "011-78 80 11",
        website = "https://www.asster.be/",
        strings = strings,
        uriHandler = uriHandler,
    )

    RegionHeader("Belgi\u00eb \u2014 Zelfhulpgroepen")
    ResourceCard(
        name = "SOS Nuchterheid",
        description = "Anoniem zelfhulpnetwerk voor alle verslavingen inclusief gokken. Discussieavonden in Brussel en elke Vlaamse provincie. 7 dagen/week telefonisch bereikbaar. Seculier (niet-religieus).",
        phone = "09-330 35 25",
        website = "http://sosnuchterheid.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Zelfhulpgroep Gokken (Limburg \u00b7 Vlaams-Brabant)",
        description = "Lotgenotengroepen in Houthalen (1e en 3e woensdag) en Dilbeek (2e en 4e woensdag). Enige vereiste: de wens om te stoppen met gokken.",
        strings = strings,
        uriHandler = uriHandler,
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Tip: Vraag je huisarts om een verwijzing naar een GZ-psycholoog of psychiater met specialisatie in verslavingszorg. De kosten worden doorgaans (deels) vergoed door je zorgverzekering.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
        lineHeight = 18.sp,
    )
}

@Composable
private fun NlSelfExclusion(
    strings: com.steun.ui.localization.AppStrings,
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
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gemeentelijke Schuldhulpverlening",
        description = "Elke gemeente biedt gratis schuldhulpverlening. Reactie binnen 4 weken, bij noodgevallen binnen 3 dagen. Neem contact op met het Sociaal Wijkteam of de gemeente.",
        website = "https://www.rijksoverheid.nl/onderwerpen/schulden/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Geldfit",
        description = "Doe de gratis Geldfit-test om te zien hoe je er financieel voorstaat. Persoonlijk advies en doorverwijzing naar passende hulp.",
        phone = "0800-8115",
        website = "https://www.geldfit.nl/",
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
        description = "Gratis juridisch advies over schulden en schuldhulpverleningsprocedures. Bellen, chatten of langskomen op 30+ locaties in Nederland.",
        phone = "0900-8020",
        website = "https://www.juridischloket.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SchuldHulpMaatje",
        description = "Landelijk netwerk van getrainde vrijwilligers die je helpen bij het op orde brengen van je financi\u00ebn. Gratis en laagdrempelig.",
        website = "https://www.schuldhulpmaatje.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CAW (Belgi\u00eb)",
        description = "Centra Algemeen Welzijnswerk in Vlaanderen. Budgetbegeleiding, schuldbemiddeling en collectieve schuldenregeling.",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun NlOnlineTherapy(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gokhulp.nl",
        description = "Gratis online behandelprogramma specifiek voor gokproblemen. 8 modules met oefeningen, psycho-educatie en een persoonlijk dagboek. Anoniem te volgen.",
        website = "https://www.gokhulp.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gokhulp.be (Belgi\u00eb)",
        description = "Online zelfhulpprogramma met wekelijks contact met een hulpverlener via beveiligde chat. 24/7 beschikbaar, gratis en anoniem.",
        website = "https://gokhulp.be/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Minddistrict",
        description = "Online behandelplatform gebruikt door meerdere GGZ-instellingen. Modules voor verslaving, terugvalpreventie en emotieregulatie. Toegang via je behandelaar.",
        website = "https://www.minddistrict.com/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Therapieland",
        description = "Online therapieplatform met e-health modules voor verslaving. Wordt ingezet door veel verslavingszorginstellingen als aanvulling op face-to-face behandeling.",
        website = "https://www.therapieland.nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gokverslavingshulponline.nl",
        description = "Gratis, door de overheid gesubsidieerd 12-modulen programma. Ontwikkeld met Hervitas. Anoniem, op eigen tempo, max. 2 maanden. Optioneel: consulten met gespecialiseerde psycholoog.",
        website = "https://gokverslavingshulponline.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gokken de Baas (Tactus)",
        description = "100% online behandelprogramma van Tactus. Vaste begeleider, minimaal 5 contactmomenten. Onderzoek gokgedrag, doelen stellen en terugvalpreventie. Vanaf 18 jaar.",
        website = "https://www.tactus.nl/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "QuitGamble (Nederlands)",
        description = "Internationale community met Nederlandstalige versie. Gelukstest, 12 weken videocursus, community en 1-op-1 coaching.",
        website = "https://quitgamble.com/nl/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Therapy (Internationaal)",
        description = "Gratis live ondersteuning via tekst in elke taal. Online forums, persoonlijke dagboeken en zelfhulpprogramma\u2019s voor gokverslaafden en hun naasten.",
        website = "https://gamblingtherapy.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Podcast: UITGESPEELD?!",
        description = "Podcast van OpenOverGokken en Hands24x7 met persoonlijke verhalen over gokverslaving en herstel. Beschikbaar op Spotify en Apple Podcasts.",
        strings = strings,
        uriHandler = uriHandler,
    )
}

// ── EN Resources ──

@Composable
private fun EnHelplines(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "National Problem Gambling Helpline (US)",
        description = "Call, text, and chat support. Translation services in 240+ languages. Connects callers to local resources across all 50 states.",
        phone = "1-800-522-4700",
        website = "https://www.ncpgambling.org/help-treatment/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "1-800-GAMBLER (US)",
        description = "Connects to a live, master\u2019s-level counselor any time of day. Confidential, free help for problem gambling.",
        phone = "1-800-426-2537",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "988 Suicide & Crisis Lifeline (US)",
        description = "For gambling-related crisis and suicidal thoughts. Call or text 988.",
        phone = "988",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GamCare (UK)",
        description = "Free phone and live chat support for gambling problems in the United Kingdom. Also offers counselling and treatment referrals.",
        phone = "0808 80 20 133",
        website = "https://www.gamcare.org.uk/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Gambling Helpline (UK)",
        description = "Run by GamCare. Confidential advice and support for anyone affected by gambling, including family and friends.",
        phone = "0808 80 20 133",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help (Australia)",
        description = "24/7 helpline and online chat for problem gambling across all Australian states and territories.",
        phone = "1800 858 858",
        website = "https://www.gamblinghelponline.org.au/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "ConnexOntario (Canada)",
        description = "Problem gambling helpline for Ontario, Canada. Call, chat or text for support, information and referrals to local services.",
        phone = "1-866-531-2600",
        website = "https://www.connexontario.ca/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BC Gambling Support Line (Canada)",
        description = "Free, confidential problem gambling helpline for British Columbia. Available in multiple languages.",
        phone = "1-888-795-6111",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Alberta Gambling Helpline (Canada)",
        description = "Free, confidential support for gambling concerns in Alberta. Information, support and referrals.",
        phone = "1-866-461-1259",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Helpline (New Zealand)",
        description = "Free, confidential helpline for anyone affected by gambling in New Zealand. Call or text 8006.",
        phone = "0800 654 655",
        website = "https://www.gamblinghelpline.co.nz/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Extern Problem Gambling (Ireland)",
        description = "Free, confidential gambling support service for Ireland. Phone, text and online chat.",
        phone = "1800 753 753",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Responsible Gambling Programme (South Africa)",
        description = "Free, confidential 24/7 counselling for problem gambling in South Africa.",
        phone = "0800 006 008",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NCPG Helpline (Singapore)",
        description = "National Council on Problem Gambling. Free helpline for anyone affected by gambling in Singapore. Counselling, self-exclusion support and family services.",
        phone = "1800-6-668-668",
        website = "https://www.ncpg.org.sg/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BZgA Gambling Helpline (Germany)",
        description = "Bundeszentrale f\u00fcr gesundheitliche Aufkl\u00e4rung. Free, anonymous counselling for gambling addiction. Mon\u2013Thu 10\u201322h, Fri\u2013Sun 10\u201318h.",
        phone = "0800 1 37 27 00",
        website = "https://www.check-dein-spiel.de/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Joueurs Info Service (France)",
        description = "National gambling helpline. Anonymous, confidential support for gambling problems. Available 7 days a week, 8h\u201302h.",
        phone = "09 74 75 13 13",
        website = "https://www.joueurs-info-service.fr/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "FEJAR Helpline (Spain)",
        description = "Federaci\u00f3n Espa\u00f1ola de Jugadores de Azar Rehabilitados. Free, anonymous helpline staffed by specialists in gambling disorder treatment.",
        phone = "900 200 225",
        website = "https://fejar.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Telefono Verde \u2014 TVNGA (Italy)",
        description = "National gambling helpline run by the Istituto Superiore di Sanit\u00e0. Expert psychologists provide personalised counselling. Mon\u2013Fri 10\u201316h.",
        phone = "800 55 88 22",
        website = "https://www.iss.it/en/il-gioco-d-azzardo",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "St\u00f6dlinjen (Sweden)",
        description = "Sweden\u2019s national gambling helpline. Free, confidential support by phone and chat. Counsellors speak Swedish and English; interpreters available.",
        phone = "020-81 91 00",
        website = "https://stodlinjen.se/en",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Hjelpelinjen (Norway)",
        description = "Anonymous gambling helpline run in collaboration with Lotteritilsynet and Bl\u00e5 Kors. Weekdays 09\u201321h. Phone and chat.",
        phone = "800 800 40",
        website = "https://hjelpelinjen.no/en/front-page/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "StopSpillet (Denmark)",
        description = "Danish Gambling Authority helpline. Professional, independent and confidential counselling. Mon\u2013Thu 9\u201321h, Fri 9\u201317h.",
        phone = "+45 70 22 28 25",
        website = "https://www.stopspillet.dk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Peluuri (Finland)",
        description = "Finland\u2019s gambling helpline. Free, anonymous support by phone (Mon\u2013Fri 12\u201318h) and live chat. Online peer support groups via OmaPeluuri.",
        phone = "0800 100 101",
        website = "https://www.peluuri.fi/en",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Counselling Hotline (Hong Kong)",
        description = "Funded by the Ping Wo Fund. Connects to four dedicated counselling centres (Caritas, Tung Wah, Lutheran Social Service, Zion Social Service).",
        phone = "1834 633",
        website = "https://www.donotgamble.org.hk/en/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GAPRSC Support Call (Japan)",
        description = "Gambling Addiction Prevention and Recovery Support Center (\u30ae\u30e3\u30f3\u30d6\u30eb\u4f9d\u5b58\u75c7\u4e88\u9632\u56de\u5fa9\u652f\u63f4\u30bb\u30f3\u30bf\u30fc). Free 24/7 counselling from clinical psychologists.",
        phone = "0120-683-705",
        website = "https://www.gaprsc.or.jp/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "KPGA Helpline 1336 (South Korea)",
        description = "Korea Problem Gambling Agency (\ud55c\uad6d\ub3c4\ubc15\ubb38\uc81c\uad00\ub9ac\uc13c\ud130). Free national helpline, 365 days a year. Phone, internet and in-person counselling.",
        phone = "1336",
        website = "https://www.kcgp.or.kr/eng/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Responsible Gambling Kenya",
        description = "Free, confidential 24/7 helpline for gambling addiction support across Kenya. One-on-one counselling, group therapy, family support and referrals.",
        phone = "0800 723 253",
        website = "https://www.responsiblegambling.or.ke/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "CONADIC Helpline (Mexico)",
        description = "Comisi\u00f3n Nacional Contra las Adicciones. 24/7 helpline covering gambling and other addictions across Mexico.",
        phone = "800 911 2000",
        website = "https://www.gob.mx/conadic",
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
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gamblers Anonymous",
        description = "12-step recovery program. In-person, virtual (Zoom), and telephone meetings worldwide. No dues or fees. Find a meeting near you on the website.",
        website = "https://gamblersanonymous.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gam-Anon",
        description = "Support program for friends and family of problem gamblers. In-person and online meetings. Share experiences in a safe, non-judgmental environment.",
        website = "https://www.gam-anon.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Council on Problem Gambling (US)",
        description = "Leading US organization providing advocacy, research, and treatment referrals. Operates the National Problem Gambling Helpline. State affiliate network across all 50 states.",
        website = "https://www.ncpgambling.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SMART Recovery",
        description = "Science-based, secular alternative to 12-step programs. Uses CBT approach with a 4-point program: building motivation, coping with urges, managing thoughts and behaviors, living a balanced life. Online and in-person meetings.",
        website = "https://smartrecovery.org/gambling-addiction",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GambleAware (UK)",
        description = "Free, confidential advice, tools, and support. National Gambling Treatment Service finder for counselling, residential treatment and peer support across the UK.",
        website = "https://www.gambleaware.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gordon Moody (UK)",
        description = "Residential gambling treatment. 6 to 14 week intensive programs combining CBT, DBT, and ACT. Treatment is free. Locations in England and online programs.",
        website = "https://gordonmoody.org.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling With Lives (UK)",
        description = "Founded by families bereaved by gambling-related suicide. Provides education, prevention, and support. Campaigns for gambling reform and raises awareness of gambling harm.",
        website = "https://www.gamblingwithlives.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Betknowmore UK",
        description = "Peer support from people with lived experience of gambling harm. One-to-one support, workshops, and community programs. Free and confidential.",
        website = "https://www.betknowmoreuk.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Problem Gambling Foundation (New Zealand)",
        description = "Free face-to-face and online counselling for people affected by gambling across New Zealand. Culturally responsive services.",
        website = "https://www.pgf.nz/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamblers Anonymous Ireland",
        description = "Meetings across Ireland for anyone who wants to stop gambling. In-person and online. Family support through Gam-Anon meetings.",
        phone = "+353 1 872 1133",
        website = "https://www.gamblersanonymous.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "International Center for Responsible Gaming (ICRG)",
        description = "Advances scientific research and education on gambling disorders worldwide. Funds peer-reviewed research and provides evidence-based resources for prevention and treatment.",
        website = "https://www.icrg.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "European Association for the Study of Gambling (EASG)",
        description = "Pan-European organisation promoting dialogue, research and best practices on problem gambling across Europe.",
        website = "https://www.easg.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Responsible Gambling Council (Canada)",
        description = "Independent non-profit dedicated to problem gambling prevention. Research, policy and harm-reduction programs. Partners with ICRG on global initiatives.",
        website = "https://responsiblegambling.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SOS Joueurs (France)",
        description = "Association fran\u00e7aise d\u2019aide aux joueurs. Psychologists, lawyers and social workers specialising in gambling addiction. Phone, consultations and support groups.",
        phone = "09 69 39 55 12",
        website = "https://www.sosjoueurs.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "FEJAR (Spain)",
        description = "Federaci\u00f3n Espa\u00f1ola de Jugadores de Azar Rehabilitados. National network of associations for rehabilitated gamblers. In-person and online therapy throughout Spain.",
        website = "https://fejar.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Spielsuchthilfe Wien (Austria)",
        description = "Outpatient treatment centre for gambling addiction in Vienna. Free counselling, psychotherapy (individual, couple, family), psychiatric consultation and debt advice.",
        phone = "+43 1 544 13 57",
        website = "https://www.spielsuchthilfe.at/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SOS Spielsucht (Switzerland)",
        description = "Collaborative project of 17 German-speaking cantons. Anonymous helpline, online advice and information about gambling addiction for gamblers and their loved ones.",
        phone = "0800 040 080",
        website = "https://www.sos-spielsucht.ch/en/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Spillavhengighet Norge (Norway)",
        description = "Gambling Addiction Norway. Helpline and support for gambling addicts and their relatives. Phone counselling and information about treatment options.",
        website = "https://spillavhengighet.no/en/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Society Concerned about Gambling Addiction (Japan)",
        description = "\u30ae\u30e3\u30f3\u30d6\u30eb\u4f9d\u5b58\u75c7\u554f\u984c\u3092\u8003\u3048\u308b\u4f1a. Support groups, advocacy and education on gambling addiction in Japan. Bilingual (Japanese/English).",
        website = "https://www.scga.jp/english/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Recovery Support Network \u2014 RSN (Japan)",
        description = "\u30ea\u30ab\u30d0\u30ea\u30fc\u30b5\u30dd\u30fc\u30c8\u30fb\u30cd\u30c3\u30c8\u30ef\u30fc\u30af. Specialised in pachinko and pachislot addiction. Free phone consultation, referrals to self-help groups and legal support.",
        website = "https://rsn-sakura.jp/english.html",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Mapu Maia \u2014 Pasifika Gambling Support (New Zealand)",
        description = "Culturally appropriate support for Pacific communities affected by gambling. Offices in Auckland, Hawkes Bay, Wellington and Christchurch. Services in English, Samoan and Tongan.",
        website = "https://www.safergambling.org.nz/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Asian Family Services (New Zealand)",
        description = "Free gambling support for Asian communities in New Zealand. Available in English, Mandarin, Cantonese, Vietnamese, Korean, Thai, Japanese and Hindi. Mon\u2013Fri 9\u201320h.",
        phone = "0800 862 342",
        website = "https://www.asianfamilyservices.nz/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamble Alert (Nigeria)",
        description = "Independent non-profit advocating for responsible gambling in Africa. Education, training and support for young people across Nigerian states.",
        website = "https://gamblealert.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "PRO-AMJO (Brazil)",
        description = "Programa Ambulatorial do Jogo Patol\u00f3gico. National reference centre for gambling disorder treatment at the University of S\u00e3o Paulo\u2019s Institute of Psychiatry. Multidisciplinary team offering psychiatric evaluation, CBT, group and family therapy.",
        phone = "+55 11 2661-6960",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "WHO \u2014 Gambling Disorder Resources",
        description = "World Health Organization. Gambling disorder (ICD-11 code 6C50) fact sheets, treatment guidelines and evidence-based resources. Recommends CBT and motivational interviewing as most effective treatments.",
        website = "https://www.who.int/news-room/fact-sheets/detail/gambling",
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnRegionalHelp(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    Text(
        text = "Many countries have region-specific gambling support services. Contact your local helpline or ask your doctor for a referral to a gambling-specialist therapist.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 18.sp,
    )

    // ── United States ──

    RegionHeader("United States")
    ResourceCard(
        name = "National Council on Problem Gambling \u2014 State Affiliates",
        description = "NCPG has affiliate councils in all 50 states that provide local treatment referrals, support groups, and resources. Visit the website to find your state\u2019s council.",
        phone = "1-800-522-4700",
        website = "https://www.ncpgambling.org/state-affiliates/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Council on Compulsive Gambling of New Jersey",
        description = "One of the most established state gambling councils. Helpline, education, and advocacy for New Jersey residents.",
        phone = "1-800-426-2537",
        website = "https://www.800gambler.org/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "California Council on Problem Gambling",
        description = "Free helpline, treatment referrals and support groups for California. Serves all Southern and Northern California counties.",
        phone = "1-800-522-4700",
        website = "https://www.calpg.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Florida Council on Compulsive Gambling",
        description = "24/7 helpline, counselor referrals, and financial counselling for Floridians with gambling problems.",
        phone = "1-888-236-4848",
        website = "https://www.gamblinghelp.org/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "New York Council on Problem Gambling",
        description = "Resources, referrals, and support for New York state. Operates HOPEline for gambling help.",
        phone = "1-877-846-7369",
        website = "https://www.nyproblemgambling.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Texas Council on Problem & Compulsive Gambling",
        description = "Free assessment, referrals and educational resources for Texans experiencing gambling problems.",
        phone = "1-800-522-4700",
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Canada ──

    RegionHeader("Canada")
    ResourceCard(
        name = "ConnexOntario (Ontario)",
        description = "Free helpline for gambling, drug, alcohol and mental health services in Ontario. Call, chat, text or email for referrals to local treatment.",
        phone = "1-866-531-2600",
        website = "https://www.connexontario.ca/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BC Responsible Gambling (British Columbia)",
        description = "Free problem gambling support including counselling, group sessions and self-help. GameSense Advisors at casinos provide on-site support.",
        phone = "1-888-795-6111",
        website = "https://www.bcresponsiblegambling.ca/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Alberta Health Services \u2014 Gambling",
        description = "Free, confidential help for gambling concerns. Individual counselling, group programs and residential treatment in Alberta.",
        phone = "1-866-332-2322",
        website = "https://www.albertahealthservices.ca/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling: Help and Referral (Quebec)",
        description = "Free, confidential, bilingual (French/English) helpline for problem gambling in Quebec.",
        phone = "1-800-461-0140",
        website = "https://www.jfrreu-aidereference.qc.ca/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Manitoba Gambling Helpline",
        description = "Free 24/7 support for gambling problems in Manitoba. Referrals to local counselling and treatment programs.",
        phone = "1-800-463-1554",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── United Kingdom ──

    RegionHeader("United Kingdom")
    ResourceCard(
        name = "GamCare \u2014 Regional Treatment",
        description = "Free treatment across England, Scotland and Wales through a network of partner agencies. Face-to-face counselling, group work and online treatment.",
        phone = "0808 80 20 133",
        website = "https://www.gamcare.org.uk/get-support/find-local-support/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Gambling Treatment Service (England)",
        description = "NHS-funded treatment for gambling disorder. Free CBT-based therapy, residential treatment, and specialist clinics including the National Problem Gambling Clinic in London.",
        website = "https://www.gambleaware.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NHS Northern Gambling Service (England)",
        description = "Free NHS gambling clinic covering Northern England. Locations in Leeds, Manchester and Sunderland. No GP referral needed.",
        phone = "0300 300 1490",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamblers Anonymous Scotland",
        description = "Regular meetings across Scotland in Edinburgh, Glasgow, Aberdeen, Dundee and other towns. In-person and online.",
        website = "https://www.gascotland.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Gambling Clinic (London \u00b7 South East)",
        description = "First NHS gambling treatment service. Free for adults 18+ in London/South East, and young people 13\u201318 from anywhere in England.",
        website = "https://www.cnwl.nhs.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NHS Southern Gambling Service",
        description = "Specialist evidence-based treatment covering Hampshire, Isle of Wight, Buckinghamshire, Oxfordshire, Berkshire, Kent, Surrey, Sussex.",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NHS East Midlands Gambling Harms Service (Derby)",
        description = "Covers Derbyshire, Leicestershire, Lincolnshire, Northamptonshire, Nottinghamshire and Rutland. Virtual and face-to-face. Self-referral accepted.",
        phone = "0300 013 2330",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "YGAM (Young Gamers and Gamblers Education Trust)",
        description = "UK\u2019s leading charity for preventing gaming and gambling harms in young people. Reached 5 million children. Education in schools and universities.",
        website = "https://ygam.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "AnonyMind (Online Therapy)",
        description = "Free browser-based online gambling therapy. 40+ clinicians (many also work for NHS). CBT, DBT, EMDR. Privacy-focused: no app download visible on phone.",
        website = "https://anonymind.com/gambling",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "All Wales Gambling Treatment Service",
        description = "New NHS Wales specialist gambling treatment service and 24/7 helpline. Free treatment via secure online platform.",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Dunlewey Addiction Services (Northern Ireland)",
        description = "Specialist gambling counselling and mentoring since 1987. Free, confidential. Offices in Belfast, Lisburn, Ballymena, Armagh and Portadown.",
        website = "https://dunlewey.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gordon Moody (Residential)",
        description = "UK\u2019s only dedicated residential gambling treatment. 6-14 week programs combining CBT, DBT, and ACT. Free, funded by GambleAware.",
        website = "https://gordonmoody.org.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Ireland ──

    RegionHeader("Ireland")
    ResourceCard(
        name = "Gamblers Anonymous Ireland",
        description = "Meetings across Ireland in Dublin, Cork, Galway, Limerick, Waterford and other locations. Family support through Gam-Anon.",
        phone = "+353 1 872 1133",
        website = "https://www.gamblersanonymous.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Extern Problem Gambling",
        description = "Free specialist counselling and helpline for all-island Ireland. Women\u2019s Gambling Support Network and EmpowerHER Recovery Network available.",
        phone = "1800 753 753",
        website = "https://www.problemgambling.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GamblingCare.ie",
        description = "National helpline connecting to residential, in-person and online counselling. Partners with 23 Family Resource Centres nationwide for face-to-face support.",
        phone = "1800 936 725",
        website = "https://gamblingcare.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Rutland Centre (Dublin)",
        description = "Leading Irish addiction treatment centre. First fully HSE-funded Gambling & Gaming Outpatient Programme (10-week rolling group). Also full residential care.",
        phone = "+353 1 494 6358",
        website = "https://www.rutlandcentre.ie/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Helplink Mental Health (Gambling Counselling)",
        description = "Free national gambling counselling funded by Gambling Awareness Trust. 7 days/week including evenings. 6\u201312 free sessions with aftercare.",
        phone = "0818 998 880",
        website = "https://www.helplink.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Cuan Mhuire",
        description = "Ireland\u2019s largest voluntary addiction treatment provider. 12-week residential gambling programmes in Athy, Bruree and Coolarne. 2 years aftercare included.",
        website = "https://www.cuanmhuire.ie/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Australia ──

    RegionHeader("Australia")
    ResourceCard(
        name = "Gambling Help Online (National)",
        description = "Free 24/7 phone and online chat support. Connects to state-specific counselling services across all territories.",
        phone = "1800 858 858",
        website = "https://www.gamblinghelponline.org.au/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambler\u2019s Help (Victoria)",
        description = "Free counselling, financial counselling, and peer support groups across Victoria. Walk-in and phone services.",
        phone = "1800 858 858",
        website = "https://www.gamblershelp.com.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help NSW (New South Wales)",
        description = "Free counselling services across New South Wales. Individual, family and financial counselling. Available in multiple languages.",
        phone = "1800 858 858",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help Queensland",
        description = "Free face-to-face and phone counselling throughout Queensland. Includes financial counselling and family support.",
        phone = "1800 858 858",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help WA (Western Australia)",
        description = "Free service by Centrecare for people affected by problem gambling, their partners and families. Face-to-face and telehealth counselling across Perth metro and regional WA.",
        phone = "1800 858 858",
        website = "https://www.centrecare.com.au/metro-services/gambling-help-metropolitan-and-rural/gambling-help-wa",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GambleAware WA (Western Australia)",
        description = "WA\u2019s responsible gambling awareness program. Information, self-help tools and referrals to Gambling Help services.",
        website = "https://www.gambleaware.com.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Harm Support SA (South Australia)",
        description = "Statewide prevention and treatment programs. Cognitive Behavioural Therapy and counselling services. Relationships Australia SA also provides support.",
        phone = "1800 858 858",
        website = "https://problemgambling.sa.gov.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Helpline Tasmania",
        description = "24/7 free helpline for anyone affected by gambling in Tasmania. Anglicare Tasmania provides additional self-exclusion assistance.",
        phone = "1800 858 858",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help ACT (Australian Capital Territory)",
        description = "Free gambling support services in the ACT. Counselling, financial advice and referrals through Gambling Help Online and the national helpline.",
        phone = "1800 858 858",
        website = "https://www.act.gov.au/community/gambling-harm",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Amity Community Services (Northern Territory)",
        description = "Free, confidential counselling, support and information for gambling harm in the NT. Face-to-face and telehealth sessions. Based in Darwin.",
        phone = "(08) 8944 6565",
        website = "https://www.amity.org.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "BetStop (Australia)",
        description = "National self-exclusion register. Block yourself from all ~150 licensed Australian online and phone wagering providers. Min 3 months to lifetime.",
        website = "https://www.betstop.gov.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── New Zealand ──

    RegionHeader("New Zealand")
    ResourceCard(
        name = "Gambling Helpline NZ",
        description = "Free, confidential 24/7 helpline for anyone affected by gambling. Call, text 8006, or use online chat. Specialist M\u0101ori Gambling Helpline available.",
        phone = "0800 654 655",
        website = "https://www.gamblinghelpline.co.nz/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Problem Gambling Foundation NZ",
        description = "Free face-to-face and online counselling across New Zealand. Culturally responsive services for M\u0101ori, Pacific and Asian communities.",
        website = "https://www.pgf.nz/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Mapu Maia \u2014 Pasifika Gambling Support (NZ)",
        description = "Culturally appropriate support for Pacific communities. Talatalanoa in English, Samoan and Tongan. Offices in Auckland, Hawkes Bay, Wellington, Christchurch.",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Asian Family Services (NZ)",
        description = "Free gambling support in Mandarin, Cantonese, Vietnamese, Korean, Thai, Japanese and Hindi. Phone, video and face-to-face counselling. Mon\u2013Fri 9\u201320h.",
        phone = "0800 862 342",
        website = "https://www.asianfamilyservices.nz/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Japan ──

    RegionHeader("Japan")
    ResourceCard(
        name = "GAPRSC Support Call (\u30ae\u30e3\u30f3\u30d6\u30eb\u4f9d\u5b58\u75c7\u4e88\u9632\u56de\u5fa9\u652f\u63f4\u30bb\u30f3\u30bf\u30fc)",
        description = "Gambling Addiction Prevention and Recovery Support Center. Free 24/7 counselling from clinical psychologists. 10 counselling rooms nationwide, 3 free in-person sessions.",
        phone = "0120-683-705",
        website = "https://www.gaprsc.or.jp/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Recovery Support Network \u2014 RSN (\u30ea\u30ab\u30d0\u30ea\u30fc\u30b5\u30dd\u30fc\u30c8\u30fb\u30cd\u30c3\u30c8\u30ef\u30fc\u30af)",
        description = "Specialises in pachinko and pachislot addiction. Free phone consultation Mon\u2013Fri 10\u201322h. Referrals to self-help groups and legal support for debt issues.",
        website = "https://rsn-sakura.jp/english.html",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Public Gaming Gambling Addiction Counseling Center",
        description = "\u516c\u55b6\u7af6\u6280\u30ae\u30e3\u30f3\u30d6\u30eb\u4f9d\u5b58\u75c7\u30ab\u30a6\u30f3\u30bb\u30ea\u30f3\u30b0\u30bb\u30f3\u30bf\u30fc. Free helpline for publicly run sports betting addiction. Weekdays 9\u201317h.",
        phone = "0120-321-153",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Society Concerned about Gambling Addiction (\u30ae\u30e3\u30f3\u30d6\u30eb\u4f9d\u5b58\u75c7\u554f\u984c\u3092\u8003\u3048\u308b\u4f1a)",
        description = "Advocacy and support groups for gambling addicts and their families. Bilingual Japanese/English resources and party support department.",
        website = "https://www.scga.jp/english/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── South Korea ──

    RegionHeader("South Korea")
    ResourceCard(
        name = "Korea Problem Gambling Agency \u2014 1336 (\ud55c\uad6d\ub3c4\ubc15\ubb38\uc81c\uad00\ub9ac\uc13c\ud130)",
        description = "Free national helpline, 365 days a year. Phone, internet and in-person counselling. Research, prevention and treatment programs across South Korea.",
        phone = "1336",
        website = "https://www.kcgp.or.kr/eng/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Hong Kong ──

    RegionHeader("Hong Kong")
    ResourceCard(
        name = "Gambling Counselling Hotline",
        description = "Central helpline funded by the Ping Wo Fund. Connects to four dedicated centres: Caritas, Tung Wah Group, Lutheran Social Service and Zion Social Service.",
        phone = "1834 633",
        website = "https://www.donotgamble.org.hk/en/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Caritas Addicted Gamblers Counselling Centre",
        description = "\u660e\u611b\u5c0e\u8ce3\u670d\u52d9\u4e2d\u5fc3. Comprehensive gambling disorder treatment since 2003. Direct helpline and WhatsApp available.",
        phone = "2499 7828",
        website = "https://family.caritas.org.hk/eng/service05_cagcc",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Macau ──

    RegionHeader("Macau")
    ResourceCard(
        name = "24-Hour Gambling Counselling Hotline (Macau)",
        description = "Operated by S.K.H. Macau Social Service, commissioned by the Social Welfare Bureau (IAS). Professional counselling for gambling disorder, self-exclusion info and financial guidance.",
        phone = "2832 3998",
        website = "https://www.ias.gov.mo/en",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Philippines ──

    RegionHeader("Philippines")
    ResourceCard(
        name = "Casino Filipino RG Helpline (PAGCOR)",
        description = "Responsible gaming helpline operated by the Philippine Amusement and Gaming Corporation. Support and referrals to rehabilitation centres including Bridges of Hope and Life Change Recovery Center.",
        phone = "(02) 623 1869",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── India ──

    RegionHeader("India")
    ResourceCard(
        name = "Vandrevala Foundation Helpline",
        description = "Free 24/7 mental health and addiction support across India. Counselling for gambling addiction and related crisis. Multilingual support.",
        phone = "+91-9999-666-555",
        website = "https://www.vandrevalafoundation.com/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "iCALL \u2014 TISS Psychosocial Helpline",
        description = "Psychosocial helpline by the Tata Institute of Social Sciences, Mumbai. Counselling for addiction including gambling. Mon\u2013Sat 10\u201320h.",
        phone = "9152 987 821",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Hope Trust (Hyderabad)",
        description = "Residential rehab for gambling addiction combining CBT, psychological assessments and 12-step work. One of India\u2019s leading addiction treatment centres.",
        website = "https://hopetrustindia.com/",
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Malaysia ──

    RegionHeader("Malaysia")
    ResourceCard(
        name = "National Council on Problem Gambling Helpline (Malaysia)",
        description = "Confidential, professional 24/7 gambling support line operated by the Malaysian government.",
        phone = "1800-22-1968",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Singapore ──

    RegionHeader("Singapore")
    ResourceCard(
        name = "National Council on Problem Gambling (Singapore)",
        description = "Free helpline for anyone affected by gambling in Singapore. Counselling, self-exclusion support and family services.",
        phone = "1800-6-668-668",
        website = "https://www.ncpg.org.sg/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── South Africa ──

    RegionHeader("South Africa")
    ResourceCard(
        name = "National Responsible Gambling Programme",
        description = "Free 24/7 counselling for problem gambling in South Africa. Serves all nine provinces with phone counselling and treatment referrals.",
        phone = "0800 006 008",
        website = "https://www.responsiblegambling.co.za/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Kenya ──

    RegionHeader("Kenya")
    ResourceCard(
        name = "Responsible Gambling Kenya",
        description = "Free 24/7 support: one-on-one counselling, group therapy, family support and referrals to specialised treatment centres across Kenya.",
        phone = "0800 723 253",
        website = "https://www.responsiblegambling.or.ke/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NACADA Helpline (Kenya)",
        description = "National Authority for the Campaign Against Alcohol and Drug Abuse. Free, confidential addiction support including gambling.",
        phone = "0800 723 253",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Nigeria ──

    RegionHeader("Nigeria")
    ResourceCard(
        name = "Gamble Alert",
        description = "Independent non-profit advocating for responsible gambling in Africa. Education, training and awareness campaigns for young people across Nigerian states.",
        website = "https://gamblealert.org/",
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Germany ──

    RegionHeader("Germany")
    ResourceCard(
        name = "BZgA Beratungstelefon Gl\u00fccksspielsucht",
        description = "Bundeszentrale f\u00fcr gesundheitliche Aufkl\u00e4rung. Free, anonymous gambling addiction helpline. Mon\u2013Thu 10\u201322h, Fri\u2013Sun 10\u201318h. Online self-test at check-dein-spiel.de.",
        phone = "0800 1 37 27 00",
        website = "https://www.check-dein-spiel.de/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── France ──

    RegionHeader("France")
    ResourceCard(
        name = "Joueurs Info Service",
        description = "National helpline for gambling problems. Anonymous, confidential support 7 days a week, 8h\u201302h. Phone and online chat.",
        phone = "09 74 75 13 13",
        website = "https://www.joueurs-info-service.fr/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SOS Joueurs",
        description = "Association specialising in gambling addiction. Psychologists, lawyers and social workers provide phone consultations, therapy and group support. SELF online therapy program available.",
        phone = "09 69 39 55 12",
        website = "https://www.sosjoueurs.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Spain ──

    RegionHeader("Spain")
    ResourceCard(
        name = "FEJAR \u2014 Federaci\u00f3n Espa\u00f1ola de Jugadores de Azar Rehabilitados",
        description = "National network of gambling rehabilitation associations. Free, anonymous helpline staffed by specialists. In-person and online therapy across Spain.",
        phone = "900 200 225",
        website = "https://fejar.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Italy ──

    RegionHeader("Italy")
    ResourceCard(
        name = "Telefono Verde TVNGA \u2014 Istituto Superiore di Sanit\u00e0",
        description = "National gambling helpline run by the National Institute of Health. Expert psychologists provide personalised counselling. Mon\u2013Fri 10\u201316h. Accessible for deaf people via online form.",
        phone = "800 55 88 22",
        website = "https://www.iss.it/en/il-gioco-d-azzardo",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Portugal ──

    RegionHeader("Portugal")
    ResourceCard(
        name = "Linha 1414 \u2014 ICAD",
        description = "Institute for Addictive Behaviors and Dependencies (formerly SICAD). National helpline for gambling dependencies, open to gamblers, families and professionals.",
        phone = "1414",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Austria ──

    RegionHeader("Austria")
    ResourceCard(
        name = "Spielsuchthilfe Wien",
        description = "Outpatient treatment centre in Vienna. Free anonymous counselling, psychotherapy, psychiatric consultation and debt resolution advice. Weekdays 11\u201313h phone counselling.",
        phone = "+43 1 544 13 57",
        website = "https://www.spielsuchthilfe.at/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Switzerland ──

    RegionHeader("Switzerland")
    ResourceCard(
        name = "SOS Spielsucht / SOS Jeu Compulsif",
        description = "Intercantonal project of 17 German-speaking cantons. Free 24/7 anonymous helpline and online advice for gamblers and their loved ones.",
        phone = "0800 040 080",
        website = "https://www.sos-spielsucht.ch/en/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Sweden ──

    RegionHeader("Sweden")
    ResourceCard(
        name = "St\u00f6dlinjen",
        description = "Sweden\u2019s national gambling helpline. Free, confidential phone and chat support. Counsellors speak Swedish and English; interpreters in other languages available.",
        phone = "020-81 91 00",
        website = "https://stodlinjen.se/en",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Norway ──

    RegionHeader("Norway")
    ResourceCard(
        name = "Hjelpelinjen",
        description = "Anonymous gambling helpline run by Lotteritilsynet and Bl\u00e5 Kors. Weekdays 09\u201321h. Phone and anonymous chat. English-speaking staff available.",
        phone = "800 800 40",
        website = "https://hjelpelinjen.no/en/front-page/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Spillavhengighet Norge",
        description = "Gambling Addiction Norway. Helpline, FAQ and support resources for gambling addicts and their relatives.",
        website = "https://spillavhengighet.no/en/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Denmark ──

    RegionHeader("Denmark")
    ResourceCard(
        name = "StopSpillet",
        description = "Danish Gambling Authority helpline. Professional, independent and confidential counselling. Mon\u2013Thu 9\u201321h, Fri 9\u201317h. Phone and online chat at StopSpillet.dk.",
        phone = "+45 70 22 28 25",
        website = "https://www.stopspillet.dk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "ROFUS Self-Exclusion (Denmark)",
        description = "Danish national self-exclusion register. Block yourself from all Danish-licensed gambling sites and physical casinos. Managed by the Danish Gambling Authority.",
        website = "https://www.spillemyndigheden.dk/en/rofus",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Finland ──

    RegionHeader("Finland")
    ResourceCard(
        name = "Peluuri",
        description = "Finland\u2019s gambling helpline. Free, anonymous support by phone Mon\u2013Fri 12\u201318h, live chat Mon/Wed/Fri 12\u201315h. OmaPeluuri online peer support groups.",
        phone = "0800 100 101",
        website = "https://www.peluuri.fi/en",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Brazil ──

    RegionHeader("Brazil")
    ResourceCard(
        name = "PRO-AMJO \u2014 Hospital das Cl\u00ednicas USP",
        description = "Programa Ambulatorial do Jogo Patol\u00f3gico. National reference for gambling disorder treatment at the University of S\u00e3o Paulo. Psychiatric evaluation, CBT, group and family therapy.",
        phone = "+55 11 2661-6960",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Jogadores An\u00f4nimos (Brazil)",
        description = "Gamblers Anonymous Brazil. 27 groups throughout the country offering peer support based on the 12-step programme.",
        website = "https://www.jogadoresanonimos.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Argentina ──

    RegionHeader("Argentina")
    ResourceCard(
        name = "Jugadores An\u00f3nimos de Argentina",
        description = "Self-help groups for compulsive gambling. Headquarters in Buenos Aires. L\u00ednea de Vida helpline available.",
        phone = "+54 9 11 4412-6745",
        website = "https://jugadoresanonimos.org.ar/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Buenos Aires Province \u2014 Gambling Helpline",
        description = "Programa de Prevenci\u00f3n y Asistencia al Juego Compulsivo. Free, confidential 24/7 helpline for the province of Buenos Aires.",
        phone = "0800-444-4000",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Saber Jugar \u2014 Buenos Aires City",
        description = "Loter\u00eda de la Ciudad de Buenos Aires responsible gaming helpline. Orientation and support. Mon\u2013Fri 9\u201317h.",
        phone = "0800-666-6006",
        website = "https://www.saberjugar.gob.ar/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    // ── Mexico ──

    RegionHeader("Mexico")
    ResourceCard(
        name = "CONADIC \u2014 L\u00ednea de la Vida (Mexico)",
        description = "Comisi\u00f3n Nacional Contra las Adicciones. Free 24/7 helpline covering gambling and other addictions. National coverage across all Mexican states.",
        phone = "800 911 2000",
        website = "https://www.gob.mx/conadic",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "Tip: Ask your doctor (GP) for a referral to a psychologist or psychiatrist who specializes in gambling addiction. In many countries, treatment costs are partially or fully covered by public health insurance.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Medium,
        lineHeight = 18.sp,
    )
}

@Composable
private fun EnSelfExclusion(
    strings: com.steun.ui.localization.AppStrings,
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
        description = "National self-exclusion register for online gambling in Australia. Free, covers all licensed Australian operators.",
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
        description = "Blocks thousands of gambling sites and apps globally. Intentionally difficult to remove once installed. Available on Windows, Mac, iOS, and Android.",
        website = "https://gamban.com/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "TalkBanStop (UK)",
        description = "A combined approach: Talk to GamCare, Ban yourself with GAMSTOP, Stop with Gamban blocking software. Three organizations working together.",
        website = "https://www.talkbanstop.com/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "ROFUS (Denmark)",
        description = "Danish national self-exclusion register. Block yourself from all Danish-licensed online gambling sites and physical casinos. Managed by Spillemyndigheden.",
        website = "https://www.spillemyndigheden.dk/en/rofus",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "NCPG Casino Exclusion (Singapore)",
        description = "Apply for casino exclusion or visit limit orders through Singapore\u2019s National Council on Problem Gambling. Covers all casinos in Singapore.",
        website = "https://www.ncpg.org.sg/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnFinancialHelp(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "GamFin",
        description = "Financial counselors specializing in gambling-related debt. Non-judgmental, practical guidance for people whose finances have been affected by gambling.",
        website = "https://www.gamfin.org/",
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Foundation for Credit Counseling (US)",
        description = "Free or low-cost credit counseling. Debt Management Plans to organize repayment and lower interest. Offices across all 50 states.",
        website = "https://www.nfcc.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "StepChange (UK)",
        description = "Free, expert debt advice. Specialized in helping people with gambling-related financial problems. Online and phone services.",
        phone = "0800 138 1111",
        website = "https://www.stepchange.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "National Debt Helpline (Australia)",
        description = "Free financial counselling for Australians in financial difficulty, including gambling-related debt. Available across all states.",
        phone = "1800 007 007",
        website = "https://ndh.org.au/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Citizens Advice (UK)",
        description = "Free advice on debt, benefits and financial planning. Can help negotiate with creditors and find local support services.",
        website = "https://www.citizensadvice.org.uk/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

@Composable
private fun EnOnlineTherapy(
    strings: com.steun.ui.localization.AppStrings,
    uriHandler: androidx.compose.ui.platform.UriHandler,
) {
    ResourceCard(
        name = "Gambling Therapy",
        description = "Free online support including live helpline, peer support forums, personal recovery diaries, and self-help tools. Available in multiple languages worldwide.",
        website = "https://gamblingtherapy.org/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "SMART Recovery Online",
        description = "Free online meetings and resources using science-based tools. 4-point program: building motivation, coping with urges, managing thoughts, and living a balanced life.",
        website = "https://smartrecovery.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "GamCare Online Chat & Treatment (UK)",
        description = "Free online chat support and structured online treatment programs. NetLine offers real-time online chat with trained advisors.",
        website = "https://www.gamcare.org.uk/get-support/talk-to-us-now/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gamblers Anonymous Online Meetings",
        description = "Virtual GA meetings via Zoom, accessible worldwide. Multiple meetings daily covering different time zones. Same 12-step program as in-person meetings.",
        website = "https://gamblersanonymous.org/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "TalkBanStop (UK)",
        description = "Three-step online approach: Talk to a counselor (GamCare), Ban yourself from gambling sites (GAMSTOP), and Stop access with blocking software (Gamban).",
        website = "https://www.talkbanstop.com/",
        badges = listOf(strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
    Spacer(modifier = Modifier.height(8.dp))
    ResourceCard(
        name = "Gambling Help Online (Australia)",
        description = "Free 24/7 online chat and email support. Self-help modules covering understanding gambling, managing finances, and building a recovery plan.",
        website = "https://www.gamblinghelponline.org.au/",
        badges = listOf(strings.crisisAvailable247, strings.crisisFree),
        strings = strings,
        uriHandler = uriHandler,
    )
}

// ── Recovery Tips ──

@Composable
private fun RecoveryTips(strings: com.steun.ui.localization.AppStrings) {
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
