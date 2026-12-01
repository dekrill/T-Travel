package ru.ttravel.app.ui.trips

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.ExpenseDto
import ru.ttravel.app.data.model.ExpenseSplitDto
import ru.ttravel.app.data.model.SettlementDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.TripMemberDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.domain.DebtCalculator
import ru.ttravel.app.domain.DebtTransfer
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TRedSoft
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TBudgetProgressBar
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.components.formatRubles
import ru.ttravel.app.ui.expenses.ExpenseDbMapper
import ru.ttravel.app.ui.expenses.TTravelBottomTabBar
import ru.ttravel.app.ui.media.TripCoverBackground
import ru.ttravel.app.ui.media.rememberGalleryImagePicker
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_gallery
import ttravel.shared.generated.resources.ic_settings

private val HeaderPurple = Color(0xFF8A3FFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripDetailScreen(
    trip: TripDto,
    repository: TTravelRepository,
    refreshKey: Int = 0,
    onBackClick: () -> Unit,
    onEditTripClick: () -> Unit,
    onTripUpdated: (TripDto) -> Unit = {},
    onExpenseClick: (ExpenseDto, List<ExpenseSplitDto>, Map<String, UserProfileDto>, Map<String, CardDto>, Long?) -> Unit = { _, _, _, _, _ -> },
    onSelectBottomTab: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isLoading by remember { mutableStateOf(true) }
    var isUploadingCover by remember { mutableStateOf(false) }
    var localCoverPreviewBytes by remember(trip.id, trip.coverUrl) { mutableStateOf<ByteArray?>(null) }
    var members by remember { mutableStateOf<List<TripMemberDto>>(emptyList()) }
    var usersById by remember { mutableStateOf<Map<String, UserProfileDto>>(emptyMap()) }
    var expenses by remember { mutableStateOf<List<ExpenseDto>>(emptyList()) }
    var splitsByExpenseId by remember { mutableStateOf<Map<String, List<ExpenseSplitDto>>>(emptyMap()) }
    var settlements by remember { mutableStateOf<List<SettlementDto>>(emptyList()) }
    var tripCard by remember { mutableStateOf<CardDto?>(null) }
    var cardsById by remember { mutableStateOf<Map<String, CardDto>>(emptyMap()) }
    var isRequestingDebts by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    val currentUserId = repository.currentUserId()

    val openCoverPicker = rememberGalleryImagePicker { imageBytes ->
        val tripId = trip.id
        if (tripId.isNullOrBlank()) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Сначала сохраните поездку в базе")
            }
            return@rememberGalleryImagePicker
        }
        localCoverPreviewBytes = imageBytes
        isUploadingCover = true
        coroutineScope.launch {
            val uploadResult = repository.uploadTripCover(tripId, imageBytes)
            uploadResult.onSuccess { publicUrl ->
                repository.updateTripCover(tripId, publicUrl).onSuccess { updatedTrip ->
                    isUploadingCover = false
                    onTripUpdated(updatedTrip)
                    snackbarHostState.showSnackbar("Обложка поездки обновлена")
                }.onFailure { err ->
                    isUploadingCover = false
                    localCoverPreviewBytes = null
                    snackbarHostState.showSnackbar(
                        err.message?.lineSequence()?.firstOrNull()?.take(120)
                            ?: "Не удалось сохранить обложку"
                    )
                }
            }.onFailure { err ->
                isUploadingCover = false
                localCoverPreviewBytes = null
                snackbarHostState.showSnackbar(
                    err.message?.lineSequence()?.firstOrNull()?.take(120)
                        ?: "Не удалось загрузить фото (проверьте бакет trip-covers)"
                )
            }
        }
    }

    suspend fun reloadTripDetail(showFullLoading: Boolean) {
        val tripId = trip.id
        if (showFullLoading) isLoading = true
        if (repository.isBackendConfigured && !tripId.isNullOrBlank()) {
            val loadedMembers = repository.fetchTripMembers(tripId).getOrDefault(emptyList())
            val loadedExpenses = repository.fetchTripExpenses(tripId).getOrDefault(emptyList())
            val expenseIds = loadedExpenses.mapNotNull { it.id }.filterNot { it.startsWith("pending-") }
            val loadedSplits = repository.fetchExpenseSplits(expenseIds).getOrDefault(emptyList())
            val loadedSettlements = repository.fetchSettlements(tripId).getOrDefault(emptyList())

            val userIdsToLoad = buildSet {
                add(trip.createdBy)
                loadedMembers.forEach { add(it.userId) }
                loadedExpenses.forEach { add(it.paidByUserId) }
                loadedSplits.forEach { add(it.userId) }
                loadedSettlements.forEach {
                    add(it.fromUserId)
                    add(it.toUserId)
                }
            }.toList()

            val loadedUsers = repository.fetchUsersByIds(userIdsToLoad).getOrDefault(emptyList())
            val loadedUserCards = repository.fetchCards().getOrDefault(emptyList())
            val linkedCard = trip.paymentCardId?.let { cardId ->
                loadedUserCards.firstOrNull { it.id == cardId }
                    ?: repository.fetchCardById(cardId).getOrNull()
            }

            members = loadedMembers
            usersById = loadedUsers.associateBy { it.id }
            expenses = loadedExpenses
            splitsByExpenseId = loadedSplits.groupBy { it.expenseId }
            settlements = loadedSettlements
            cardsById = loadedUserCards.mapNotNull { c -> c.id?.let { it to c } }.toMap()
            tripCard = linkedCard
        }
        if (showFullLoading) isLoading = false
    }

    LaunchedEffect(trip.id, refreshKey) {
        reloadTripDetail(showFullLoading = true)
    }

    val durationText = remember(trip.startDate, trip.endDate) {
        formatTripDuration(trip.startDate, trip.endDate)
    }

    val organizerId = remember(members, trip.createdBy) {
        members.firstOrNull { it.systemRole == "organizer" }?.userId ?: trip.createdBy
    }
    val isOrganizer = remember(members, trip.createdBy, currentUserId, organizerId) {
        val myMember = members.firstOrNull { it.userId == currentUserId }
        (myMember?.systemRole == "organizer") || (organizerId == currentUserId)
    }

    val organizerName = when {
        organizerId == currentUserId -> "Вы"
        usersById[organizerId] != null -> usersById.getValue(organizerId).name
        isLoading -> "..."
        else -> "Организатор"
    }

    val groupNames = remember(members, usersById, organizerId) {
        val others = members
            .filter { it.userId != organizerId }
            .mapNotNull { usersById[it.userId]?.name }
            .distinct()
        if (others.isEmpty()) "Пока только вы" else others.joinToString(", ")
    }

    var isHeaderCollapsed by remember { mutableStateOf(false) }

    val cardDisplay = remember(tripCard) {
        tripCard?.let { "T-bank ${it.title} • ${it.last4}" } ?: "Не привязана"
    }

    // Статистика из реальных операций БД
    val totalTripSpentKopecks = remember(expenses) {
        expenses
            .filter { it.status != "disputed" }
            .sumOf { it.totalAmountKopecks }
    }

    val mySpentKopecks = remember(expenses, currentUserId) {
        expenses
            .filter { it.status != "disputed" && it.paidByUserId == currentUserId }
            .sumOf { it.totalAmountKopecks }
    }

    val myTransfersKopecks = remember(settlements, currentUserId) {
        settlements
            .filter { it.kind == "transfer" && it.status == "completed" && it.fromUserId == currentUserId }
            .sumOf { it.amountKopecks }
    }

    val netBalances = remember(expenses, splitsByExpenseId, settlements) {
        DebtCalculator.calculateNetBalances(expenses, splitsByExpenseId, settlements)
    }

    val minimalTransfers: List<DebtTransfer> = remember(netBalances) {
        DebtCalculator.minimizeTransfers(netBalances)
    }

    val totalGroupDebtKopecks = remember(minimalTransfers) {
        minimalTransfers.sumOf { it.amountKopecks }
    }

    val userDeltasByExpenseId = remember(expenses, splitsByExpenseId, settlements, currentUserId) {
        ExpenseDbMapper.computeExpenseUserDeltas(
            expenses = expenses,
            splitsByExpenseId = splitsByExpenseId,
            settlements = settlements,
            currentUserId = currentUserId
        )
    }

    val groupedExpenses = remember(expenses) {
        expenses.groupBy { formatDayGroupHeader(it.occurredAt) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TWhite)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    coroutineScope.launch {
                        isRefreshing = true
                        try {
                            reloadTripDetail(showFullLoading = false)
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                // Верхняя шапка поездки с закруглённым нижним краем и тенью
                val hasCover = !trip.coverUrl.isNullOrBlank() || localCoverPreviewBytes != null
                val headerContentColor = if (hasCover) TWhite else TBlack
                val headerArrowColor = if (hasCover) TWhite else HeaderPurple

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    color = TWhite,
                    shadowElevation = 6.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (hasCover) {
                            TripCoverBackground(
                                coverUrl = trip.coverUrl,
                                localPreviewBytes = localCoverPreviewBytes,
                                modifier = Modifier.matchParentSize()
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .padding(horizontal = 20.dp)
                                .padding(top = 10.dp, bottom = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { onBackClick() },
                                contentAlignment = Alignment.CenterStart
                            ) {
                                ru.ttravel.app.ui.components.TBackArrowIcon(color = headerArrowColor)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = trip.title,
                                    fontSize = 30.sp,
                                    lineHeight = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = headerContentColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { onEditTripClick() },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_settings),
                                        contentDescription = "Настройки поездки",
                                        tint = headerContentColor,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = !isUploadingCover) {
                                            openCoverPicker()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isUploadingCover) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = headerContentColor,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_gallery),
                                            contentDescription = "Выбрать обложку поездки",
                                            tint = headerContentColor,
                                            modifier = Modifier.size(23.dp)
                                        )
                                    }
                                }
                            }

                            val headerParticipants = remember(members, usersById, organizerId) {
                                members
                                    .filter { it.userId != organizerId }
                                    .mapNotNull { usersById[it.userId] }
                                    .distinctBy { it.id }
                                    .ifEmpty { listOfNotNull(usersById[organizerId]) }
                            }

                            AnimatedVisibility(
                                visible = !isHeaderCollapsed,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(14.dp))

                                    TripMetaLine("Время путешествия: $durationText", color = headerContentColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TripMetaLine("Организатор: $organizerName", color = headerContentColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TripMetaLine("Карта путешествия: $cardDisplay", color = headerContentColor)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    TripMetaLine("Группа: $groupNames", color = headerContentColor)

                                    if (headerParticipants.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            headerParticipants.take(5).forEach { participant ->
                                                TAvatar(
                                                    name = participant.name,
                                                    role = TripRole.MEMBER,
                                                    hat = hatFromCode(participant.activeHatCode),
                                                    avatarPreset = participant.avatarPreset,
                                                    size = 52.dp,
                                                    borderColorOverride = TWhite,
                                                    backgroundColorOverride = TWhite
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .pointerInput(Unit) {
                                        detectTapGestures(
                                            onTap = { isHeaderCollapsed = !isHeaderCollapsed }
                                        )
                                    }
                                    .pointerInput(Unit) {
                                        detectVerticalDragGestures(
                                            onVerticalDrag = { change, dragAmount ->
                                                change.consume()
                                                if (dragAmount < -2f) isHeaderCollapsed = true
                                                else if (dragAmount > 2f) isHeaderCollapsed = false
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .height(3.5.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (hasCover) Color.White.copy(alpha = 0.85f)
                                            else Color(0xFF3A3A3C)
                                        )
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 20.dp, bottom = 24.dp)
                ) {
                    Text(
                        text = "Операции путешествия",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatTile(
                            amountKopecks = mySpentKopecks,
                            label = "Мои траты",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            amountKopecks = myTransfersKopecks,
                            label = "Мои переводы",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TBudgetProgressBar(
                        spentKopecks = totalTripSpentKopecks,
                        budgetKopecks = trip.budgetKopecks ?: 0L
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Карточка «Долг группы»
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = TLightGray
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = formatKopecksWithRuble(totalGroupDebtKopecks),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TBlack,
                                        style = TextStyle(fontFeatureSettings = "tnum")
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Долг группы",
                                        fontSize = 14.sp,
                                        color = TSecondaryText
                                    )
                                }

                                Text(
                                    text = if (isRequestingDebts) "Отправка..." else "Запросить",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (minimalTransfers.isNotEmpty()) TSecondaryText else TSecondaryText.copy(alpha = 0.5f),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = minimalTransfers.isNotEmpty() && !isRequestingDebts) {
                                            val tripId = trip.id ?: return@clickable
                                            isRequestingDebts = true
                                            coroutineScope.launch {
                                                var sent = 0
                                                for (transfer in minimalTransfers) {
                                                    // Сравниваем не отдельные строки, а сумму уже выставленных
                                                    // запросов: долг может быть разбит на несколько запросов.
                                                    val alreadyRequested = settlements
                                                        .filter {
                                                            it.kind == "request" &&
                                                                it.status == "pending" &&
                                                                it.fromUserId == transfer.fromUserId &&
                                                                it.toUserId == transfer.toUserId
                                                        }
                                                        .sumOf { it.amountKopecks }
                                                    val amountToRequest = (transfer.amountKopecks - alreadyRequested)
                                                        .coerceAtLeast(0L)
                                                    if (amountToRequest > 0L) {
                                                        repository.createSettlementOfflineFirst(
                                                            tripId = tripId,
                                                            fromUserId = transfer.fromUserId,
                                                            toUserId = transfer.toUserId,
                                                            amountKopecks = amountToRequest,
                                                            kind = "request"
                                                        ).onSuccess { sent++ }
                                                    }
                                                }
                                                settlements = repository.fetchSettlements(tripId).getOrDefault(settlements)
                                                isRequestingDebts = false
                                                snackbarHostState.showSnackbar(
                                                    if (sent > 0) "Запрос на перевод отправлен ($sent)" else "Запрос уже отправлен"
                                                )
                                            }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (minimalTransfers.isEmpty()) {
                                Text(
                                    text = "Все расчёты в группе закрыты",
                                    fontSize = 14.sp,
                                    color = TSecondaryText
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    minimalTransfers.forEach { transfer ->
                                        val debtorName = usersById[transfer.fromUserId]?.name ?: "Участник"
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = debtorName,
                                                fontSize = 16.sp,
                                                color = TBlack
                                            )
                                            Text(
                                                text = formatKopecksWithRuble(transfer.amountKopecks, spaceBeforeRuble = false),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = TBlack,
                                                style = TextStyle(fontFeatureSettings = "tnum")
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = TBlack,
                                strokeWidth = 2.5.dp
                            )
                        }
                    } else if (expenses.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = TLightGray
                        ) {
                            Text(
                                text = "В этой поездке пока нет операций",
                                fontSize = 15.sp,
                                color = TSecondaryText,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    } else {
                        groupedExpenses.forEach { (dayLabel, dayExpenses) ->
                            Text(
                                text = dayLabel,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TBlack,
                                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                dayExpenses.forEach { expense ->
                                    val splits = splitsByExpenseId[expense.id].orEmpty()
                                    val expKey = expense.id ?: expense.idempotencyKey
                                    val userDeltaKopecks = userDeltasByExpenseId[expKey]
                                        ?: ExpenseDbMapper.computeUserDeltaForExpense(
                                            expense = expense,
                                            splits = splits,
                                            currentUserId = currentUserId
                                        )
                                    val paymentLabel = when {
                                        expense.paymentType == "cash" -> "Наличные"
                                        expense.cardId != null -> cardsById[expense.cardId]?.title ?: "Карта"
                                        else -> "Карта"
                                    }

                                    ExpenseFeedRow(
                                        expense = expense,
                                        userDeltaKopecks = userDeltaKopecks,
                                        paymentLabel = paymentLabel,
                                        onClick = { onExpenseClick(expense, splits, usersById, cardsById, userDeltaKopecks) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }
            }
            }

            // Нижний таб-бар как на макете
            TTravelBottomTabBar(
                selectedTabIndex = 1,
                onTabSelected = { tab ->
                    if (tab == 1) onBackClick() else onSelectBottomTab(tab)
                }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
        )
    }
}

@Composable
private fun TripMetaLine(text: String, color: Color = TBlack) {
    Text(
        text = text,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = color
    )
}

@Composable
private fun StatTile(
    amountKopecks: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = TLightGray
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
            Text(
                text = formatKopecksWithRuble(amountKopecks),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                color = TSecondaryText
            )
        }
    }
}

@Composable
private fun ExpenseFeedRow(
    expense: ExpenseDto,
    userDeltaKopecks: Long,
    paymentLabel: String,
    onClick: () -> Unit
) {
    val isDisputed = expense.status == "disputed"
    val isPending = expense.id?.startsWith("pending-") == true

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .padding(vertical = 2.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(TLightGray),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = expense.merchantName.take(2).uppercase(),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = expense.merchantName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TBlack
                )
                if (isPending) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Офлайн",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TSecondaryText
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = expense.category,
                fontSize = 13.sp,
                color = TSecondaryText
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            val totalStr = formatKopecksWithRuble(expense.totalAmountKopecks, spaceBeforeRuble = false)
            if (userDeltaKopecks != 0L) {
                val deltaStr = formatSignedKopecksWithRuble(userDeltaKopecks)
                val deltaColor = if (userDeltaKopecks > 0L) TGreen else TRed
                Text(
                    text = buildAnnotatedString {
                        append("$totalStr / ")
                        withStyle(SpanStyle(color = deltaColor, fontWeight = FontWeight.SemiBold)) {
                            append(deltaStr)
                        }
                    },
                    fontSize = 15.sp,
                    color = TBlack,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            } else {
                Text(
                    text = totalStr,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack,
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = paymentLabel,
                fontSize = 13.sp,
                color = TSecondaryText
            )
        }
    }
}

private fun formatTripDuration(startIso: String, endIso: String): String {
    val start = CalendarDate.parseIsoOrNull(startIso)
    val end = CalendarDate.parseIsoOrNull(endIso)
    if (start == null || end == null) return "—"
    val days = CalendarDate.daysInclusive(start, end)
    val mod100 = days % 100
    val mod10 = days % 10
    val word = when {
        mod100 in 11..14 -> "дней"
        mod10 == 1 -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
    return "$days $word"
}

private fun formatDayGroupHeader(occurredAt: String?): String {
    if (occurredAt.isNullOrBlank()) return "Сегодня"
    val datePart = occurredAt.take(10)
    val parsed = CalendarDate.parseIsoOrNull(datePart) ?: return "Недавние"
    return parsed.toDayMonthGenitive(includeYear = false)
}

private fun formatKopecksWithRuble(kopecks: Long, spaceBeforeRuble: Boolean = true): String {
    val absVal = kotlin.math.abs(kopecks)
    val rubles = absVal / 100L
    val rem = absVal % 100L
    val sign = if (kopecks < 0) "-" else ""
    val rubStr = formatRubles(rubles)
    val numPart = if (rem == 0L) {
        "$sign$rubStr"
    } else {
        "$sign$rubStr,${rem.toString().padStart(2, '0')}"
    }
    return if (spaceBeforeRuble) "$numPart ₽" else "${numPart}₽"
}

private fun formatSignedKopecksWithRuble(kopecks: Long): String {
    val prefix = if (kopecks > 0L) "+" else ""
    return prefix + formatKopecksWithRuble(kopecks, spaceBeforeRuble = false)
}
