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
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.cards.SelectTravelCardScreen
import ru.ttravel.app.ui.cards.TravelCardDesign
import ru.ttravel.app.ui.cards.TravelCardDesignScreen
import ru.ttravel.app.ui.cards.TravelCardIssuedScreen
import ru.ttravel.app.ui.cards.TravelCardRecipientScreen
import ru.ttravel.app.ui.cards.TravelCardTypeScreen
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.home.FriendItem
import ru.ttravel.app.ui.home.HomeScreen
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.onboarding.OnboardingAvatarScreen
import ru.ttravel.app.ui.onboarding.OnboardingGuideScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen
import ru.ttravel.app.ui.trips.AllWorldCountries
import ru.ttravel.app.ui.trips.CalendarDate
import ru.ttravel.app.ui.trips.CreateTripScreen
import ru.ttravel.app.ui.trips.EditTripScreen
import ru.ttravel.app.ui.trips.SelectCountryScreen
import ru.ttravel.app.ui.trips.SelectDatesScreen
import ru.ttravel.app.ui.trips.TripDetailScreen

private enum class AppRoute {
    ONBOARDING_WELCOME,
    ONBOARDING_AVATAR,
    ONBOARDING_GUIDE,
    HOME,
    CREATE_TRIP,
    TRIP_DETAIL,
    EDIT_TRIP,
    SELECT_COUNTRY,
    SELECT_DATES,
    QR_SCANNER,
    SELECT_CARD,
    CARD_RECIPIENT,
    CARD_TYPE,
    CARD_DESIGN,
    CARD_ISSUED
}

@Composable
fun App() {
    var currentRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var previousRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var pickerReturnRoute by remember { mutableStateOf(AppRoute.CREATE_TRIP) }
    var selectedAvatar by remember { mutableStateOf(AvatarPreset.MALE) }
    var selectedHomeTab by remember { mutableStateOf(0) }
    var tripsRefreshKey by remember { mutableStateOf(0) }
    var tripDetailRefreshKey by remember { mutableStateOf(0) }

    // Черновик создания поездки
    var tripTitle by remember { mutableStateOf("") }
    var tripBudgetText by remember { mutableStateOf("") }
    var tripCountry by remember { mutableStateOf<CountryDto?>(null) }
    var tripPeriodDisplay by remember { mutableStateOf("") }
    var tripStartDate by remember { mutableStateOf("") }
    var tripEndDate by remember { mutableStateOf("") }
    var tripCoverBytes by remember { mutableStateOf<ByteArray?>(null) }

    // Выбранная поездка и черновик её редактирования
    var selectedTrip by remember { mutableStateOf<TripDto?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editBudgetText by remember { mutableStateOf("") }
    var editCountry by remember { mutableStateOf<CountryDto?>(null) }
    var editPeriodDisplay by remember { mutableStateOf("") }
    var editStartDate by remember { mutableStateOf("") }
    var editEndDate by remember { mutableStateOf("") }
    var editCoverBytes by remember { mutableStateOf<ByteArray?>(null) }

    val friends = remember { mutableStateListOf<FriendItem>() }
    var currentUserProfile by remember { mutableStateOf<UserProfileDto?>(null) }
    val cards = remember { mutableStateListOf<CardDto>() }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var selectedCard by remember { mutableStateOf<CardDto?>(null) }
    var selectedNewCardDesign by remember { mutableStateOf(TravelCardDesign.METAL) }
    val repository = remember { TTravelRepository() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        if (repository.isBackendConfigured) {
            repository.ensureSignedIn(
                defaultName = "Кирилл",
                avatarPreset = selectedAvatar.name.lowercase()
            ).onSuccess { profile ->
                currentUserProfile = profile
                repository.syncPendingQueue()
                tripsRefreshKey++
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
                userName = currentUserProfile?.name ?: "Кирилл",
                avatarPreset = selectedAvatar,
                friends = friends,
                repository = repository,
                userInviteCode = currentUserProfile?.inviteCode,
                selectedTab = selectedHomeTab,
                onSelectTab = { selectedHomeTab = it },
                tripsRefreshKey = tripsRefreshKey,
                onTripClick = { trip ->
                    selectedTrip = trip
                    currentRoute = AppRoute.TRIP_DETAIL
                },
                onFriendAdded = { profile ->
                    if (friends.none { it.name == profile.name }) {
                        friends.add(
                            FriendItem(
                                name = profile.name,
                                subtitle = "В друзьях",
                                hat = CountryHat.VIETNAM
                            )
                        )
                    }
                },
                selectedCard = selectedCard,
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
                coverBytes = tripCoverBytes,
                onCoverBytesChange = { tripCoverBytes = it },
                onBackClick = { currentRoute = AppRoute.HOME },
                onOpenCountryPicker = {
                    pickerReturnRoute = AppRoute.CREATE_TRIP
                    currentRoute = AppRoute.SELECT_COUNTRY
                },
                onOpenDatesPicker = {
                    pickerReturnRoute = AppRoute.CREATE_TRIP
                    currentRoute = AppRoute.SELECT_DATES
                },
                onScanQrClick = {
                    previousRoute = AppRoute.CREATE_TRIP
                    currentRoute = AppRoute.QR_SCANNER
                },
                onTripCreated = {
                    tripTitle = ""
                    tripBudgetText = ""
                    tripCountry = null
                    tripPeriodDisplay = ""
                    tripStartDate = ""
                    tripEndDate = ""
                    tripCoverBytes = null
                    tripsRefreshKey++
                    selectedHomeTab = 1
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.TRIP_DETAIL -> {
                val activeTrip = selectedTrip
                if (activeTrip == null) {
                    currentRoute = AppRoute.HOME
                } else {
                    TripDetailScreen(
                        trip = activeTrip,
                        repository = repository,
                        refreshKey = tripDetailRefreshKey,
                        onBackClick = {
                            selectedHomeTab = 1
                            currentRoute = AppRoute.HOME
                        },
                        onTripUpdated = { updated ->
                            selectedTrip = updated
                            tripsRefreshKey++
                            tripDetailRefreshKey++
                        },
                        onEditTripClick = {
                            editTitle = activeTrip.title
                            editBudgetText = activeTrip.budgetKopecks?.let { (it / 100L).toString() } ?: ""
                            val matchedCountry = AllWorldCountries.firstOrNull {
                                it.code.equals(activeTrip.countryCode, ignoreCase = true)
                            }
                            editCountry = matchedCountry?.let {
                                CountryDto(code = it.code, name = it.name, currencyCode = it.currencyCode)
                            } ?: CountryDto(code = activeTrip.countryCode, name = activeTrip.countryCode, currencyCode = "RUB")
                            editStartDate = activeTrip.startDate
                            editEndDate = activeTrip.endDate
                            val s = CalendarDate.parseIsoOrNull(activeTrip.startDate)
                            val e = CalendarDate.parseIsoOrNull(activeTrip.endDate)
                            editPeriodDisplay = if (s != null && e != null) {
                                "${s.toShortDisplay()} – ${e.toShortDisplay()}"
                            } else {
                                "${activeTrip.startDate} – ${activeTrip.endDate}"
                            }
                            editCoverBytes = null
                            currentRoute = AppRoute.EDIT_TRIP
                        },
                        onSelectBottomTab = { tab ->
                            selectedHomeTab = tab
                            currentRoute = AppRoute.HOME
                        }
                    )
                }
            }

            AppRoute.EDIT_TRIP -> EditTripScreen(
                trip = selectedTrip,
                repository = repository,
                title = editTitle,
                onTitleChange = { editTitle = it },
                budgetText = editBudgetText,
                onBudgetChange = { editBudgetText = it },
                selectedCountry = editCountry,
                selectedPeriodDisplay = editPeriodDisplay,
                startDate = editStartDate,
                endDate = editEndDate,
                coverBytes = editCoverBytes,
                onCoverBytesChange = { editCoverBytes = it },
                onBackClick = {
                    editCoverBytes = null
                    currentRoute = AppRoute.TRIP_DETAIL
                },
                onOpenCountryPicker = {
                    pickerReturnRoute = AppRoute.EDIT_TRIP
                    currentRoute = AppRoute.SELECT_COUNTRY
                },
                onOpenDatesPicker = {
                    pickerReturnRoute = AppRoute.EDIT_TRIP
                    currentRoute = AppRoute.SELECT_DATES
                },
                onScanQrClick = {
                    previousRoute = AppRoute.EDIT_TRIP
                    currentRoute = AppRoute.QR_SCANNER
                },
                onTripCoverUpdated = { updatedTrip ->
                    selectedTrip = updatedTrip
                    tripsRefreshKey++
                    tripDetailRefreshKey++
                },
                onTripSaved = { updatedTrip ->
                    editCoverBytes = null
                    selectedTrip = updatedTrip
                    tripsRefreshKey++
                    tripDetailRefreshKey++
                    currentRoute = AppRoute.TRIP_DETAIL
                },
                onTripDeletedOrLeft = {
                    editCoverBytes = null
                    selectedTrip = null
                    tripsRefreshKey++
                    selectedHomeTab = 1
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.SELECT_COUNTRY -> SelectCountryScreen(
                repository = repository,
                onBackClick = { currentRoute = pickerReturnRoute },
                onCountrySelected = { country ->
                    if (pickerReturnRoute == AppRoute.EDIT_TRIP) {
                        editCountry = country
                    } else {
                        tripCountry = country
                    }
                    currentRoute = pickerReturnRoute
                }
            )

            AppRoute.SELECT_DATES -> SelectDatesScreen(
                initialStartDate = if (pickerReturnRoute == AppRoute.EDIT_TRIP) editStartDate else tripStartDate,
                initialEndDate = if (pickerReturnRoute == AppRoute.EDIT_TRIP) editEndDate else tripEndDate,
                onBackClick = { currentRoute = pickerReturnRoute },
                onDatesSelected = { display, start, end ->
                    if (pickerReturnRoute == AppRoute.EDIT_TRIP) {
                        editPeriodDisplay = display
                        editStartDate = start
                        editEndDate = end
                    } else {
                        tripPeriodDisplay = display
                        tripStartDate = start
                        tripEndDate = end
                    }
                    currentRoute = pickerReturnRoute
                }
            )

            AppRoute.SELECT_CARD -> SelectTravelCardScreen(
                cards = cards,
                initialSelectedCardId = selectedCardId,
                onBackClick = { currentRoute = AppRoute.HOME },
                onConfirmCardClick = { card ->
                    selectedCardId = card.id ?: card.last4
                    selectedCard = card
                    currentRoute = AppRoute.HOME
                },
                onCreateTravelCardClick = { currentRoute = AppRoute.CARD_RECIPIENT },
                onTripsTabClick = {
                    selectedHomeTab = 1
                    currentRoute = AppRoute.HOME
                },
                onPaymentsTabClick = {
                    selectedHomeTab = 2
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.CARD_RECIPIENT -> TravelCardRecipientScreen(
                onBackClick = { currentRoute = AppRoute.SELECT_CARD },
                onContinueClick = { currentRoute = AppRoute.CARD_TYPE }
            )

            AppRoute.CARD_TYPE -> TravelCardTypeScreen(
                onBackClick = { currentRoute = AppRoute.CARD_RECIPIENT },
                onContinueClick = { currentRoute = AppRoute.CARD_DESIGN }
            )

            AppRoute.CARD_DESIGN -> TravelCardDesignScreen(
                initialDesign = selectedNewCardDesign,
                onBackClick = { currentRoute = AppRoute.CARD_TYPE },
                onContinueClick = { design ->
                    selectedNewCardDesign = design
                    currentRoute = AppRoute.CARD_ISSUED
                }
            )

            AppRoute.CARD_ISSUED -> {
                val finishIssuedCard: () -> Unit = {
                    val createdStyle = when (selectedNewCardDesign) {
                        TravelCardDesign.METAL -> "travel_metal"
                        TravelCardDesign.GOLD -> "travel_gold"
                        TravelCardDesign.LEATHER -> "travel_leather"
                    }
                    val createdCard = CardDto(
                        id = "travel-1345",
                        userId = repository.currentUserId() ?: "demo",
                        title = "T-travel",
                        last4 = "1345",
                        cardStyle = createdStyle,
                        balanceKopecks = 0L
                    )
                    if (cards.none { it.id == createdCard.id }) {
                        cards.add(0, createdCard)
                    }
                    selectedCardId = createdCard.id
                    selectedCard = createdCard
                    currentRoute = AppRoute.HOME
                }
                TravelCardIssuedScreen(
                    selectedDesign = selectedNewCardDesign,
                    cardLast4 = "1345",
                    onAddToTPayClick = finishIssuedCard,
                    onAddLaterClick = finishIssuedCard
                )
            }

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
                                repository.joinTripByCode(trimmed).onSuccess {
                                    tripsRefreshKey++
                                }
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
                    currentRoute = if (previousRoute == AppRoute.CREATE_TRIP || previousRoute == AppRoute.EDIT_TRIP) {
                        previousRoute
                    } else {
                        AppRoute.HOME
                    }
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
