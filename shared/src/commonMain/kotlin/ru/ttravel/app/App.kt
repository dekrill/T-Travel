package ru.ttravel.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.cards.SelectTravelCardScreen
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.home.FriendItem
import ru.ttravel.app.ui.home.HomeScreen
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.onboarding.OnboardingAvatarScreen
import ru.ttravel.app.ui.onboarding.OnboardingGuideScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen

private enum class AppRoute {
    ONBOARDING_WELCOME,
    ONBOARDING_AVATAR,
    ONBOARDING_GUIDE,
    HOME,
    QR_SCANNER,
    SELECT_CARD
}

@Composable
fun App() {
    var currentRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var previousRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var selectedAvatar by remember { mutableStateOf(AvatarPreset.MALE) }
    val friends = remember { mutableStateListOf<FriendItem>() }
    val cards = remember { mutableStateListOf<CardDto>() }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    val repository = remember { TTravelRepository() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (repository.isBackendConfigured) {
            repository.ensureSignedIn(
                defaultName = "Кирилл",
                avatarPreset = selectedAvatar.name.lowercase()
            ).onSuccess {
                repository.syncPendingQueue()
                repository.fetchFriends().onSuccess { remoteFriends ->
                    remoteFriends.forEach { profile ->
                        if (friends.none { it.name == profile.name }) {
                            friends.add(
                                FriendItem(
                                    name = profile.name,
                                    subtitle = "В друзьях",
                                    hat = CountryHat.VIETNAM
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    TTravelTheme {
        when (currentRoute) {
            AppRoute.ONBOARDING_WELCOME -> OnboardingScreen(
                userName = "Кирилл",
                onInterestingClick = { currentRoute = AppRoute.ONBOARDING_AVATAR },
                onScanQrClick = {
                    previousRoute = AppRoute.ONBOARDING_WELCOME
                    currentRoute = AppRoute.QR_SCANNER
                }
            )

            AppRoute.ONBOARDING_AVATAR -> OnboardingAvatarScreen(
                selectedAvatar = selectedAvatar,
                onSelectAvatar = { selectedAvatar = it },
                onBackClick = { currentRoute = AppRoute.ONBOARDING_WELCOME },
                onNextClick = { currentRoute = AppRoute.ONBOARDING_GUIDE }
            )

            AppRoute.ONBOARDING_GUIDE -> OnboardingGuideScreen(
                onBackClick = { currentRoute = AppRoute.ONBOARDING_AVATAR },
                onFinishClick = {
                    coroutineScope.launch {
                        repository.updateProfile(
                            name = "Кирилл",
                            avatarPreset = selectedAvatar.name.lowercase()
                        )
                    }
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.HOME -> HomeScreen(
                userName = "Кирилл",
                avatarPreset = selectedAvatar,
                friends = friends,
                onScanQrClick = {
                    previousRoute = AppRoute.HOME
                    currentRoute = AppRoute.QR_SCANNER
                },
                onAddCardClick = {
                    if (repository.isBackendConfigured && cards.isEmpty()) {
                        coroutineScope.launch {
                            repository.fetchCards().onSuccess { remoteCards ->
                                cards.clear()
                                if (remoteCards.isNotEmpty()) {
                                    cards.addAll(remoteCards)
                                } else {
                                    cards.addAll(demoCards())
                                }
                            }.onFailure {
                                if (cards.isEmpty()) cards.addAll(demoCards())
                            }
                        }
                    } else if (cards.isEmpty()) {
                        cards.addAll(demoCards())
                    }
                    currentRoute = AppRoute.SELECT_CARD
                }
            )

            AppRoute.SELECT_CARD -> SelectTravelCardScreen(
                cards = cards,
                initialSelectedCardId = selectedCardId,
                onBackClick = { currentRoute = AppRoute.HOME },
                onConfirmCardClick = { card ->
                    selectedCardId = card.id ?: card.last4
                    currentRoute = AppRoute.HOME
                },
                onCreateTravelCardClick = { currentRoute = AppRoute.HOME }
            )

            AppRoute.QR_SCANNER -> QrScannerScreen(
                onBackClick = { currentRoute = previousRoute },
                onJoinTripByCode = { code ->
                    val trimmed = code.trim()
                    if (repository.isBackendConfigured && trimmed.length == 6) {
                        coroutineScope.launch {
                            repository.addFriendByCode(trimmed).onSuccess { profile ->
                                if (profile != null && friends.none { it.name == profile.name }) {
                                    friends.add(
                                        FriendItem(
                                            name = profile.name,
                                            subtitle = "Добавлен в друзья по QR",
                                            hat = CountryHat.VIETNAM
                                        )
                                    )
                                }
                            }.onFailure {
                                repository.joinTripByCode(trimmed)
                            }
                        }
                    } else {
                        val friendName = trimmed.take(18)
                        if (friends.none { it.name == friendName }) {
                            friends.add(
                                FriendItem(
                                    name = friendName,
                                    subtitle = "Добавлен в друзья по QR",
                                    hat = CountryHat.VIETNAM
                                )
                            )
                        }
                    }
                    currentRoute = AppRoute.HOME
                }
            )
        }
    }
}

private fun demoCards(): List<CardDto> = listOf(
    CardDto(
        id = "demo-1",
        userId = "demo",
        title = "Black",
        last4 = "2846",
        cardStyle = "black",
        balanceKopecks = 0L
    ),
    CardDto(
        id = "demo-2",
        userId = "demo",
        title = "Дебетовая карта",
        last4 = "2373",
        cardStyle = "debit",
        balanceKopecks = 12036L
    ),
    CardDto(
        id = "demo-3",
        userId = "demo",
        title = "Деньги",
        last4 = "9701",
        cardStyle = "money",
        balanceKopecks = 12036L
    )
)
