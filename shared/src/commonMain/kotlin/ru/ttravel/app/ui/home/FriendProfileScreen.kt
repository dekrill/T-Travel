package ru.ttravel.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackArrowIcon
import ru.ttravel.app.ui.expenses.TTravelBottomTabBar
import ru.ttravel.app.ui.media.TripCoverBackground
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.trips.formatDurationDaysRu
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.avatar_female
import ttravel.shared.generated.resources.avatar_male

data class SharedFriendTripUi(
    val trip: TripDto,
    val friendRoleText: String,
    val durationText: String
)

private val FigmaTitleColor = Color(0xFF303030)
private val FigmaMutedColor = Color(0xFF929498)
private val PurpleBackColor = Color(0xFF8A3FFC)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FriendProfileScreen(
    friend: FriendItem,
    repository: TTravelRepository,
    refreshKey: Int = 0,
    onBackClick: () -> Unit,
    onTransferClick: (sharedTrips: List<SharedFriendTripUi>, pendingPrompt: PendingTransferPrompt?) -> Unit,
    onRemoveFriend: suspend () -> Result<Unit>,
    onTripClick: (TripDto) -> Unit,
    onTabSelected: (Int) -> Unit
) {
    var displayName by remember(friend) { mutableStateOf(friend.name) }
    var avatarPreset by remember(friend) { mutableStateOf(friend.avatarPreset) }
    var sharedTrips by remember(friend.id) { mutableStateOf<List<SharedFriendTripUi>>(emptyList()) }
    var pendingPrompt by remember(friend.id) { mutableStateOf<PendingTransferPrompt?>(null) }
    var isLoading by remember(friend.id) { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    var isSheetExpanded by remember { mutableStateOf(false) }
    var showRemoveDialog by remember { mutableStateOf(false) }
    var isRemoving by remember { mutableStateOf(false) }
    var removeError by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    suspend fun loadFriendData(showSpinner: Boolean) {
        if (showSpinner) isLoading = true
        val friendId = friend.id
        if (!repository.isBackendConfigured || friendId.isNullOrBlank()) {
            isLoading = false
            return
        }

        repository.fetchUsersByIds(listOf(friendId)).onSuccess { users ->
            users.firstOrNull()?.let { profile ->
                displayName = profile.name
                avatarPreset = profile.avatarPreset
            }
        }

        val currentUid = repository.currentUserId()
        val trips = repository.fetchTrips().getOrDefault(emptyList())
        val tripIds = trips.mapNotNull { it.id }
        val allMembers = repository.fetchTripMembersForTrips(tripIds).getOrDefault(emptyList())
        val membersByTrip = allMembers.groupBy { it.tripId }

        val matchedTrips = trips.mapNotNull { trip ->
            val tripId = trip.id
            val members = tripId?.let { membersByTrip[it] }.orEmpty()
            val friendMembership = members.firstOrNull { it.userId == friendId }
            val isFriendCreator = trip.createdBy == friendId
            if (friendMembership == null && !isFriendCreator) {
                null
            } else {
                val roleValue = when {
                    friendMembership != null && friendMembership.travelRole.isNotBlank() ->
                        friendMembership.travelRole
                    friendMembership?.systemRole == "organizer" || isFriendCreator ->
                        "Организатор"
                    else -> "Участник"
                }
                SharedFriendTripUi(
                    trip = trip,
                    friendRoleText = "Роль ${toGenitiveName(displayName)}: $roleValue",
                    durationText = "Время путешествия: ${formatDurationDaysRu(trip.startDate, trip.endDate)}"
                )
            }
        }
        sharedTrips = matchedTrips

        if (!currentUid.isNullOrBlank() && tripIds.isNotEmpty()) {
            val settlements = repository.fetchSettlementsForTrips(tripIds).getOrDefault(emptyList())
            val pendingToFriend = settlements.filter {
                it.kind == "request" &&
                    it.status == "pending" &&
                    it.fromUserId == currentUid &&
                    it.toUserId == friendId
            }
            pendingPrompt = if (pendingToFriend.isNotEmpty()) {
                val byTrip = pendingToFriend
                    .mapNotNull { st -> st.tripId?.let { it to st } }
                    .groupBy({ it.first }, { it.second })
                    .maxByOrNull { (_, list) -> list.sumOf { it.amountKopecks } }
                byTrip?.let { (tripId, items) ->
                    PendingTransferPrompt(
                        tripId = tripId,
                        toUserId = friendId,
                        recipientName = displayName,
                        amountKopecks = items.sumOf { it.amountKopecks },
                        requestIds = items.mapNotNull { it.id }
                    )
                }
            } else {
                null
            }
        } else {
            pendingPrompt = null
        }

        if (showSpinner) isLoading = false
    }

    LaunchedEffect(friend.id, refreshKey) {
        loadFriendData(showSpinner = true)
    }

    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = { if (!isRemoving) showRemoveDialog = false },
            title = { Text("Удалить друга", fontWeight = FontWeight.Bold, color = TBlack) },
            text = {
                Column {
                    Text(
                        text = "Удалить $displayName из списка друзей?",
                        color = TBlack
                    )
                    if (!removeError.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = removeError!!, color = TRed, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isRemoving,
                    onClick = {
                        isRemoving = true
                        removeError = null
                        coroutineScope.launch {
                            onRemoveFriend().onSuccess {
                                isRemoving = false
                                showRemoveDialog = false
                            }.onFailure { err ->
                                isRemoving = false
                                removeError = err.message ?: "Не удалось удалить друга"
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (isRemoving) "Удаляем..." else "Удалить",
                        color = TRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isRemoving,
                    onClick = { showRemoveDialog = false }
                ) {
                    Text("Отмена", color = TSecondaryText)
                }
            },
            containerColor = TWhite
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackClick),
                    contentAlignment = Alignment.CenterStart
                ) {
                    TBackArrowIcon()
                }
            }

            AnimatedVisibility(
                visible = !isSheetExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val avatarRes = if (avatarPreset.equals("female", ignoreCase = true)) {
                        AvatarPreset.FEMALE.drawableRes
                    } else {
                        AvatarPreset.MALE.drawableRes
                    }

                    Box(
                        modifier = Modifier
                            .size(132.dp)
                            .clip(CircleShape)
                            .background(TLightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(avatarRes),
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = displayName,
                        fontSize = 30.sp,
                        lineHeight = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaTitleColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = formatSharedTripsCountRu(sharedTrips.size),
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        color = FigmaMutedColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        FriendCircleActionButton(
                            label = "Перевести",
                            onClick = { onTransferClick(sharedTrips, pendingPrompt) }
                        ) {
                            Canvas(modifier = Modifier.size(width = 20.dp, height = 16.5.dp)) {
                                val stroke = 2.dp.toPx()
                                val midY = size.height / 2f
                                drawLine(
                                    color = FigmaTitleColor,
                                    start = Offset(0f, midY),
                                    end = Offset(size.width, midY),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                val headPath = Path().apply {
                                    moveTo(size.width * 0.58f, size.height * 0.12f)
                                    lineTo(size.width, midY)
                                    lineTo(size.width * 0.58f, size.height * 0.88f)
                                }
                                drawPath(
                                    path = headPath,
                                    color = FigmaTitleColor,
                                    style = Stroke(
                                        width = stroke,
                                        cap = StrokeCap.Round,
                                        join = StrokeJoin.Round
                                    )
                                )
                            }
                        }

                        FriendCircleActionButton(
                            label = "Удалить",
                            onClick = { showRemoveDialog = true }
                        ) {
                            Canvas(modifier = Modifier.size(19.dp)) {
                                val stroke = 2.dp.toPx()
                                drawLine(
                                    color = FigmaTitleColor,
                                    start = Offset(size.width * 0.12f, size.height * 0.12f),
                                    end = Offset(size.width * 0.88f, size.height * 0.88f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = FigmaTitleColor,
                                    start = Offset(size.width * 0.88f, size.height * 0.12f),
                                    end = Offset(size.width * 0.12f, size.height * 0.88f),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))
                }
            }

            // Выдвижная нижняя шторка «История путешествий с ...»
            val sheetShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = sheetShape,
                color = TWhite,
                shadowElevation = 12.dp
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = { isSheetExpanded = !isSheetExpanded }
                                )
                            }
                            .pointerInput(Unit) {
                                detectVerticalDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (dragAmount < -2f) isSheetExpanded = true
                                    else if (dragAmount > 2f) isSheetExpanded = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 4.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFD1D5DB))
                        )
                    }

                    Text(
                        text = "История путешествий ${toInstrumentalWithPrefix(displayName)}",
                        fontSize = 21.sp,
                        lineHeight = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaTitleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PullToRefreshBox(
                        isRefreshing = isRefreshing,
                        onRefresh = {
                            coroutineScope.launch {
                                isRefreshing = true
                                try {
                                    loadFriendData(showSpinner = false)
                                } finally {
                                    isRefreshing = false
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when {
                            isLoading -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = FigmaTitleColor,
                                        strokeWidth = 2.5.dp
                                    )
                                }
                            }
                            sharedTrips.isEmpty() -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                        .padding(horizontal = 24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Пока нет совместных путешествий",
                                        fontSize = 15.sp,
                                        color = FigmaMutedColor,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            else -> {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        bottom = 20.dp
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(
                                        sharedTrips,
                                        key = { it.trip.id ?: it.trip.title }
                                    ) { item ->
                                        SharedTripCard(
                                            item = item,
                                            onClick = { onTripClick(item.trip) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        TTravelBottomTabBar(
            selectedTabIndex = 0,
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun FriendCircleActionButton(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            modifier = Modifier.size(59.dp),
            shape = CircleShape,
            color = TWhite,
            shadowElevation = 12.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            color = FigmaMutedColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SharedTripCard(
    item: SharedFriendTripUi,
    onClick: () -> Unit
) {
    val coverUrl = item.trip.coverUrl
    val hasCover = !coverUrl.isNullOrBlank()
    val titleColor = if (hasCover) Color.White else FigmaTitleColor
    val metaColor = if (hasCover) Color.White.copy(alpha = 0.9f) else Color(0xFF6B7280)
    val chevronColor = if (hasCover) Color.White else Color(0xFF9CA3AF)

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(134.dp),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFF2F3F5),
        shadowElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (hasCover) {
                TripCoverBackground(
                    coverUrl = coverUrl,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 22.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(end = 22.dp)
                ) {
                    Text(
                        text = item.trip.title,
                        fontSize = 28.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = item.friendRoleText,
                        fontSize = 15.sp,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.durationText,
                        fontSize = 15.sp,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "›",
                    fontSize = 28.sp,
                    color = chevronColor,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
        }
    }
}

private fun formatSharedTripsCountRu(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val noun = when {
        mod10 == 1 && mod100 != 11 -> "поездка"
        mod10 in 2..4 && mod100 !in 12..14 -> "поездки"
        else -> "поездок"
    }
    return "$count $noun вместе"
}

private fun toGenitiveName(name: String): String {
    val clean = name.trim()
    if (clean.length < 2) return clean
    return when {
        clean.endsWith("а") -> {
            val prev = clean[clean.length - 2].lowercaseChar()
            val ending = if (prev in setOf('г', 'к', 'х', 'ж', 'ч', 'ш', 'щ')) "и" else "ы"
            clean.dropLast(1) + ending
        }
        clean.endsWith("я") -> clean.dropLast(1) + "и"
        clean.endsWith("й") -> clean.dropLast(1) + "я"
        clean.endsWith("ь") -> clean.dropLast(1) + "я"
        clean.last().lowercaseChar() !in setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я') ->
            clean + "а"
        else -> clean
    }
}

private fun toInstrumentalWithPrefix(name: String): String {
    val clean = name.trim()
    if (clean.isEmpty()) return "вместе"
    val instrumental = when {
        clean.length < 2 -> clean
        clean.endsWith("а") -> clean.dropLast(1) + "ой"
        clean.endsWith("я") -> clean.dropLast(1) + "ей"
        clean.endsWith("й") -> clean.dropLast(1) + "ем"
        clean.endsWith("ь") -> clean.dropLast(1) + "ем"
        clean.last().lowercaseChar() !in setOf('а', 'е', 'ё', 'и', 'о', 'у', 'ы', 'э', 'ю', 'я') ->
            clean + "ом"
        else -> clean
    }
    return "с $instrumental"
}
