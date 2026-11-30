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
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.home.FriendItem
import ru.ttravel.app.ui.home.HomeScreen
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.onboarding.OnboardingAvatarScreen
import ru.ttravel.app.ui.onboarding.OnboardingGuideScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen
import ru.ttravel.app.ui.trips.CreateTripScreen
import ru.ttravel.app.ui.trips.SelectCountryScreen
import ru.ttravel.app.ui.trips.SelectDatesScreen

private enum class AppRoute {
    ONBOARDING_WELCOME,
    ONBOARDING_AVATAR,
    ONBOARDING_GUIDE,
    HOME,
    CREATE_TRIP,
    SELECT_COUNTRY,
    SELECT_DATES,
    QR_SCANNER
}

@Composable
fun App() {
    var currentRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var previousRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var selectedAvatar by remember { mutableStateOf(AvatarPreset.MALE) }
    var selectedHomeTab by remember { mutableStateOf(0) }
    var tripTitle by remember { mutableStateOf("") }
    var tripBudgetText by remember { mutableStateOf("") }
    var tripCountry by remember { mutableStateOf<CountryDto?>(null) }
    var tripPeriodDisplay by remember { mutableStateOf("") }
    var tripStartDate by remember { mutableStateOf("") }
    var tripEndDate by remember { mutableStateOf("") }
    val friends = remember { mutableStateListOf<FriendItem>() }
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
                repository = repository,
                selectedTab = selectedHomeTab,
                onSelectTab = { selectedHomeTab = it },
                onScanQrClick = {
                    previousRoute = AppRoute.HOME
                    currentRoute = AppRoute.QR_SCANNER
                },
                onOrganizeTripClick = {
                    currentRoute = AppRoute.CREATE_TRIP
                }
            )

            AppRoute.CREATE_TRIP -> CreateTripScreen(
                repository = repository,
                title = tripTitle,
                onTitleChange = { tripTitle = it },
                budgetText = tripBudgetText,
                onBudgetChange = { tripBudgetText = it },
                selectedCountry = tripCountry,
                selectedPeriodDisplay = tripPeriodDisplay,
                startDate = tripStartDate,
                endDate = tripEndDate,
                onBackClick = { currentRoute = AppRoute.HOME },
                onOpenCountryPicker = { currentRoute = AppRoute.SELECT_COUNTRY },
                onOpenDatesPicker = { currentRoute = AppRoute.SELECT_DATES },
                onTripCreated = {
                    tripTitle = ""
                    tripBudgetText = ""
                    tripCountry = null
                    tripPeriodDisplay = ""
                    tripStartDate = ""
                    tripEndDate = ""
                    selectedHomeTab = 1
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.SELECT_COUNTRY -> SelectCountryScreen(
                repository = repository,
                onBackClick = { currentRoute = AppRoute.CREATE_TRIP },
                onCountrySelected = { country ->
                    tripCountry = country
                    currentRoute = AppRoute.CREATE_TRIP
                }
            )

            AppRoute.SELECT_DATES -> SelectDatesScreen(
                initialStartDate = tripStartDate,
                initialEndDate = tripEndDate,
                onBackClick = { currentRoute = AppRoute.CREATE_TRIP },
                onDatesSelected = { display, start, end ->
                    tripPeriodDisplay = display
                    tripStartDate = start
                    tripEndDate = end
                    currentRoute = AppRoute.CREATE_TRIP
                }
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
