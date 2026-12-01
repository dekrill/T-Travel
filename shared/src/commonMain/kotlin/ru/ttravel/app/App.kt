package ru.ttravel.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.SplitInputDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.media.rememberGalleryImagePicker
import ru.ttravel.app.ui.cards.SelectTravelCardScreen
import ru.ttravel.app.ui.cards.TravelCardDesign
import ru.ttravel.app.ui.cards.TravelCardDesignScreen
import ru.ttravel.app.ui.cards.TravelCardIssuedScreen
import ru.ttravel.app.ui.cards.TravelCardRecipientScreen
import ru.ttravel.app.ui.cards.TravelCardTypeScreen
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.KeyboardAwareBackHandler
import ru.ttravel.app.ui.home.FriendItem
import ru.ttravel.app.ui.home.FriendProfileScreen
import ru.ttravel.app.ui.home.HomeScreen
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.onboarding.OnboardingAvatarScreen
import ru.ttravel.app.ui.onboarding.OnboardingGuideScreen
import ru.ttravel.app.ui.onboarding.OnboardingNameScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen
import ru.ttravel.app.ui.expenses.CardSplitAmountScreen
import ru.ttravel.app.ui.expenses.CashExpenseAmountScreen
import ru.ttravel.app.ui.expenses.EditExpenseSplitsScreen
import ru.ttravel.app.ui.expenses.ExpenseDbMapper
import ru.ttravel.app.ui.expenses.ExpenseDetailScreen
import ru.ttravel.app.ui.expenses.ExpenseOperationUi
import ru.ttravel.app.ui.expenses.ExpensePreviewSamples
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
import ru.ttravel.app.ui.expenses.splitKopecksEqually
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
import ru.ttravel.app.ui.trips.hatFromCode

private enum class AppRoute {
    ONBOARDING_NAME,
    ONBOARDING_WELCOME,
    ONBOARDING_AVATAR,
    ONBOARDING_GUIDE,
    HOME,
    FRIEND_PROFILE,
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
    val repository = remember { TTravelRepository() }
    val coroutineScope = rememberCoroutineScope()
    val savedUserName = remember { repository.getSavedRegisteredUserName() }
    var nameInput by remember { mutableStateOf(savedUserName ?: "") }
    var registeredUserName by remember { mutableStateOf(savedUserName ?: "") }
    var isRegisteringUser by remember { mutableStateOf(false) }
    var registrationError by remember { mutableStateOf<String?>(null) }

    var currentRoute by remember {
        mutableStateOf(
            if (savedUserName.isNullOrBlank()) AppRoute.ONBOARDING_NAME else AppRoute.HOME
        )
    }
    var previousRoute by remember { mutableStateOf(currentRoute) }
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
    var selectedFriend by remember { mutableStateOf<FriendItem?>(null) }
    var tripDetailReturnRoute by remember { mutableStateOf(AppRoute.HOME) }
    var currentUserProfile by remember { mutableStateOf<UserProfileDto?>(null) }
    val cards = remember { mutableStateListOf<CardDto>() }
    var selectedCardId by remember { mutableStateOf<String?>(null) }
    var selectedCard by remember { mutableStateOf<CardDto?>(null) }
    var selectedNewCardDesign by remember { mutableStateOf(TravelCardDesign.METAL) }

    // --- Expenses state ---
    // Текущая просматриваемая операция и её DTO из БД
    var selectedOperation by remember { mutableStateOf<ExpenseOperationUi?>(null) }
    var selectedExpenseDto by remember { mutableStateOf<ExpenseDto?>(null) }
    var expenseDetailReturnRoute by remember { mutableStateOf(AppRoute.TRIP_DETAIL) }
    // Операция, которую делим (для SelectOperationToSplit → CardSplitAmount/CashExpenseAmount)
    var splitSourceOperation by remember { mutableStateOf<ExpenseOperationUi?>(null) }
    var splitSourceExpenseDto by remember { mutableStateOf<ExpenseDto?>(null) }
    var splitAmountBackRoute by remember { mutableStateOf(AppRoute.SELECT_OPERATION_TO_SPLIT) }
    // Сумма, подтверждённая на экране суммы разделения
    var splitAmountKopecks by remember { mutableStateOf(0L) }
    var cashReceiptBytes by remember { mutableStateOf<ByteArray?>(null) }
    val tripUnsplitOperations = remember { mutableStateListOf<ExpenseOperationUi>() }
    val unsplitExpenseDtoById = remember { mutableStateMapOf<String, ExpenseDto>() }
    // Участники поездки для деления траты (загружаются из БД)
    val splitParticipants = remember {
        mutableStateListOf(
            ExpensePreviewSamples.kirill,
            ExpensePreviewSamples.polina,
            ExpensePreviewSamples.eva
        )
    }
    // Режим разделения и origin для SplitSuccess
    var splitMode by remember { mutableStateOf(SplitMode.EQUAL) }
    var splitSuccessOrigin by remember { mutableStateOf(SplitSuccessOrigin.CARD_EXPENSE) }
    // Участники, выбранные на SplitParticipants
    var selectedParticipants by remember { mutableStateOf<List<TripParticipantUi>>(emptyList()) }

    var localReceiptPreviewBytes by remember { mutableStateOf<ByteArray?>(null) }
    var isUploadingReceipt by remember { mutableStateOf(false) }
    var receiptStatusMessage by remember { mutableStateOf<String?>(null) }

    val cashReceiptPicker = rememberGalleryImagePicker { bytes ->
        cashReceiptBytes = bytes
    }
    val detailReceiptPicker = rememberGalleryImagePicker { bytes ->
        val tripId = selectedTrip?.id
        val op = selectedOperation
        val expenseId = selectedExpenseDto?.id ?: op?.id
        if (!tripId.isNullOrBlank() && !expenseId.isNullOrBlank() && op != null) {
            if (expenseId.startsWith("pending-")) {
                receiptStatusMessage = "Не удалось привязать чек: трата ещё не синхронизирована"
                return@rememberGalleryImagePicker
            }
            localReceiptPreviewBytes = bytes
            isUploadingReceipt = true
            receiptStatusMessage = null
            coroutineScope.launch {
                repository.uploadReceipt(tripId, expenseId, bytes).onSuccess { url ->
                    repository.attachReceiptToExpense(expenseId, url).onSuccess {
                        isUploadingReceipt = false
                        selectedOperation = op.copy(receiptAttached = true, receiptUrl = url)
                        selectedExpenseDto = selectedExpenseDto?.copy(receiptUrl = url)
                        receiptStatusMessage = "Фото чека сохранено"
                        tripDetailRefreshKey++
                    }.onFailure { err ->
                        isUploadingReceipt = false
                        receiptStatusMessage = "Не удалось привязать чек: ${err.message?.lineSequence()?.firstOrNull()?.take(80).orEmpty()}"
                    }
                }.onFailure { err ->
                    isUploadingReceipt = false
                    localReceiptPreviewBytes = null
                    receiptStatusMessage = "Не удалось загрузить чек: ${err.message?.lineSequence()?.firstOrNull()?.take(80).orEmpty()}"
                }
            }
        }
    }

    // --- Payments state ---
    val paymentCards = remember { mutableStateListOf<PaymentCardUi>() }
    var isIssuingCard by remember { mutableStateOf(false) }
    var paymentsTotalSpentKopecks by remember { mutableStateOf(0L) }
    var paymentsTotalTransfersKopecks by remember { mutableStateOf(0L) }
    var isRefreshingPayments by remember { mutableStateOf(false) }
    val paymentsFeedItems = remember { mutableStateListOf<PaymentFeedItemUi>() }
    val paymentTransferTargetById = remember { mutableStateMapOf<String, Pair<String, String>>() }
    val paymentPendingRequestIdByFeedId = remember { mutableStateMapOf<String, String>() }
    var transferAmountKopecks by remember { mutableStateOf(0L) }
    var transferCard by remember { mutableStateOf<PaymentCardUi?>(null) }
    var transferCardBeforeBalance by remember { mutableStateOf(0L) }
    var transferCardAfterBalance by remember { mutableStateOf(0L) }
    var transferRecipientName by remember { mutableStateOf("") }
    var transferTripId by remember { mutableStateOf<String?>(null) }
    var transferRecipientId by remember { mutableStateOf<String?>(null) }
    var transferPendingRequestIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var transferReturnRoute by remember { mutableStateOf(AppRoute.PAYMENTS) }

    LaunchedEffect(currentRoute, selectedTrip?.id, tripDetailRefreshKey) {
        val trip = selectedTrip
        val tripId = trip?.id
        val inExpenseFlow = currentRoute in setOf(
            AppRoute.SELECT_OPERATION_TO_SPLIT,
            AppRoute.CARD_SPLIT_AMOUNT,
            AppRoute.CASH_EXPENSE_AMOUNT,
            AppRoute.SPLIT_PARTICIPANTS,
            AppRoute.SPLIT_MANUAL_SHARES,
            AppRoute.EXPENSE_DETAIL,
            AppRoute.EDIT_EXPENSE_SPLITS
        )
        if (!inExpenseFlow || !repository.isBackendConfigured || tripId.isNullOrBlank()) return@LaunchedEffect

        val currentUid = repository.currentUserId()
        val members = repository.fetchTripMembers(tripId).getOrDefault(emptyList())
        val organizerId = members.firstOrNull { it.systemRole == "organizer" }?.userId ?: trip.createdBy
        val memberIds = buildSet {
            add(trip.createdBy)
            members.forEach { add(it.userId) }
        }.toList()
        val users = repository.fetchUsersByIds(memberIds).getOrDefault(emptyList())
        val memberByUserId = members.associateBy { it.userId }
        val allParticipants = users.map { profile ->
            val base = ExpenseDbMapper.toTripParticipantUi(profile, memberByUserId[profile.id], organizerId)
            if (profile.id == currentUid) {
                base.copy(subtitle = "${base.subtitle} • Вы")
            } else {
                base
            }
        }
        if (allParticipants.isNotEmpty()) {
            splitParticipants.clear()
            splitParticipants.addAll(allParticipants)
        }

        if (currentRoute == AppRoute.SELECT_OPERATION_TO_SPLIT) {
            val loadedExpenses = repository.fetchTripExpenses(tripId).getOrDefault(emptyList())
            val expIds = loadedExpenses.mapNotNull { it.id }.filterNot { it.startsWith("pending-") }
            val loadedSplits = repository.fetchExpenseSplits(expIds).getOrDefault(emptyList())
                .groupBy { it.expenseId }
            val loadedCards = repository.fetchCards().getOrDefault(emptyList())
                .mapNotNull { c -> c.id?.let { it to c } }.toMap()
            val participantsById = allParticipants.associateBy { it.id }

            unsplitExpenseDtoById.clear()
            tripUnsplitOperations.clear()
            loadedExpenses
                .filter { exp ->
                    exp.paymentType == "card" &&
                        !exp.isShared &&
                        loadedSplits[exp.id].isNullOrEmpty()
                }
                .forEach { exp ->
                    val uiOp = ExpenseDbMapper.toExpenseOperationUi(
                        expense = exp,
                        splits = emptyList(),
                        participantsById = participantsById,
                        cardsById = loadedCards,
                        currentUserId = currentUid
                    )
                    unsplitExpenseDtoById[uiOp.id] = exp
                    tripUnsplitOperations.add(uiOp)
                }
        }
    }

    fun pickTransferCard(amountKopecks: Long): PaymentCardUi? {
        val activeSelected = selectedCardId?.let { selId ->
            paymentCards.firstOrNull { it.id == selId && it.balanceKopecks >= amountKopecks }
        }
        return activeSelected
            ?: paymentCards.firstOrNull { it.balanceKopecks >= amountKopecks }
            ?: selectedCardId?.let { selId -> paymentCards.firstOrNull { it.id == selId } }
            ?: paymentCards.maxByOrNull { it.balanceKopecks }
    }

    fun applyLoadedCards(loadedCards: List<CardDto>) {
        cards.clear()
        cards.addAll(loadedCards)
        paymentCards.clear()
        paymentCards.addAll(loadedCards.map { ExpenseDbMapper.toPaymentCardUi(it) })
        val resolved = selectedCardId?.let { selId ->
            loadedCards.firstOrNull { (it.id ?: it.last4) == selId }
        } ?: loadedCards.firstOrNull()
        selectedCard = resolved
        selectedCardId = resolved?.let { it.id ?: it.last4 }
    }

    suspend fun refreshUserCards() {
        if (!repository.isBackendConfigured) return
        repository.fetchCards().onSuccess { dbCards ->
            applyLoadedCards(dbCards)
        }
    }

    suspend fun refreshPaymentsData() {
        if (!repository.isBackendConfigured) return
        val currentUid = repository.currentUserId()
        val trips = repository.fetchTrips().getOrDefault(emptyList())
        val tripIds = trips.mapNotNull { it.id }
        val expenses = repository.fetchExpensesForTrips(tripIds).getOrDefault(emptyList())
        val settlements = repository.fetchSettlementsForPayments(tripIds).getOrDefault(emptyList())
        val userIds = buildSet {
            expenses.forEach { add(it.paidByUserId) }
            settlements.forEach {
                add(it.fromUserId)
                add(it.toUserId)
            }
        }.toList()
        val usersById = repository.fetchUsersByIds(userIds).getOrDefault(emptyList()).associateBy { it.id }
        val dbCardsResult = repository.fetchCards()
        val dbCards = dbCardsResult.getOrDefault(emptyList())
        val cardsById = dbCards.mapNotNull { c -> c.id?.let { it to c } }.toMap()

        dbCardsResult.onSuccess { loaded ->
            applyLoadedCards(loaded)
        }

        paymentsTotalSpentKopecks = expenses
            .filter { it.status != "disputed" && it.paidByUserId == currentUid }
            .sumOf { it.totalAmountKopecks }
        paymentsTotalTransfersKopecks = settlements
            .filter { it.kind == "transfer" && it.status == "completed" && it.fromUserId == currentUid }
            .sumOf { it.amountKopecks }

        paymentTransferTargetById.clear()
        paymentPendingRequestIdByFeedId.clear()
        settlements.forEach { st ->
            val reqTripId = st.tripId
            if (st.kind == "request" && st.status == "pending" && st.fromUserId == currentUid && !reqTripId.isNullOrBlank()) {
                val feedId = "set_${st.id ?: st.idempotencyKey}"
                paymentTransferTargetById[feedId] = reqTripId to st.toUserId
                val requestId = st.id
                if (!requestId.isNullOrBlank()) {
                    paymentPendingRequestIdByFeedId[feedId] = requestId
                }
            }
        }

        paymentsFeedItems.clear()
        paymentsFeedItems.addAll(
            ExpenseDbMapper.toPaymentFeedItems(
                expenses = expenses,
                settlements = settlements,
                cardsById = cardsById,
                usersById = usersById,
                currentUserId = currentUid
            )
        )
    }

    LaunchedEffect(currentRoute, tripsRefreshKey) {
        if (!repository.isBackendConfigured) return@LaunchedEffect
        when (currentRoute) {
            AppRoute.PAYMENTS, AppRoute.TRANSFER_DEBT -> refreshPaymentsData()
            AppRoute.HOME, AppRoute.SELECT_CARD -> refreshUserCards()
            else -> Unit
        }
    }

    suspend fun refreshFriendsOnce() {
        if (!repository.isBackendConfigured) return
        repository.fetchFriends().onSuccess { remoteFriends ->
            val existingById = friends.mapNotNull { f -> f.id?.let { it to f } }.toMap()
            val mapped = remoteFriends.map { profile ->
                val prev = existingById[profile.id]
                FriendItem(
                    name = profile.name,
                    subtitle = prev?.subtitle ?: "В друзьях",
                    hat = prev?.hat ?: hatFromCode(profile.activeHatCode),
                    id = profile.id,
                    avatarPreset = profile.avatarPreset
                )
            }
            friends.clear()
            friends.addAll(mapped)
        }
    }

    val syncFriendsFromBackend: () -> Unit = {
        if (repository.isBackendConfigured) {
            coroutineScope.launch {
                refreshFriendsOnce()
            }
        }
    }

    LaunchedEffect(Unit) {
        val existingName = savedUserName
        if (!existingName.isNullOrBlank() && repository.isBackendConfigured) {
            repository.ensureSignedIn(
                defaultName = existingName,
                avatarPreset = selectedAvatar.name.lowercase()
            ).onSuccess { profile ->
                currentUserProfile = profile
                registeredUserName = profile.name
                selectedAvatar = if (profile.avatarPreset.equals("female", ignoreCase = true)) {
                    AvatarPreset.FEMALE
                } else {
                    AvatarPreset.MALE
                }
                repository.syncPendingQueue()
                tripsRefreshKey++
                refreshFriendsOnce()
                refreshUserCards()
            }
        }
    }

    // Периодически и при возврате на Главную подтягиваем друзей из Supabase,
    // чтобы при сканировании QR другим устройством друг сразу появлялся у обоих пользователей.
    LaunchedEffect(currentRoute, selectedHomeTab, currentUserProfile?.id) {
        if (currentRoute == AppRoute.HOME &&
            selectedHomeTab == 0 &&
            repository.isBackendConfigured &&
            currentUserProfile != null
        ) {
            while (true) {
                refreshFriendsOnce()
                delay(4_000L)
            }
        }
    }

    val saveSplitToBackend: (List<ParticipantShareUi>, SplitMode) -> Unit = { shares, mode ->
        val tripId = selectedTrip?.id
        val currentUid = repository.currentUserId()
        if (repository.isBackendConfigured && !tripId.isNullOrBlank() && !currentUid.isNullOrBlank()) {
            val splitInputs = shares.map {
                SplitInputDto(
                    userId = it.participant.id,
                    shareAmountKopecks = it.shareKopecks
                )
            }
            val splitModeStr = if (mode == SplitMode.EQUAL) "equal" else "custom"
            val othersTotal = shares
                .filter { it.participant.id != currentUid }
                .sumOf { it.shareKopecks }
            val sourceDto = splitSourceExpenseDto
            coroutineScope.launch {
                if (sourceDto?.id != null && !sourceDto.id.startsWith("pending-")) {
                    repository.updateExpenseSplits(
                        expenseId = sourceDto.id,
                        splitAmountKopecks = othersTotal,
                        splitMode = splitModeStr,
                        splits = splitInputs
                    )
                } else {
                    val res = repository.createExpenseOfflineFirst(
                        tripId = tripId,
                        paidByUserId = currentUid,
                        merchantName = if (splitSuccessOrigin == SplitSuccessOrigin.CASH_EXPENSE) {
                            "Наличные"
                        } else {
                            splitSourceOperation?.merchantName ?: "Покупка"
                        },
                        category = if (splitSuccessOrigin == SplitSuccessOrigin.CASH_EXPENSE) {
                            "Наличные"
                        } else {
                            splitSourceOperation?.category ?: "Другое"
                        },
                        totalAmountKopecks = splitAmountKopecks,
                        splitAmountKopecks = othersTotal,
                        splits = splitInputs,
                        cardId = selectedTrip?.paymentCardId,
                        paymentType = if (splitSuccessOrigin == SplitSuccessOrigin.CASH_EXPENSE) "cash" else "card",
                        splitMode = splitModeStr
                    )
                    val receiptBytes = cashReceiptBytes
                    res.onSuccess { createdExpenseId ->
                        if (receiptBytes != null && createdExpenseId.isNotBlank()) {
                            repository.uploadReceipt(tripId, createdExpenseId, receiptBytes)
                                .onSuccess { url ->
                                    repository.attachReceiptToExpense(createdExpenseId, url)
                                }
                        }
                        cashReceiptBytes = null
                    }
                }
                // Создаём ожидающие подтверждения запросы на перевод (status = "pending", kind = "request"),
                // чтобы участники сами подтвердили и перевели свою долю.
                val existingSettlements = repository.fetchSettlements(tripId).getOrDefault(emptyList())
                for (share in shares) {
                    val participantId = share.participant.id
                    if (participantId != currentUid && share.shareKopecks > 0L) {
                        val hasPending = existingSettlements.any {
                            it.kind == "request" &&
                                it.status == "pending" &&
                                it.fromUserId == participantId &&
                                it.toUserId == currentUid &&
                                it.amountKopecks == share.shareKopecks
                        }
                        if (!hasPending) {
                            repository.createSettlementOfflineFirst(
                                tripId = tripId,
                                fromUserId = participantId,
                                toUserId = currentUid,
                                amountKopecks = share.shareKopecks,
                                kind = "request"
                            )
                        }
                    }
                }
                tripsRefreshKey++
                tripDetailRefreshKey++
            }
        }
    }

    val canNavigateBack = when (currentRoute) {
        AppRoute.ONBOARDING_NAME -> false
        AppRoute.HOME -> selectedHomeTab != 0
        else -> true
    }

    val handleSystemBack: () -> Unit = {
        when (currentRoute) {
            AppRoute.ONBOARDING_NAME -> Unit
            AppRoute.ONBOARDING_WELCOME -> currentRoute = AppRoute.ONBOARDING_NAME
            AppRoute.ONBOARDING_AVATAR -> currentRoute = AppRoute.ONBOARDING_WELCOME
            AppRoute.ONBOARDING_GUIDE -> currentRoute = AppRoute.ONBOARDING_AVATAR
            AppRoute.HOME -> if (selectedHomeTab != 0) selectedHomeTab = 0
            AppRoute.FRIEND_PROFILE -> currentRoute = AppRoute.HOME
            AppRoute.CREATE_TRIP -> currentRoute = AppRoute.HOME
            AppRoute.TRIP_DETAIL -> {
                if (tripDetailReturnRoute == AppRoute.FRIEND_PROFILE) {
                    currentRoute = AppRoute.FRIEND_PROFILE
                } else {
                    selectedHomeTab = 1
                    currentRoute = AppRoute.HOME
                }
            }
            AppRoute.EDIT_TRIP -> {
                editCoverBytes = null
                currentRoute = AppRoute.TRIP_DETAIL
            }
            AppRoute.SELECT_COUNTRY,
            AppRoute.SELECT_DATES -> currentRoute = pickerReturnRoute
            AppRoute.QR_SCANNER -> currentRoute = previousRoute
            AppRoute.SELECT_CARD -> currentRoute = AppRoute.HOME
            AppRoute.CARD_RECIPIENT -> currentRoute = AppRoute.SELECT_CARD
            AppRoute.CARD_TYPE -> currentRoute = AppRoute.CARD_RECIPIENT
            AppRoute.CARD_DESIGN -> currentRoute = AppRoute.CARD_TYPE
            AppRoute.CARD_ISSUED -> currentRoute = AppRoute.CARD_DESIGN
            AppRoute.TRIP_OPERATIONS -> currentRoute = AppRoute.TRIP_DETAIL
            AppRoute.EXPENSE_DETAIL -> currentRoute = expenseDetailReturnRoute
            AppRoute.EDIT_EXPENSE_SPLITS -> currentRoute = AppRoute.EXPENSE_DETAIL
            AppRoute.SELECT_OPERATION_TO_SPLIT -> currentRoute = AppRoute.HOME
            AppRoute.CARD_SPLIT_AMOUNT -> currentRoute = splitAmountBackRoute
            AppRoute.CASH_EXPENSE_AMOUNT -> currentRoute = AppRoute.SELECT_OPERATION_TO_SPLIT
            AppRoute.SPLIT_PARTICIPANTS -> {
                currentRoute = if (splitSuccessOrigin == SplitSuccessOrigin.CASH_EXPENSE) {
                    AppRoute.CASH_EXPENSE_AMOUNT
                } else {
                    AppRoute.CARD_SPLIT_AMOUNT
                }
            }
            AppRoute.SPLIT_MANUAL_SHARES -> currentRoute = AppRoute.SPLIT_PARTICIPANTS
            AppRoute.SPLIT_SUCCESS -> {
                selectedHomeTab = 0
                currentRoute = AppRoute.HOME
            }
            AppRoute.PAYMENTS -> {
                selectedHomeTab = 0
                currentRoute = AppRoute.HOME
            }
            AppRoute.TRANSFER_DEBT -> currentRoute = transferReturnRoute
            AppRoute.TRANSFER_RECEIPT -> {
                tripsRefreshKey++
                tripDetailRefreshKey++
                currentRoute = transferReturnRoute
            }
        }
    }

    TTravelTheme {
        KeyboardAwareBackHandler(
            canNavigateBack = canNavigateBack,
            onNavigateBack = handleSystemBack
        )
        when (currentRoute) {
            AppRoute.ONBOARDING_NAME -> OnboardingNameScreen(
                name = nameInput,
                onNameChange = {
                    nameInput = it
                    registrationError = null
                },
                isLoading = isRegisteringUser,
                errorText = registrationError,
                onContinueClick = {
                    val cleanName = nameInput.trim()
                    if (cleanName.isEmpty() || isRegisteringUser) return@OnboardingNameScreen
                    if (!repository.isBackendConfigured) {
                        repository.saveRegisteredUserName(cleanName)
                        registeredUserName = cleanName
                        currentRoute = AppRoute.ONBOARDING_WELCOME
                        return@OnboardingNameScreen
                    }
                    isRegisteringUser = true
                    registrationError = null
                    coroutineScope.launch {
                        repository.registerUser(
                            name = cleanName,
                            avatarPreset = selectedAvatar.name.lowercase()
                        ).onSuccess { profile ->
                            currentUserProfile = profile
                            registeredUserName = profile.name
                            repository.syncPendingQueue()
                            tripsRefreshKey++
                            refreshFriendsOnce()
                            refreshUserCards()
                            currentRoute = AppRoute.ONBOARDING_WELCOME
                        }.onFailure {
                            registrationError = "Не удалось создать профиль. Проверьте интернет"
                        }
                        isRegisteringUser = false
                    }
                }
            )

            AppRoute.ONBOARDING_WELCOME -> OnboardingScreen(
                userName = currentUserProfile?.name ?: registeredUserName.ifBlank { "путешественник" },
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
                    val finalName = currentUserProfile?.name ?: registeredUserName.trim()
                    if (finalName.isNotBlank() && repository.isBackendConfigured) {
                        coroutineScope.launch {
                            repository.updateProfile(
                                name = finalName,
                                avatarPreset = selectedAvatar.name.lowercase()
                            )
                            currentUserProfile = currentUserProfile?.copy(
                                name = finalName,
                                avatarPreset = selectedAvatar.name.lowercase()
                            )
                        }
                    }
                    currentRoute = AppRoute.HOME
                }
            )

            AppRoute.HOME -> HomeScreen(
                userName = currentUserProfile?.name ?: registeredUserName.ifBlank { "Путешественник" },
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
                    tripDetailReturnRoute = AppRoute.HOME
                    currentRoute = AppRoute.TRIP_DETAIL
                },
                onSplitBillClick = { trip ->
                    selectedTrip = trip
                    splitSourceOperation = null
                    splitSourceExpenseDto = null
                    splitAmountKopecks = 0L
                    cashReceiptBytes = null
                    splitAmountBackRoute = AppRoute.SELECT_OPERATION_TO_SPLIT
                    currentRoute = AppRoute.SELECT_OPERATION_TO_SPLIT
                },
                onTransferRequestClick = { prompt ->
                    val chosenCard = pickTransferCard(prompt.amountKopecks)
                    transferTripId = prompt.tripId
                    transferRecipientId = prompt.toUserId
                    transferRecipientName = prompt.recipientName
                    transferPendingRequestIds = prompt.requestIds
                    transferAmountKopecks = prompt.amountKopecks
                    transferCard = chosenCard
                    transferReturnRoute = AppRoute.HOME
                    currentRoute = AppRoute.TRANSFER_DEBT
                },
                onFriendClick = { friend ->
                    selectedFriend = friend
                    currentRoute = AppRoute.FRIEND_PROFILE
                },
                onFriendAdded = { profile ->
                    val alreadyAdded = friends.any { existing ->
                        (existing.id != null && existing.id == profile.id) ||
                            (existing.id == null && existing.name == profile.name)
                    }
                    if (!alreadyAdded) {
                        friends.add(
                            FriendItem(
                                name = profile.name,
                                subtitle = "В друзьях",
                                hat = hatFromCode(profile.activeHatCode),
                                id = profile.id,
                                avatarPreset = profile.avatarPreset
                            )
                        )
                    }
                },
                onRefreshFriends = syncFriendsFromBackend,
                onRefreshCards = { refreshUserCards() },
                selectedCard = selectedCard,
                onScanQrClick = {
                    previousRoute = AppRoute.HOME
                    currentRoute = AppRoute.QR_SCANNER
                },
                onAddCardClick = {
                    if (repository.isBackendConfigured) {
                        coroutineScope.launch {
                            refreshUserCards()
                        }
                    } else if (cards.isEmpty()) {
                        cards.addAll(demoCards())
                        paymentCards.clear()
                        paymentCards.addAll(cards.map { ExpenseDbMapper.toPaymentCardUi(it) })
                    }
                    currentRoute = AppRoute.SELECT_CARD
                },
                onOrganizeTripClick = {
                    currentRoute = AppRoute.CREATE_TRIP
                }
            )

            AppRoute.FRIEND_PROFILE -> {
                val activeFriend = selectedFriend
                if (activeFriend == null) {
                    currentRoute = AppRoute.HOME
                } else {
                    FriendProfileScreen(
                        friend = activeFriend,
                        repository = repository,
                        refreshKey = tripsRefreshKey,
                        onBackClick = { currentRoute = AppRoute.HOME },
                        onTransferClick = { sharedTrips, pendingPrompt ->
                            val targetAmount = pendingPrompt?.amountKopecks ?: 0L
                            transferTripId = pendingPrompt?.tripId
                                ?: sharedTrips.firstOrNull()?.trip?.id
                            transferRecipientId = activeFriend.id
                            transferRecipientName = activeFriend.name
                            transferPendingRequestIds = pendingPrompt?.requestIds ?: emptyList()
                            transferAmountKopecks = targetAmount
                            transferCard = pickTransferCard(targetAmount)
                            transferReturnRoute = AppRoute.FRIEND_PROFILE
                            currentRoute = AppRoute.TRANSFER_DEBT
                        },
                        onRemoveFriend = {
                            val friendId = activeFriend.id
                            val result = if (repository.isBackendConfigured && !friendId.isNullOrBlank()) {
                                repository.removeFriend(friendId)
                            } else {
                                Result.success(Unit)
                            }
                            result.onSuccess {
                                friends.removeAll { existing ->
                                    (friendId != null && existing.id == friendId) ||
                                        (friendId == null && existing.name == activeFriend.name)
                                }
                                selectedFriend = null
                                tripsRefreshKey++
                                currentRoute = AppRoute.HOME
                            }
                            result
                        },
                        onTripClick = { trip ->
                            selectedTrip = trip
                            tripDetailReturnRoute = AppRoute.FRIEND_PROFILE
                            currentRoute = AppRoute.TRIP_DETAIL
                        },
                        onTabSelected = { tab ->
                            when (tab) {
                                0 -> {
                                    selectedHomeTab = 0
                                    currentRoute = AppRoute.HOME
                                }
                                1 -> {
                                    selectedHomeTab = 1
                                    currentRoute = AppRoute.HOME
                                }
                                else -> currentRoute = AppRoute.PAYMENTS
                            }
                        }
                    )
                }
            }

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
                            if (tripDetailReturnRoute == AppRoute.FRIEND_PROFILE) {
                                currentRoute = AppRoute.FRIEND_PROFILE
                            } else {
                                selectedHomeTab = 1
                                currentRoute = AppRoute.HOME
                            }
                        },
                        onTripUpdated = { updated ->
                            selectedTrip = updated
                            tripsRefreshKey++
                            tripDetailRefreshKey++
                        },
                        onExpenseClick = { expense, splits, usersById, cardsById, overrideDelta ->
                            val currentUid = repository.currentUserId()
                            val organizerId = activeTrip.createdBy
                            val participantsById = usersById.mapValues { (_, profile) ->
                                ExpenseDbMapper.toTripParticipantUi(profile, null, organizerId)
                            }
                            selectedExpenseDto = expense
                            localReceiptPreviewBytes = null
                            isUploadingReceipt = false
                            receiptStatusMessage = null
                            selectedOperation = ExpenseDbMapper.toExpenseOperationUi(
                                expense = expense,
                                splits = splits,
                                participantsById = participantsById,
                                cardsById = cardsById,
                                currentUserId = currentUid,
                                overrideDeltaKopecks = overrideDelta
                            )
                            expenseDetailReturnRoute = AppRoute.TRIP_DETAIL
                            currentRoute = AppRoute.EXPENSE_DETAIL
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
                            if (tab == 2) {
                                currentRoute = AppRoute.PAYMENTS
                            } else {
                                selectedHomeTab = tab
                                currentRoute = AppRoute.HOME
                            }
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
                },
                refreshKey = tripDetailRefreshKey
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
                    currentRoute = AppRoute.PAYMENTS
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
                    if (!isIssuingCard) {
                        val createdStyle = when (selectedNewCardDesign) {
                            TravelCardDesign.METAL -> "travel_metal"
                            TravelCardDesign.GOLD -> "travel_gold"
                            TravelCardDesign.LEATHER -> "travel_leather"
                        }
                        val initialBalanceKopecks =
                            kotlin.random.Random.nextLong(10_000L, 20_001L) * 100L
                        val localFallback = CardDto(
                            id = "travel-1345-${kotlin.random.Random.nextInt(1000, 9999)}",
                            userId = repository.currentUserId() ?: "demo",
                            title = "T-travel",
                            last4 = "1345",
                            cardStyle = createdStyle,
                            balanceKopecks = initialBalanceKopecks
                        )
                        val applyCreatedCard: (CardDto) -> Unit = { created ->
                            if (cards.none { it.id == created.id }) {
                                cards.add(0, created)
                            }
                            val paymentUi = ExpenseDbMapper.toPaymentCardUi(created)
                            if (paymentCards.none { it.id == paymentUi.id }) {
                                paymentCards.add(0, paymentUi)
                            }
                            selectedCardId = created.id ?: created.last4
                            selectedCard = created
                            currentRoute = AppRoute.HOME
                        }

                        if (repository.isBackendConfigured) {
                            isIssuingCard = true
                            coroutineScope.launch {
                                try {
                                    repository.createCard(
                                        title = "T-travel",
                                        last4 = "1345",
                                        cardStyle = createdStyle,
                                        balanceKopecks = initialBalanceKopecks
                                    ).onSuccess { saved ->
                                        applyCreatedCard(saved)
                                    }.onFailure {
                                        applyCreatedCard(localFallback)
                                    }
                                } finally {
                                    isIssuingCard = false
                                }
                            }
                        } else {
                            applyCreatedCard(localFallback)
                        }
                    }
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
                    val normalized = code.trim()
                        .substringAfterLast("/")
                        .substringBefore("?")
                        .trim()
                        .uppercase()
                    if (repository.isBackendConfigured && normalized.length == 6) {
                        coroutineScope.launch {
                            repository.addFriendByCode(normalized).onSuccess { profile ->
                                if (profile != null) {
                                    val alreadyAdded = friends.any { existing ->
                                        (existing.id != null && existing.id == profile.id) ||
                                            (existing.id == null && existing.name == profile.name)
                                    }
                                    if (!alreadyAdded) {
                                        friends.add(
                                            FriendItem(
                                                name = profile.name,
                                                subtitle = "Добавлен в друзья по QR",
                                                hat = hatFromCode(profile.activeHatCode),
                                                id = profile.id,
                                                avatarPreset = profile.avatarPreset
                                            )
                                        )
                                    }
                                    val activeTripId = selectedTrip?.id
                                    if (previousRoute == AppRoute.EDIT_TRIP && !activeTripId.isNullOrBlank()) {
                                        repository.addMembersToTrip(activeTripId, listOf(profile.id))
                                        tripDetailRefreshKey++
                                        tripsRefreshKey++
                                    }
                                }
                                refreshFriendsOnce()
                            }.onFailure {
                                repository.joinTripByCode(normalized).onSuccess {
                                    tripsRefreshKey++
                                    tripDetailRefreshKey++
                                }
                            }
                        }
                    } else {
                        val friendName = normalized.ifBlank { code.trim() }.take(18)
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
                totalSpentKopecks = paymentsTotalSpentKopecks,
                totalTransfersKopecks = paymentsTotalTransfersKopecks,
                operations = paymentsFeedItems,
                isRefreshing = isRefreshingPayments,
                onRefresh = {
                    coroutineScope.launch {
                        isRefreshingPayments = true
                        try {
                            refreshPaymentsData()
                        } finally {
                            isRefreshingPayments = false
                        }
                    }
                },
                onAnalyticsClick = {},
                onOperationClick = { operation ->
                    val target = paymentTransferTargetById[operation.id] ?: return@PaymentsScreen
                    val amountAbs = kotlin.math.abs(operation.amountKopecks)
                    val card = pickTransferCard(amountAbs)
                    transferTripId = target.first
                    transferRecipientId = target.second
                    transferPendingRequestIds = listOfNotNull(paymentPendingRequestIdByFeedId[operation.id])
                    transferCard = card
                    transferAmountKopecks = amountAbs
                    transferRecipientName = operation.title
                    transferReturnRoute = AppRoute.PAYMENTS
                    currentRoute = AppRoute.TRANSFER_DEBT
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
                card = transferCard ?: paymentCards.firstOrNull(),
                initialAmountKopecks = transferAmountKopecks,
                onBackClick = { currentRoute = transferReturnRoute },
                onTransferClick = { amount, selected ->
                    val beforeBalance = selected.balanceKopecks
                    val afterBalance = (beforeBalance - amount).coerceAtLeast(0L)
                    transferAmountKopecks = amount
                    transferCardBeforeBalance = beforeBalance
                    transferCardAfterBalance = afterBalance
                    transferCard = selected.copy(balanceKopecks = afterBalance)
                    val cardIndex = paymentCards.indexOfFirst { it.id == selected.id }
                    if (cardIndex >= 0) {
                        paymentCards[cardIndex] = selected.copy(balanceKopecks = afterBalance)
                    }
                    val dtoIdx = cards.indexOfFirst { (it.id ?: it.last4) == selected.id }
                    if (dtoIdx >= 0) {
                        cards[dtoIdx] = cards[dtoIdx].copy(balanceKopecks = afterBalance)
                    }
                    if ((selectedCard?.id ?: selectedCard?.last4) == selected.id) {
                        selectedCard = selectedCard?.copy(balanceKopecks = afterBalance)
                    }

                    val tripId = transferTripId
                    val toUid = transferRecipientId
                    val pendingReqIds = transferPendingRequestIds
                    val fromUid = repository.currentUserId()
                    paymentsTotalTransfersKopecks += amount
                    paymentsFeedItems.add(
                        0,
                        ru.ttravel.app.ui.payments.PaymentFeedItemUi(
                            id = "optimistic_${selected.id}_${amount}_${paymentsFeedItems.size}",
                            dateGroup = "Сегодня",
                            title = transferRecipientName.ifBlank { "Перевод" },
                            category = "Переводы",
                            amountKopecks = -amount,
                            cardTitle = selected.title,
                            iconType = ru.ttravel.app.ui.payments.PaymentFeedIconType.TRANSFER
                        )
                    )
                    if (repository.isBackendConfigured) {
                        coroutineScope.launch {
                            val cardId = selected.id.takeIf { it.length == 36 }
                            if (!toUid.isNullOrBlank() && !fromUid.isNullOrBlank() && toUid != fromUid) {
                                val primaryReqId = pendingReqIds.firstOrNull()
                                val completedExisting = if (!primaryReqId.isNullOrBlank() && !tripId.isNullOrBlank()) {
                                    repository.completePendingTransferRequest(
                                        settlementId = primaryReqId,
                                        amountKopecks = amount,
                                        fromCardId = cardId
                                    ).getOrNull()
                                } else {
                                    null
                                }
                                if (completedExisting != null) {
                                    val extraIds = pendingReqIds.drop(1)
                                    if (extraIds.isNotEmpty()) {
                                        repository.deleteSettlements(extraIds)
                                    }
                                } else {
                                    repository.createSettlementOfflineFirst(
                                        tripId = tripId,
                                        fromUserId = fromUid,
                                        toUserId = toUid,
                                        amountKopecks = amount,
                                        fromCardId = cardId,
                                        kind = "transfer"
                                    )
                                }
                            }
                            if (cardId != null) {
                                repository.updateCardBalance(cardId, afterBalance)
                            }
                            transferPendingRequestIds = emptyList()
                            tripsRefreshKey++
                            tripDetailRefreshKey++
                            refreshUserCards()
                            refreshPaymentsData()
                        }
                    }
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
                balanceBeforeKopecks = transferCardBeforeBalance,
                balanceAfterKopecks = transferCardAfterBalance,
                cardStyle = transferCard?.cardStyle,
                onDoneClick = {
                    tripsRefreshKey++
                    tripDetailRefreshKey++
                    currentRoute = transferReturnRoute
                }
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
                    expenseDetailReturnRoute = AppRoute.TRIP_OPERATIONS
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

            AppRoute.EXPENSE_DETAIL -> {
                val operation = selectedOperation ?: ExpensePreviewSamples.asicsSplit
                ExpenseDetailScreen(
                    operation = operation,
                    onBackClick = { currentRoute = expenseDetailReturnRoute },
                    onSplitClick = {
                        splitSourceOperation = operation
                        splitSourceExpenseDto = selectedExpenseDto
                        splitAmountKopecks = kotlin.math.abs(operation.totalAmountKopecks)
                        splitAmountBackRoute = AppRoute.EXPENSE_DETAIL
                        currentRoute = AppRoute.CARD_SPLIT_AMOUNT
                    },
                    onEditSplitsClick = {
                        currentRoute = AppRoute.EDIT_EXPENSE_SPLITS
                    },
                    onUploadReceiptClick = { detailReceiptPicker() },
                    localReceiptPreviewBytes = localReceiptPreviewBytes,
                    isUploadingReceipt = isUploadingReceipt,
                    receiptStatusMessage = receiptStatusMessage,
                    onTabSelected = { tab ->
                        when (tab) {
                            0 -> { currentRoute = AppRoute.HOME; selectedHomeTab = 0 }
                            2 -> currentRoute = AppRoute.PAYMENTS
                            else -> { currentRoute = AppRoute.HOME; selectedHomeTab = tab }
                        }
                    }
                )
            }

            AppRoute.EDIT_EXPENSE_SPLITS -> {
                val operation = selectedOperation ?: ExpensePreviewSamples.asicsSplit
                val totalSplit = operation.splits.sumOf { it.shareKopecks }.takeIf { it > 0L }
                    ?: kotlin.math.abs(operation.splitDeltaKopecks ?: operation.totalAmountKopecks)
                val initialShares = operation.splits.ifEmpty {
                    splitKopecksEqually(totalSplit, splitParticipants)
                }
                EditExpenseSplitsScreen(
                    operation = operation,
                    totalSplitAmountKopecks = totalSplit,
                    initialShares = initialShares,
                    onBackClick = { currentRoute = AppRoute.EXPENSE_DETAIL },
                    onSaveChanges = { updatedShares ->
                        val expenseId = selectedExpenseDto?.id
                        val payerId = selectedExpenseDto?.paidByUserId ?: repository.currentUserId()
                        val othersTotal = updatedShares
                            .filter { it.participant.id != payerId }
                            .sumOf { it.shareKopecks }
                        if (repository.isBackendConfigured && !expenseId.isNullOrBlank()) {
                            coroutineScope.launch {
                                repository.updateExpenseSplits(
                                    expenseId = expenseId,
                                    splitAmountKopecks = othersTotal,
                                    splitMode = "custom",
                                    splits = updatedShares.map {
                                        SplitInputDto(
                                            userId = it.participant.id,
                                            shareAmountKopecks = it.shareKopecks
                                        )
                                    }
                                )
                                tripsRefreshKey++
                                tripDetailRefreshKey++
                            }
                        }
                        selectedOperation = operation.copy(
                            splits = updatedShares,
                            isSplit = true
                        )
                        currentRoute = AppRoute.EXPENSE_DETAIL
                    }
                )
            }

            AppRoute.SELECT_OPERATION_TO_SPLIT -> SelectOperationToSplitScreen(
                operations = tripUnsplitOperations,
                onBackClick = { currentRoute = AppRoute.HOME },
                onOperationSelected = { op ->
                    splitSourceOperation = op
                    splitSourceExpenseDto = unsplitExpenseDtoById[op.id]
                    splitAmountKopecks = 0L
                    splitAmountBackRoute = AppRoute.SELECT_OPERATION_TO_SPLIT
                    currentRoute = AppRoute.CARD_SPLIT_AMOUNT
                },
                onCashCalculationClick = {
                    splitSourceOperation = null
                    splitSourceExpenseDto = null
                    splitAmountKopecks = 0L
                    cashReceiptBytes = null
                    splitAmountBackRoute = AppRoute.SELECT_OPERATION_TO_SPLIT
                    currentRoute = AppRoute.CASH_EXPENSE_AMOUNT
                }
            )

            AppRoute.CARD_SPLIT_AMOUNT -> CardSplitAmountScreen(
                onBackClick = { currentRoute = splitAmountBackRoute },
                onNextClick = { amount ->
                    splitAmountKopecks = amount
                    splitSuccessOrigin = SplitSuccessOrigin.CARD_EXPENSE
                    currentRoute = AppRoute.SPLIT_PARTICIPANTS
                },
                initialAmountKopecks = splitAmountKopecks.takeIf { it > 0L },
                maxAmountKopecks = splitSourceOperation?.let { kotlin.math.abs(it.totalAmountKopecks) }
            )

            AppRoute.CASH_EXPENSE_AMOUNT -> CashExpenseAmountScreen(
                onBackClick = { currentRoute = AppRoute.SELECT_OPERATION_TO_SPLIT },
                onNextClick = { amount ->
                    splitAmountKopecks = amount
                    splitSuccessOrigin = SplitSuccessOrigin.CASH_EXPENSE
                    currentRoute = AppRoute.SPLIT_PARTICIPANTS
                },
                initialAmountKopecks = splitAmountKopecks.takeIf { it > 0L },
                receiptAttached = cashReceiptBytes != null,
                onAttachReceiptClick = { cashReceiptPicker() }
            )

            AppRoute.SPLIT_PARTICIPANTS -> SplitParticipantsScreen(
                amountToSplitKopecks = splitAmountKopecks,
                participants = splitParticipants,
                operation = splitSourceOperation,
                initialSelectedIds = splitParticipants.map { it.id }.toSet(),
                onBackClick = {
                    currentRoute = if (splitSuccessOrigin == SplitSuccessOrigin.CASH_EXPENSE) {
                        AppRoute.CASH_EXPENSE_AMOUNT
                    } else {
                        AppRoute.CARD_SPLIT_AMOUNT
                    }
                },
                onSplitEquallyClick = { chosen ->
                    selectedParticipants = chosen
                    splitMode = SplitMode.EQUAL
                    val equalShares = splitKopecksEqually(splitAmountKopecks, chosen)
                    saveSplitToBackend(equalShares, SplitMode.EQUAL)
                    currentRoute = AppRoute.SPLIT_SUCCESS
                },
                onSplitBySharesClick = { chosen ->
                    selectedParticipants = chosen
                    splitMode = SplitMode.BY_SHARES
                    currentRoute = AppRoute.SPLIT_MANUAL_SHARES
                }
            )

            AppRoute.SPLIT_MANUAL_SHARES -> SplitManualSharesScreen(
                amountToSplitKopecks = splitAmountKopecks,
                participants = selectedParticipants.ifEmpty { splitParticipants },
                operation = splitSourceOperation,
                onBackClick = { currentRoute = AppRoute.SPLIT_PARTICIPANTS },
                onRequestTransferClick = { shares ->
                    splitMode = SplitMode.BY_SHARES
                    saveSplitToBackend(shares, SplitMode.BY_SHARES)
                    currentRoute = AppRoute.SPLIT_SUCCESS
                }
            )

            AppRoute.SPLIT_SUCCESS -> SplitSuccessScreen(
                splitMode = splitMode,
                origin = splitSuccessOrigin,
                onReturnHomeClick = {
                    selectedHomeTab = 0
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
