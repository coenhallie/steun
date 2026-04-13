package com.steun.ui.localization

import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class Language(val code: String, val displayName: String) {
    NL("nl", "Nederlands"),
    EN("en", "English"),
}

object LanguageManager {
    private val _language = MutableStateFlow(Language.NL)
    val language: StateFlow<Language> = _language.asStateFlow()

    fun setLanguage(language: Language) {
        _language.value = language
    }

    fun toggle() {
        _language.value = when (_language.value) {
            Language.NL -> Language.EN
            Language.EN -> Language.NL
        }
    }
}

val LocalStrings = compositionLocalOf { NlStrings }

fun stringsFor(language: Language): AppStrings = when (language) {
    Language.NL -> NlStrings
    Language.EN -> EnStrings
}

data class AppStrings(
    // Navigation
    val navHome: String,
    val navChats: String,
    val navProfile: String,

    // Home
    val goodMorning: String,
    val goodAfternoon: String,
    val goodEvening: String,
    val homeSubtitle: String,
    val homeQuote: String,
    val homeDailyReflection: String,
    val homeCrisisResources: String,
    val homeCrisisDescription: String,
    val homeViewResources: String,
    val homeProgressTitle: String,
    val homeProgressMessage: String,
    val homeTrackMood: String,

    // SOS Button
    val sosSupport: String,
    val sosImmediateIntervention: String,

    // Talk to Someone Button
    val talkToSomeone: String,
    val connectWithPeer: String,

    // Chat List
    val chatListTitle: String,
    val chatListSubtitle: String,
    val chatListFilterAll: String,
    val chatListFilterSupport: String,
    val chatListFilterChats: String,
    val chatListEmptyTitle: String,
    val chatListEmptyMessage: String,
    val chatListSosPlaceholder: String,
    val chatListChatPlaceholder: String,
    val chatListDeleteAction: String,
    val chatListDeletedSnackbar: String,
    val chatListDeletedUndo: String,

    // Chat Screen
    val chatPeerSupporter: String,
    val chatToday: String,
    val chatInputPlaceholder: String,
    val chatConversationEnded: String,

    // Quick Replies
    val quickReply1: String,
    val quickReply2: String,
    val quickReply3: String,
    val quickReply4: String,
    val quickReply5: String,

    // Message Bubble
    val bubblePhoneNumber: String,
    val bubbleTapToCall: String,
    val bubbleRead: String,
    val bubbleDelivered: String,

    // Random Match
    val randomFindingTitle: String,
    val randomFindingSubtitle: String,
    val randomEmptyTitle: String,
    val randomEmptyMessage: String,
    val randomGoBack: String,

    // SOS Finding
    val sosFindingTitle: String,
    val sosFindingSubtitle: String,
    val sosErrorMessage: String,
    val sosQuote: String,
    val sosSanctuaryNote: String,
    val sosSafeSpace: String,
    val sosSafeSpaceDesc: String,
    val sosExpertCare: String,
    val sosExpertCareDesc: String,
    val sosSwiftAction: String,
    val sosSwiftActionDesc: String,
    val sosEmergencyNotice: String,
    val sosCancelRequest: String,
    val sosCountdownTitle: String,
    val sosCountdownSubtitle: String,
    val sosSendNow: String,
    val sosNoHelpersTitle: String,
    val sosNoHelpersMessage: String,
    val sosGoBack: String,
    val sosDefaultMessage: String,

    // Welcome
    val welcomeHelpNow: String,
    val welcomeHeadingPrefix: String,
    val welcomeHeadingAccent: String,
    val welcomeSubtext: String,
    val welcomeGetStarted: String,
    val welcomeTrustBadges: String,

    // Auth
    val authJoinTitle: String,
    val authWelcomeBackTitle: String,
    val authJoinSubtitle: String,
    val authWelcomeBackSubtitle: String,
    val authUsername: String,
    val authUsernamePlaceholder: String,
    val authEmail: String,
    val authEmailPlaceholder: String,
    val authPassword: String,
    val authPasswordPlaceholder: String,
    val authCreateAccount: String,
    val authLogIn: String,
    val authAlreadyHaveAccount: String,
    val authDontHaveAccount: String,
    val authLogInLink: String,
    val authSignUpLink: String,
    val authPrivacy: String,
    val authTerms: String,
    val authSecurity: String,
    val authErrorInvalidCredentials: String,
    val authErrorGeneric: String,
    val authOrContinueWith: String,
    val authContinueWithGoogle: String,
    val authErrorGoogleSignIn: String,
    val authChooseUsernameTitle: String,
    val authChooseUsernameSubtitle: String,
    val authChooseUsernamePlaceholder: String,
    val authChooseUsernameContinue: String,
    val authChooseUsernameSkip: String,

    // Profile
    val profileCommunityGuardian: String,
    val profileImpact: String,
    val profilePeopleHelped: String,
    val profileSupport: String,
    val profileSosHandled: String,
    val profileCustomTags: String,
    val profileCustomTagsDesc: String,
    val profileManage: String,
    val profileDone: String,
    val profileAddTag: String,
    val profileNewTag: String,
    val profileEditProfile: String,
    val profileAboutCrisis: String,
    val profileLogOut: String,
    val profileSigningOut: String,

    // SOS Only toggle
    val profileSosOnly: String,
    val profileSosOnlyDesc: String,
    val profileSosOnlyNote: String,

    // Availability
    val profileAvailability: String,
    val profileAvailabilityDesc: String,
    val profileDaySunday: String,
    val profileDayMonday: String,
    val profileDayTuesday: String,
    val profileDayWednesday: String,
    val profileDayThursday: String,
    val profileDayFriday: String,
    val profileDaySaturday: String,

    // Privacy Policy
    val profilePrivacyPolicy: String,

    // Language toggle
    val profileLanguage: String,
    val profileLanguageDesc: String,

    // SOS Message
    val profileSosMessage: String,
    val profileSosMessageDesc: String,
    val profileSosMessagePlaceholder: String,

    // Crisis Resources Screen
    val crisisScreenTitle: String,
    val crisisScreenSubtitle: String,
    val crisisEmergencyTitle: String,
    val crisisEmergencyDesc: String,
    val crisisHelplinesTitle: String,
    val crisisOrganizationsTitle: String,
    val crisisSelfExclusionTitle: String,
    val crisisSelfExclusionDesc: String,
    val crisisFinancialHelpTitle: String,
    val crisisTipsTitle: String,
    val crisisCall: String,
    val crisisVisitWebsite: String,
    val crisisAvailable247: String,
    val crisisFree: String,
    val crisisBack: String,
    val crisisTipUrgeSurfing: String,
    val crisisTipUrgeSurfingDesc: String,
    val crisisTipDelay: String,
    val crisisTipDelayDesc: String,
    val crisisTipTriggers: String,
    val crisisTipTriggersDesc: String,
    val crisisTipDistortions: String,
    val crisisTipDistortionsDesc: String,
    val crisisTipReframe: String,
    val crisisTipReframeDesc: String,
    val crisisDisclaimer: String,

    // Regional & Online sections
    val crisisRegionalTitle: String,
    val crisisRegionalDesc: String,
    val crisisOnlineTitle: String,
    val crisisOnlineDesc: String,
)

val NlStrings = AppStrings(
    // Navigation
    navHome = "Home",
    navChats = "Berichten",
    navProfile = "Profiel",

    // Home
    goodMorning = "Goedemorgen.",
    goodAfternoon = "Goedemiddag.",
    goodEvening = "Goedenavond.",
    homeSubtitle = "Je staat er niet alleen voor — wij zijn er voor je.",
    homeQuote = "\u201CHerstel is er niet voor wie het nodig heeft, maar voor wie het wil. Elke kleine stap vooruit is vandaag een overwinning.\u201D",
    homeDailyReflection = "Dagelijkse Reflectie",
    homeCrisisResources = "Crisishulp",
    homeCrisisDescription = "Hulplijnen en professionele begeleiding, dag en nacht bereikbaar.",
    homeViewResources = "Bekijk hulpmiddelen",
    homeProgressTitle = "Je doet het goed",
    homeProgressMessage = "Je hebt deze week 4 keer contact gezocht. Ga zo door.",
    homeTrackMood = "Hoe voel\nje je?",

    // SOS Button
    sosSupport = "SOS Hulp",
    sosImmediateIntervention = "DIRECTE ONDERSTEUNING",

    // Talk to Someone Button
    talkToSomeone = "Praat met iemand",
    connectWithPeer = "PRAAT MET EEN LOTGENOOT",

    // Chat List
    chatListTitle = "Gesprekken",
    chatListSubtitle = "Je steunnetwerk, alles op \u00e9\u00e9n plek.",
    chatListFilterAll = "Alles",
    chatListFilterSupport = "Hulp",
    chatListFilterChats = "Chats",
    chatListEmptyTitle = "Je gesprekken verschijnen\nhier",
    chatListEmptyMessage = "Neem contact op wanneer je er klaar voor bent \u2014\ner is geen haast.",
    chatListSosPlaceholder = "Hulpgesprek",
    chatListChatPlaceholder = "Begin een gesprek",
    chatListDeleteAction = "Verwijder gesprek",
    chatListDeletedSnackbar = "Gesprek verwijderd",
    chatListDeletedUndo = "Ongedaan maken",

    // Chat Screen
    chatPeerSupporter = "ERVARINGSDESKUNDIGE",
    chatToday = "VANDAAG",
    chatInputPlaceholder = "Typ je bericht...",
    chatConversationEnded = "Dit gesprek is beëindigd",

    // Quick Replies
    quickReply1 = "Ik ben hier bij je",
    quickReply2 = "Je staat er niet alleen voor",
    quickReply3 = "Dat klinkt echt zwaar",
    quickReply4 = "Wat heb je nu nodig?",
    quickReply5 = "Haal even diep adem met mij",

    // Message Bubble
    bubblePhoneNumber = "Telefoonnummer",
    bubbleTapToCall = "Tik om te bellen",
    bubbleRead = "Gelezen",
    bubbleDelivered = "Bezorgd",

    // Random Match
    randomFindingTitle = "We zoeken iemand\nom mee te praten...",
    randomFindingSubtitle = "We verbinden je met iemand die het begrijpt",
    randomEmptyTitle = "Er is nog niemand\nbeschikbaar",
    randomEmptyMessage = "Probeer het zo opnieuw \u2014\ner is altijd iemand voor je.",
    randomGoBack = "Ga terug",

    // SOS Finding
    sosFindingTitle = "We zoeken iemand die\nom je geeft...",
    sosFindingSubtitle = "Houd vol, hulp is onderweg.",
    sosErrorMessage = "Probeer het opnieuw of bel de hulplijn hieronder.",
    sosQuote = "\u201CMoed is niet de afwezigheid van angst, maar de overwinning erop.\u201D",
    sosSanctuaryNote = "VEILIGE HAVEN",
    sosSafeSpace = "Veilige Omgeving",
    sosSafeSpaceDesc = "Je gesprek is anoniem en beveiligd. Hier ben je veilig.",
    sosExpertCare = "Ervaren Hulp",
    sosExpertCareDesc = "Onze vrijwilligers luisteren met begrip en zonder oordeel.",
    sosSwiftAction = "Snel Verbonden",
    sosSwiftActionDesc = "Meestal ben je binnen 45 seconden in gesprek.",
    sosEmergencyNotice = "BEL BIJ DIRECT LEVENSGEVAAR\nHET ALARMNUMMER 112.",
    sosCancelRequest = "Annuleer verzoek",
    sosCountdownTitle = "SOS wordt verstuurd\nover %d seconden",
    sosCountdownSubtitle = "Tik op annuleer als dit per ongeluk was.",
    sosSendNow = "Verstuur nu",
    sosNoHelpersTitle = "Er is op dit moment\nniemand beschikbaar",
    sosNoHelpersMessage = "Probeer het zo opnieuw —\ner is altijd iemand voor je.",
    sosGoBack = "Ga terug",
    sosDefaultMessage = "Ik heb nu ondersteuning nodig",

    // Welcome
    welcomeHelpNow = "Ik heb nu hulp nodig",
    welcomeHeadingPrefix = "Je hebt al\nde ",
    welcomeHeadingAccent = "dappere\nstap gezet.",
    welcomeSubtext = "Een warme gemeenschap van mensen die het echt begrijpen. Praat met iemand wanneer jij daar klaar voor bent \u2014 zonder oordeel, alleen steun.",
    welcomeGetStarted = "Aan de slag",
    welcomeTrustBadges = "VEILIG  \u2022  PRIV\u00c9  \u2022  ANONIEM",

    // Auth
    authJoinTitle = "Sluit je aan.",
    authWelcomeBackTitle = "Welkom terug.",
    authJoinSubtitle = "Vul je gegevens in om een account aan te maken.",
    authWelcomeBackSubtitle = "Log in om verder te gaan waar je gebleven was.",
    authUsername = "GEBRUIKERSNAAM",
    authUsernamePlaceholder = "curated_mind",
    authEmail = "E-MAILADRES",
    authEmailPlaceholder = "email@voorbeeld.nl",
    authPassword = "WACHTWOORD",
    authPasswordPlaceholder = "Min. 6 tekens",
    authCreateAccount = "Account aanmaken",
    authLogIn = "Inloggen",
    authAlreadyHaveAccount = "Heb je al een account?  ",
    authDontHaveAccount = "Nog geen account?  ",
    authLogInLink = "Inloggen",
    authSignUpLink = "Registreren",
    authPrivacy = "PRIVACY",
    authTerms = "VOORWAARDEN",
    authSecurity = "BEVEILIGING",
    authErrorInvalidCredentials = "E-mailadres of wachtwoord is onjuist.",
    authErrorGeneric = "Er ging iets mis. Probeer het opnieuw.",
    authOrContinueWith = "of ga verder met",
    authContinueWithGoogle = "Doorgaan met Google",
    authErrorGoogleSignIn = "Inloggen met Google is mislukt. Probeer het opnieuw.",
    authChooseUsernameTitle = "Kies een gebruikersnaam.",
    authChooseUsernameSubtitle = "Je identiteit blijft anoniem. Kies een naam die bij je past.",
    authChooseUsernamePlaceholder = "Bijv. NachtUil42",
    authChooseUsernameContinue = "Doorgaan",
    authChooseUsernameSkip = "Anoniem blijven",

    // Profile
    profileCommunityGuardian = "STEUNPILAAR",
    profileImpact = "IMPACT",
    profilePeopleHelped = "Mensen geholpen via chat",
    profileSupport = "HULP",
    profileSosHandled = "SOS-verzoeken beantwoord",
    profileCustomTags = "Snelle reacties",
    profileCustomTagsDesc = "Veelgebruikte berichten om sneller te reageren",
    profileManage = "Beheer",
    profileDone = "Klaar",
    profileAddTag = "Tag toevoegen",
    profileNewTag = "Nieuwe tag...",
    profileEditProfile = "Profiel bewerken",
    profileAboutCrisis = "Over ons & Crisishulp",
    profileLogOut = "UITLOGGEN",
    profileSigningOut = "UITLOGGEN...",

    // SOS Only toggle
    profileSosOnly = "Alleen SOS-verzoeken",
    profileSosOnlyDesc = "Je wordt niet gekoppeld aan chatverzoeken",
    profileSosOnlyNote = "SOS-verzoeken negeren je beschikbaarheidsrooster",

    // Availability
    profileAvailability = "Beschikbaarheid",
    profileAvailabilityDesc = "Kies op welke dagen je bereikbaar bent",
    profileDaySunday = "Zondag",
    profileDayMonday = "Maandag",
    profileDayTuesday = "Dinsdag",
    profileDayWednesday = "Woensdag",
    profileDayThursday = "Donderdag",
    profileDayFriday = "Vrijdag",
    profileDaySaturday = "Zaterdag",

    // Privacy Policy
    profilePrivacyPolicy = "Privacybeleid",

    // Language toggle
    profileLanguage = "Taal",
    profileLanguageDesc = "Wissel tussen Nederlands en Engels",

    // SOS Message
    profileSosMessage = "SOS Bericht",
    profileSosMessageDesc = "Dit bericht wordt automatisch verzonden als je op SOS drukt",
    profileSosMessagePlaceholder = "Bijv. Bel me alsjeblieft op +31 6 1234 5678",

    // Crisis Resources Screen
    crisisScreenTitle = "Hulpbronnen",
    crisisScreenSubtitle = "Hulplijnen, organisaties en tips voor je herstel.",
    crisisEmergencyTitle = "Noodgevallen",
    crisisEmergencyDesc = "Bel bij direct levensgevaar altijd 112.",
    crisisHelplinesTitle = "Hulplijnen",
    crisisOrganizationsTitle = "Organisaties & Steun",
    crisisSelfExclusionTitle = "Zelfuitsluiting",
    crisisSelfExclusionDesc = "Sluit jezelf uit van goksites en casino\u2019s.",
    crisisFinancialHelpTitle = "Financi\u00eble hulp",
    crisisTipsTitle = "Hersteltips",
    crisisCall = "Bel",
    crisisVisitWebsite = "Website",
    crisisAvailable247 = "24/7 bereikbaar",
    crisisFree = "Gratis",
    crisisBack = "Terug",
    crisisTipUrgeSurfing = "Drangbeheersing",
    crisisTipUrgeSurfingDesc = "Een gokdrang duurt meestal maximaal 30 minuten. Herken de drang zonder oordeel, adem diep in (4 tellen), benoem het gevoel hardop, observeer waar je het voelt in je lichaam, en wacht tot het zakt.",
    crisisTipDelay = "Uitstel-techniek",
    crisisTipDelayDesc = "Wacht 15\u201330 minuten voor je handelt bij een drang. Bel iemand, ga wandelen, of doe een geplande activiteit. De meeste drang zakt binnen deze periode.",
    crisisTipTriggers = "Triggers herkennen",
    crisisTipTriggersDesc = "Ken je triggers: stress, verveling, eenzaamheid, langs een casino lopen, gokadvertenties, of een salaris ontvangen. Vermijd risicovolle situaties en bouw alternatieve activiteiten op.",
    crisisTipDistortions = "Denkfouten herkennen",
    crisisTipDistortionsDesc = "Veelvoorkomende denkfouten: \u201Cik ben aan de beurt om te winnen\u201D (gokkersdrogreden), \u201Cik had bijna gewonnen\u201D (bijna-winst effect), en alleen winst onthouden maar verlies vergeten (selectief geheugen).",
    crisisTipReframe = "Gedachten herformuleren",
    crisisTipReframeDesc = "\u201CIk moet mijn verlies terugwinnen\u201D \u2192 \u201CVerder gokken vergroot alleen mijn verlies.\u201D \u201CNog \u00e9\u00e9n keer\u201D \u2192 \u201CVoor mij bestaat \u2018nog \u00e9\u00e9n keer\u2019 niet.\u201D",
    crisisDisclaimer = "Informatie is zorgvuldig samengesteld maar kan wijzigen. Controleer websites voor actuele gegevens.",

    // Regional & Online sections
    crisisRegionalTitle = "Regionale Verslavingszorg",
    crisisRegionalDesc = "Vind hulp bij jou in de buurt, per provincie.",
    crisisOnlineTitle = "Online Hulp & Therapie",
    crisisOnlineDesc = "Digitale programma\u2019s en zelfhulp, altijd beschikbaar.",
)

val EnStrings = AppStrings(
    // Navigation
    navHome = "Home",
    navChats = "Chats",
    navProfile = "Profile",

    // Home
    goodMorning = "Good morning.",
    goodAfternoon = "Good afternoon.",
    goodEvening = "Good evening.",
    homeSubtitle = "You're not alone — we're here for you.",
    homeQuote = "\u201CRecovery is not for people who need it, it\u2019s for people who want it. Every small step forward is a victory today.\u201D",
    homeDailyReflection = "Daily Reflection",
    homeCrisisResources = "Crisis Resources",
    homeCrisisDescription = "Access 24/7 helplines and professional guidance curated for your journey.",
    homeViewResources = "View Resources",
    homeProgressTitle = "Your progress is showing",
    homeProgressMessage = "You\u2019ve reached out 4 times this week. Keep the momentum going.",
    homeTrackMood = "Track\nMood",

    // SOS Button
    sosSupport = "SOS Support",
    sosImmediateIntervention = "IMMEDIATE INTERVENTION",

    // Talk to Someone Button
    talkToSomeone = "Talk to Someone",
    connectWithPeer = "CONNECT WITH A PEER",

    // Chat List
    chatListTitle = "Conversations",
    chatListSubtitle = "Your support network, all in one place.",
    chatListFilterAll = "All",
    chatListFilterSupport = "Support",
    chatListFilterChats = "Chats",
    chatListEmptyTitle = "Your conversations will\nshow up here",
    chatListEmptyMessage = "Reach out whenever you're ready \u2014\nthere's no rush.",
    chatListSosPlaceholder = "Support conversation",
    chatListChatPlaceholder = "Start chatting",
    chatListDeleteAction = "Delete conversation",
    chatListDeletedSnackbar = "Conversation removed",
    chatListDeletedUndo = "Undo",

    // Chat Screen
    chatPeerSupporter = "PEER SUPPORTER",
    chatToday = "TODAY",
    chatInputPlaceholder = "Type your message...",
    chatConversationEnded = "This conversation has ended",

    // Quick Replies
    quickReply1 = "I'm right here with you",
    quickReply2 = "You're not alone in this",
    quickReply3 = "That sounds really tough",
    quickReply4 = "What do you need right now?",
    quickReply5 = "Take a deep breath with me",

    // Message Bubble
    bubblePhoneNumber = "Phone number",
    bubbleTapToCall = "Tap to call",
    bubbleRead = "Read",
    bubbleDelivered = "Delivered",

    // Random Match
    randomFindingTitle = "Finding someone\nto chat with...",
    randomFindingSubtitle = "Matching you with someone who understands",
    randomEmptyTitle = "Nobody's around\njust yet",
    randomEmptyMessage = "Try again in a little while \u2014\nthere's always someone here for you.",
    randomGoBack = "Go back",

    // SOS Finding
    sosFindingTitle = "Connecting you with\nsomeone who cares...",
    sosFindingSubtitle = "Hold tight, help is on the way.",
    sosErrorMessage = "Please try again or call the helpline below.",
    sosQuote = "\u201CCourage is not the absence of fear, but the triumph over it.\u201D",
    sosSanctuaryNote = "SANCTUARY NOTE",
    sosSafeSpace = "Safe Space",
    sosSafeSpaceDesc = "Encrypted and anonymous connection for your peace of mind.",
    sosExpertCare = "Expert Care",
    sosExpertCareDesc = "Our responders are trained in empathy and support.",
    sosSwiftAction = "Swift Action",
    sosSwiftActionDesc = "Average connection time is under 45 seconds.",
    sosEmergencyNotice = "IN AN IMMEDIATE LIFE-THREATENING EMERGENCY,\nPLEASE CALL YOUR LOCAL EMERGENCY SERVICES.",
    sosCancelRequest = "Cancel Request",
    sosCountdownTitle = "SOS will be sent\nin %d seconds",
    sosCountdownSubtitle = "Tap cancel if this was accidental.",
    sosSendNow = "Send now",
    sosNoHelpersTitle = "Nobody's available\nright now",
    sosNoHelpersMessage = "Try again in a little while —\nthere's always someone here for you.",
    sosGoBack = "Go back",
    sosDefaultMessage = "I need support right now",

    // Welcome
    welcomeHelpNow = "I need help now",
    welcomeHeadingPrefix = "You've already\ntaken the ",
    welcomeHeadingAccent = "brave\nstep.",
    welcomeSubtext = "A caring community of people who truly understand. Reach out anytime \u2014 no judgement, just support.",
    welcomeGetStarted = "Get Started",
    welcomeTrustBadges = "SAFE  \u2022  PRIVATE  \u2022  ANONYMOUS",

    // Auth
    authJoinTitle = "Join the community.",
    authWelcomeBackTitle = "Welcome back.",
    authJoinSubtitle = "Enter your details to create your account.",
    authWelcomeBackSubtitle = "Sign in to continue where you left off.",
    authUsername = "USERNAME",
    authUsernamePlaceholder = "curated_mind",
    authEmail = "EMAIL ADDRESS",
    authEmailPlaceholder = "email@example.com",
    authPassword = "PASSWORD",
    authPasswordPlaceholder = "Min. 6 characters",
    authCreateAccount = "Create Account",
    authLogIn = "Log In",
    authAlreadyHaveAccount = "Already have an account?  ",
    authDontHaveAccount = "Don't have an account?  ",
    authLogInLink = "Log in",
    authSignUpLink = "Sign up",
    authPrivacy = "PRIVACY",
    authTerms = "TERMS",
    authSecurity = "SECURITY",
    authErrorInvalidCredentials = "Incorrect email or password.",
    authErrorGeneric = "Something went wrong. Please try again.",
    authOrContinueWith = "or continue with",
    authContinueWithGoogle = "Continue with Google",
    authErrorGoogleSignIn = "Google sign-in failed. Please try again.",
    authChooseUsernameTitle = "Choose a username.",
    authChooseUsernameSubtitle = "Your identity stays anonymous. Pick a name that suits you.",
    authChooseUsernamePlaceholder = "E.g. NightOwl42",
    authChooseUsernameContinue = "Continue",
    authChooseUsernameSkip = "Stay anonymous",

    // Profile
    profileCommunityGuardian = "COMMUNITY GUARDIAN",
    profileImpact = "IMPACT",
    profilePeopleHelped = "People Helped in Chat",
    profileSupport = "SUPPORT",
    profileSosHandled = "SOS Requests Handled",
    profileCustomTags = "Custom Quick Tags",
    profileCustomTagsDesc = "Frequent responses for faster support",
    profileManage = "Manage",
    profileDone = "Done",
    profileAddTag = "Add Tag",
    profileNewTag = "New tag...",
    profileEditProfile = "Edit Profile",
    profileAboutCrisis = "About & Crisis Resources",
    profileLogOut = "LOG OUT",
    profileSigningOut = "SIGNING OUT...",

    // SOS Only toggle
    profileSosOnly = "Only receive SOS requests",
    profileSosOnlyDesc = "You won't be matched with random chat requests",
    profileSosOnlyNote = "SOS requests bypass your schedule",

    // Availability
    profileAvailability = "Availability",
    profileAvailabilityDesc = "Choose which days you're available",
    profileDaySunday = "Sunday",
    profileDayMonday = "Monday",
    profileDayTuesday = "Tuesday",
    profileDayWednesday = "Wednesday",
    profileDayThursday = "Thursday",
    profileDayFriday = "Friday",
    profileDaySaturday = "Saturday",

    // Privacy Policy
    profilePrivacyPolicy = "Privacy Policy",

    // Language toggle
    profileLanguage = "Language",
    profileLanguageDesc = "Switch between Dutch and English",

    // SOS Message
    profileSosMessage = "SOS Message",
    profileSosMessageDesc = "This message is automatically sent when you press SOS",
    profileSosMessagePlaceholder = "E.g. Please call me at +31 6 1234 5678",

    // Crisis Resources Screen
    crisisScreenTitle = "Resources",
    crisisScreenSubtitle = "Helplines, organizations and tips for your recovery.",
    crisisEmergencyTitle = "Emergency",
    crisisEmergencyDesc = "In a life-threatening emergency, always call your local emergency services.",
    crisisHelplinesTitle = "Helplines",
    crisisOrganizationsTitle = "Organizations & Support",
    crisisSelfExclusionTitle = "Self-Exclusion",
    crisisSelfExclusionDesc = "Block yourself from gambling sites and casinos.",
    crisisFinancialHelpTitle = "Financial Help",
    crisisTipsTitle = "Recovery Tips",
    crisisCall = "Call",
    crisisVisitWebsite = "Website",
    crisisAvailable247 = "Available 24/7",
    crisisFree = "Free",
    crisisBack = "Back",
    crisisTipUrgeSurfing = "Urge Surfing",
    crisisTipUrgeSurfingDesc = "Gambling urges typically last 30 minutes at most. Notice the urge without judgment, breathe deeply (inhale 4 counts), name the feeling out loud, observe where you feel it in your body, and wait for it to pass.",
    crisisTipDelay = "Delay Technique",
    crisisTipDelayDesc = "When you feel an urge, commit to waiting 15\u201330 minutes before acting. Call someone, go for a walk, or do a planned activity. Most urges weaken significantly during this period.",
    crisisTipTriggers = "Know Your Triggers",
    crisisTipTriggersDesc = "Common triggers: stress, boredom, loneliness, passing a casino, seeing gambling ads, or receiving a paycheck. Avoid high-risk situations and build alternative activities.",
    crisisTipDistortions = "Spot Cognitive Distortions",
    crisisTipDistortionsDesc = "Watch for: \u201CI\u2019m due for a win\u201D (gambler\u2019s fallacy), \u201CI almost won\u201D (near-miss effect), and remembering wins but forgetting losses (selective memory).",
    crisisTipReframe = "Reframe Your Thoughts",
    crisisTipReframeDesc = "\u201CI need to win back my money\u201D \u2192 \u201CGambling more only increases my losses.\u201D \u201CJust one more bet\u201D \u2192 \u201CThere\u2019s no such thing as just one more bet for me.\u201D",
    crisisDisclaimer = "Information is carefully compiled but may change. Please check websites for current details.",

    // Regional & Online sections
    crisisRegionalTitle = "Regional Support",
    crisisRegionalDesc = "Find specialized help near you, by region.",
    crisisOnlineTitle = "Online Help & Therapy",
    crisisOnlineDesc = "Digital programs and self-help, available anytime.",
)
