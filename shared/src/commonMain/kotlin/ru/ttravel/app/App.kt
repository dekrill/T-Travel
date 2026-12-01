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
import ru.ttravel.app.ui.expenses.CardSplitAmountScreen
import ru.ttravel.app.ui.expenses.CashExpenseAmountScreen
import ru.ttravel.app.ui.expenses.EditExpenseSplitsScreen
import ru.ttravel.app.ui.expenses.ExpenseDetailScreen
import ru.ttravel.app.ui.expenses.ExpenseModels
import ru.ttravel.app.ui.expenses.ExpenseOperationUi
import ru.ttravel.app.ui.expenses.ParticipantShareUi
import ru.ttravel.app.ui.expenses.SelectOperationToSplitScreen
import ru.ttravel.app.ui.expenses.SplitManualSharesScreen
import ru.ttravel.app.ui.expenses.SplitMode
import ru.ttravel.app.ui.expenses.SplitParticipantsScreen
import ru.ttravel.app.ui.expenses.SplitSuccessOrigin
import ru.ttravel.app.ui.expenses.SplitSuccessScreen
import ru.ttravel.app.ui.expenses.TripOperationsScreen
import ru.ttravel.app.ui.expenses.TripParticipantUi
import ru.ttravel.app.ui.expenses.TripSummaryHeaderUi
import ru.ttravel.app.ui.payments.PaymentCardUi
import ru.ttravel.app.ui.payments.PaymentFeedItemUi
import ru.ttravel.app.ui.payments.PaymentsScreen
import ru.ttravel.app.ui.payments.TransferDebtScreen
import ru.ttravel.app.ui.payments.TransferReceiptScreen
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
    CARD_ISSUED,
    // Expenses flow
    TRIP_OPERATIONS,
    EXPENSE_DETAIL,
    EDIT_EXPENSE_SPLITS,
    SELECT_OPERATION_TO_SPLIT,
    CARD_SPLIT_AMOUNT,
    CASH_EXPENSE_AMOUNT,
    SPLIT_PARTICIPANTS,
    SPLIT_MANUAL_SHARES,
    SPLIT_SUCCESS,
    // Payments flow
    PAYMENTS,
    TRANSFER_DEBT,
    TRANSFER_RECEIPT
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

    // --- Expenses state ---
    // Текущая просматриваемая операция
    var selectedOperation by remember { mutableStateOf<ExpenseOperationUi?>(null) }
    // Операция, которую делим (для SelectOperationToSplit → CardSplitAmount/CashExpenseAmount)
    var splitSourceOperation by remember { mutableStateOf<ExpenseOperationUi?>(null) }
    // Сумма, подтверждённая на экране суммы разделения
    var splitAmountKopecks by remember { mutableStateOf(0L) }
    // Участники поездки (демо), используются в SplitParticipants
    val splitParticipants = remember {
        mutableStateListOf(
            TripParticipantUi(id = "u1", name = "Кирилл", avatarLabel = "К"),
            TripParticipantUi(id = "u2", name = "Полина", avatarLabel = "П"),
            TripParticipantUi(id = "u3", name = "Ева", avatarLabel = "Е")
        )
    }
    // Режим разделения и origin для SplitSuccess
    var splitMode by remember { mutableStateOf(SplitMode.EQUAL) }
    var splitSuccessOrigin by remember { mutableStateOf(SplitSuccessOrigin.CARD_EXPENSE) }
    // Участники, выбранные на SplitParticipants
    var selectedParticipants by remember { mutableStateOf<List<TripParticipantUi>>(emptyList()) }

    // --- Payments state ---
    // Демо-карты для TransferDebt
    val paymentCards = remember {
        mutableStateListOf(
            PaymentCardUi(id = "pc1", title = "T-travel", last4 = "1345", balanceKopecks = 4_752_300L, isTravelCard = true),
            PaymentCardUi(id = "pc2", title = "Black", last4 = "2846", balanceKopecks = 5_219_800L, isTravelCard = false)
        )
    }
    // Данные перевода (для TransferReceipt)
    var transferAmountKopecks by remember { mutableStateOf(0L) }
    var transferCard by remember { mutableStateOf<PaymentCardUi?>(null) }
    var transferRecipientName by remember { mutableStateOf("") }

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
                onSelectTab = { tab ->
                    if (tab == 2) {
                        currentRoute = AppRoute.PAYMENTS
                    } else {
                        selectedHomeTab = tab
                    }
                },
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

            // --- Payments flow ---
            AppRoute.PAYMENTS -> PaymentsScreen(
                totalSpentKopecks = 0L,
                totalTransfersKopecks = 0L,
                operations = emptyList(),
                onAnalyticsClick = {},
                onOperationClick = { operation ->
                    // For demo we just pick first card
                    val card = paymentCards.firstOrNull()
                    if (card != null) {
                        transferCard = card
                        transferAmountKopecks = operation.amountKopecks
                        transferRecipientName = operation.title
                        currentRoute = AppRoute.TRANSFER_DEBT
                    }
                },
                onTabSelected = { tab ->
                    when (tab) {
                        0 -> { currentRoute = AppRoute.HOME; selectedHomeTab = 0 }
                        1 -> { currentRoute = AppRoute.HOME; selectedHomeTab = 1 }
                        else -> { /* already on Payments */ }
                    }
                }
            )

            AppRoute.TRANSFER_DEBT -> TransferDebtScreen(
                card = transferCard ?: paymentCards.first(),
                initialAmountKopecks = transferAmountKopecks,
                onBackClick = { currentRoute = AppRoute.PAYMENTS },
                onTransferClick = { amount, selected ->
                    // simulate transfer success
                    transferAmountKopecks = amount
                    transferCard = selected
                    currentRoute = AppRoute.TRANSFER_RECEIPT
                },
                availableCards = paymentCards,
                recipientName = transferRecipientName
            )

            AppRoute.TRANSFER_RECEIPT -> TransferReceiptScreen(
                recipientName = transferRecipientName,
                recipientPhone = "",
                amountKopecks = transferAmountKopecks,
                cardTitle = transferCard?.title ?: "",
                cardLast4 = transferCard?.last4 ?: "",
                isTravelCard = transferCard?.isTravelCard ?: false,
                balanceBeforeKopecks = transferCard?.balanceKopecks ?: 0L,
                balanceAfterKopecks = (transferCard?.balanceKopecks ?: 0L) - transferAmountKopecks,
                onDoneClick = { currentRoute = AppRoute.HOME; selectedHomeTab = 2 }
            )

            // --- Expenses flow ---
            AppRoute.TRIP_OPERATIONS -> TripOperationsScreen(
                tripHeader = TripSummaryHeaderUi(
                    tripTitle = selectedTrip?.title ?: "",
                    durationLabel = "",
                    organizerName = "",
                    cardLabel = "",
                    groupNamesLabel = ""
                ),
                myExpensesKopecks = 0L,
                myTransfersKopecks = 0L,
                groupDebtTotalKopecks = 0L,
                debtors = emptyList(),
                operations = emptyList(),
                onBackClick = { currentRoute = AppRoute.TRIP_DETAIL },
                onOperationClick = { op ->
                    selectedOperation = op
                    currentRoute = AppRoute.EXPENSE_DETAIL
                },
                onTabSelected = { tab ->
                    when (tab) {
                        0 -> { currentRoute = AppRoute.HOME; selectedHomeTab = 0 }
                        2 -> currentRoute = AppRoute.PAYMENTS
                        else -> { currentRoute = AppRoute.HOME; selectedHomeTab = tab }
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
