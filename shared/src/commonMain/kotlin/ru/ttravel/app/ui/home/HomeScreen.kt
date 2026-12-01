package ru.ttravel.app.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.currentCalendarDate
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.cards.CardMiniArtwork
import ru.ttravel.app.ui.cards.formatKopecks
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.expenses.TTravelBottomTabBar
import ru.ttravel.app.ui.expenses.formatEditableKopecks
import ru.ttravel.app.ui.media.TripCoverBackground
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.qr.QrCodeModalOverlay
import ru.ttravel.app.ui.trips.TripsScreen
import ru.ttravel.app.ui.trips.formatDurationDaysRu
import ru.ttravel.app.ui.trips.resolveMyTripRoleText
import ru.ttravel.app.ui.trips.selectNearestTrip
import ru.ttravel.app.util.rememberClipboardWriter
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_edit_pencil
import ttravel.shared.generated.resources.ic_link
import ttravel.shared.generated.resources.ic_plus_bold
import ttravel.shared.generated.resources.ic_qr_scan
import ttravel.shared.generated.resources.ic_ruble_badge
import ttravel.shared.generated.resources.story_currency
import ttravel.shared.generated.resources.story_dispute
import ttravel.shared.generated.resources.story_hats
import ttravel.shared.generated.resources.story_jewelry
import ttravel.shared.generated.resources.story_packing
import ttravel.shared.generated.resources.story_roaming
import ttravel.shared.generated.resources.story_safety
import ttravel.shared.generated.resources.story_split
import ttravel.shared.generated.resources.story_update

data class FriendItem(
    val name: String,
    val subtitle: String,
    val hat: CountryHat = CountryHat.NONE,
    val id: String? = null,
    val avatarPreset: String = "male"
)

data class PendingTransferPrompt(
    val tripId: String,
    val toUserId: String,
    val recipientName: String,
    val amountKopecks: Long,
    val requestIds: List<String> = emptyList()
)

private val AllStoryTitles = listOf(
    "Техника безопасности",
    "Что взять с собой?",
    "Обновление приложения",
    "Новые украшения",
    "Как делить счета?",
    "Курс валют в поездке",
    "Шляпы за страны",
    "Связь без роуминга",
    "Спорные траты"
)

/** Иллюстрация-фон для каждой сториз (3D-рендер в стиле онбординга). */
private val StoryArtworks: Map<String, DrawableResource> = mapOf(
    "Техника безопасности" to Res.drawable.story_safety,
    "Что взять с собой?" to Res.drawable.story_packing,
    "Обновление приложения" to Res.drawable.story_update,
    "Новые украшения" to Res.drawable.story_jewelry,
    "Как делить счета?" to Res.drawable.story_split,
    "Курс валют в поездке" to Res.drawable.story_currency,
    "Шляпы за страны" to Res.drawable.story_hats,
    "Связь без роуминга" to Res.drawable.story_roaming,
    "Спорные траты" to Res.drawable.story_dispute
)

/**
 * Главный экран профиля и поездок.
 * Верхний блок (поиск + профиль) — белая карточка с тенью и закруглением снизу.
 * В развёрнутом состоянии внутри карточки отображается лента сториз и подпись,
 * серая полоска-подсказка — внизу карточки под ними.
 * При вертикальном скролле страницы сториз и подпись сворачиваются, остаются
 * поиск, профиль и серая полоска под профилем. Полоска также интерактивна:
 * тап переключает состояние, drag вверх/вниз сворачивает/разворачивает блок.
 * Вкладка «Поездки» (selectedTab == 1) рендерит TripsScreen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userName: String,
    avatarPreset: AvatarPreset,
    friends: List<FriendItem>,
    onScanQrClick: () -> Unit,
    repository: TTravelRepository = remember { TTravelRepository() },
    userInviteCode: String? = null,
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    tripsRefreshKey: Int = 0,
    onTripClick: (TripDto) -> Unit = {},
    onSplitBillClick: (TripDto) -> Unit = onTripClick,
    onTransferRequestClick: (PendingTransferPrompt) -> Unit = {},
    onOrganizeTripClick: () -> Unit = {},
    onFriendClick: (FriendItem) -> Unit = {},
    onFriendAdded: (UserProfileDto) -> Unit = {},
    onRefreshFriends: () -> Unit = {},
    onRefreshCards: suspend () -> Unit = {},
    selectedCard: CardDto? = null,
    onAddCardClick: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCopiedBanner by remember { mutableStateOf(false) }
    var bannerText by remember { mutableStateOf("Ссылка скопирована") }
    var nearestTrip by remember { mutableStateOf<TripDto?>(null) }
    var nearestTripRoleText by remember { mutableStateOf("Моя роль: Организатор") }
    var pendingTransfer by remember { mutableStateOf<PendingTransferPrompt?>(null) }
    var isRefreshingHome by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    suspend fun reloadHomeData() {
        if (!repository.isBackendConfigured) {
            nearestTrip = null
            pendingTransfer = null
            return
        }
        repository.fetchTrips().onSuccess { fetched ->
            val chosen = selectNearestTrip(fetched, currentCalendarDate().toEpochDay())
            nearestTrip = chosen
            val chosenId = chosen?.id
            if (chosen != null && !chosenId.isNullOrBlank()) {
                val uid = repository.currentUserId()
                var myMembership: ru.ttravel.app.data.model.TripMemberDto? = null
                repository.fetchTripMembers(chosenId).onSuccess { members ->
                    myMembership = members.firstOrNull { it.userId == uid }
                }
                nearestTripRoleText = resolveMyTripRoleText(
                    trip = chosen,
                    membership = myMembership,
                    currentUserId = uid
                )

                val settlements = repository.fetchSettlements(chosenId).getOrDefault(emptyList())
                val myPending = settlements.filter {
                    it.kind == "request" &&
                        it.status == "pending" &&
                        it.fromUserId == uid
                }
                if (myPending.isNotEmpty()) {
                    val targetGroup = myPending
                        .groupBy { it.toUserId }
                        .maxByOrNull { (_, list) -> list.sumOf { it.amountKopecks } }
                    if (targetGroup != null) {
                        val toUserId = targetGroup.key
                        val totalAmount = targetGroup.value.sumOf { it.amountKopecks }
                        val reqIds = targetGroup.value.mapNotNull { it.id }
                        val recipientName = repository.fetchUsersByIds(listOf(toUserId))
                            .getOrDefault(emptyList())
                            .firstOrNull()?.name ?: "Организатор"
                        pendingTransfer = PendingTransferPrompt(
                            tripId = chosenId,
                            toUserId = toUserId,
                            recipientName = recipientName,
                            amountKopecks = totalAmount,
                            requestIds = reqIds
                        )
                    } else {
                        pendingTransfer = null
                    }
                } else {
                    pendingTransfer = null
                }
            } else {
                pendingTransfer = null
            }
        }.onFailure {
            if (nearestTrip == null) {
                pendingTransfer = null
            }
        }
    }

    LaunchedEffect(tripsRefreshKey, selectedTab) {
        if (selectedTab != 0) return@LaunchedEffect
        if (!repository.isBackendConfigured) {
            nearestTrip = null
            pendingTransfer = null
            return@LaunchedEffect
        }
        while (true) {
            reloadHomeData()
            delay(4_000L)
        }
    }

    // Модальное окно своего QR-кода
    var showMyQrModal by remember { mutableStateOf(false) }
    var wasQrModalOpen by remember { mutableStateOf(false) }
    var resolvedInviteCode by remember(userInviteCode) { mutableStateOf(userInviteCode) }
    var isLoadingQrCode by remember { mutableStateOf(false) }

    LaunchedEffect(showMyQrModal) {
        if (showMyQrModal) {
            wasQrModalOpen = true
            while (true) {
                onRefreshFriends()
                delay(2500)
            }
        } else if (wasQrModalOpen) {
            wasQrModalOpen = false
            onRefreshFriends()
        }
    }

    LaunchedEffect(showMyQrModal, userInviteCode) {
        if (!showMyQrModal) return@LaunchedEffect
        val existing = userInviteCode?.takeIf { it.isNotBlank() }
        if (existing != null) {
            resolvedInviteCode = existing
            return@LaunchedEffect
        }
        if (resolvedInviteCode.isNullOrBlank() && repository.isBackendConfigured) {
            isLoadingQrCode = true
            repository.ensureSignedIn(defaultName = userName).onSuccess { profile ->
                resolvedInviteCode = profile.inviteCode
            }
            isLoadingQrCode = false
        }
    }

    val copyToClipboard = rememberClipboardWriter()

    // Ссылка на свой профиль: используем invite_code пользователя для корректного поиска
    val profileLink = remember(userName, userInviteCode) {
        val slug = userInviteCode?.takeIf { it.isNotBlank() }
            ?: userName.trim().replace(' ', '_')
        "https://ttravel.app/profile/$slug"
    }

    val scrollState = rememberScrollState()
    // Сворачиваем шапку при скролле вниз; реагируем только на пересечение порога
    var isCollapsed by remember { mutableStateOf(false) }
    var prevScrollOffset by remember { mutableStateOf(0) }
    LaunchedEffect(scrollState.value) {
        val offset = scrollState.value
        if (prevScrollOffset <= 80 && offset > 80) {
            isCollapsed = true
        } else if (prevScrollOffset >= 20 && offset < 20) {
            isCollapsed = false
        }
        prevScrollOffset = offset
    }

    LaunchedEffect(showCopiedBanner) {
        if (showCopiedBanner) {
            delay(2000)
            showCopiedBanner = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            when (selectedTab) {
                1 -> {
                    TripsScreen(
                        repository = repository,
                        onOrganizeTripClick = onOrganizeTripClick,
                        onTripClick = onTripClick,
                        refreshKey = tripsRefreshKey,
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> {
                    Column(modifier = Modifier.weight(1f)) {
                        // Верхний блок: закреплённая сверху белая карточка с тенью и закруглением снизу
                        val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .shadow(elevation = 8.dp, shape = headerShape, clip = false)
                                .clip(headerShape)
                                .background(TWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 14.dp, bottom = 10.dp)
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                                    TSearchField(
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it },
                                        placeholder = "Поиск"
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(TLightGray),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(avatarPreset.drawableRes),
                                                contentDescription = avatarPreset.label,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.size(44.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Text(
                                            text = userName,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TBlack,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    copyToClipboard(profileLink)
                                                    bannerText = "Ссылка скопирована"
                                                    showCopiedBanner = true
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_link),
                                                contentDescription = "Скопировать ссылку",
                                                tint = TBlack,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(4.dp))

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .clickable { showMyQrModal = true },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_qr_scan),
                                                contentDescription = "Мой QR-код",
                                                tint = TBlack,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }

                                // Лента сториз и подпись — сворачиваются при скролле
                                AnimatedVisibility(
                                    visible = !isCollapsed,
                                    enter = expandVertically(),
                                    exit = shrinkVertically()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Горизонтальная лента: отступы по краям через Spacer внутри скролла
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Spacer(modifier = Modifier.width(20.dp))
                                            AllStoryTitles.forEach { title ->
                                                StoryTile(title = title)
                                            }
                                            Spacer(modifier = Modifier.width(20.dp))
                                        }

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Text(
                                            text = "Путешествие — это точные расходы",
                                            fontSize = 13.sp,
                                            color = TSecondaryText,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp)
                                        )
                                    }
                                }

                                // Серая полоска-подсказка: отдельные pointerInput для тапа и свайпа вверх/вниз
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(28.dp)
                                        .pointerInput(Unit) {
                                            detectTapGestures(
                                                onTap = { isCollapsed = !isCollapsed }
                                            )
                                        }
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures(
                                                onVerticalDrag = { change, dragAmount ->
                                                    change.consume()
                                                    // dragAmount > 0 — палец ведёт вниз, < 0 — вверх
                                                    if (dragAmount < -2f) isCollapsed = true
                                                    else if (dragAmount > 2f) isCollapsed = false
                                                }
                                            )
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
                            }
                        }

                        PullToRefreshBox(
                            isRefreshing = isRefreshingHome,
                            onRefresh = {
                                coroutineScope.launch {
                                    isRefreshingHome = true
                                    try {
                                        onRefreshFriends()
                                        onRefreshCards()
                                        reloadHomeData()
                                    } finally {
                                        isRefreshingHome = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                            ) {
                                Spacer(modifier = Modifier.height(10.dp))

                        // Блок ближайшей поездки (Хорошей поездки!)
                        val featuredTrip = nearestTrip
                        if (featuredTrip != null) {
                            val activePending = pendingTransfer?.takeIf { it.tripId == featuredTrip.id }
                            HomeNearestTripCard(
                                trip = featuredTrip,
                                roleText = nearestTripRoleText,
                                pendingTransfer = activePending,
                                onOpenTrip = { onTripClick(featuredTrip) },
                                onSplitBillClick = { onSplitBillClick(featuredTrip) },
                                onTransferRequestClick = { prompt -> onTransferRequestClick(prompt) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Карточка «Мои друзья»
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = TWhite,
                            shadowElevation = 6.dp
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "Мои друзья",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TBlack
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                val filteredFriends = friends.filter {
                                    searchQuery.isBlank() ||
                                        it.name.contains(searchQuery, ignoreCase = true)
                                }

                                if (filteredFriends.isEmpty()) {
                                    Text(
                                        text = "Пока что тут пусто",
                                        fontSize = 14.sp,
                                        color = TSecondaryText
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        filteredFriends.forEach { friend ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable { onFriendClick(friend) }
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TAvatar(
                                                    name = friend.name,
                                                    role = TripRole.MEMBER,
                                                    hat = friend.hat,
                                                    avatarPreset = friend.avatarPreset,
                                                    size = 44.dp
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = friend.name,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = TBlack
                                                    )
                                                    Text(
                                                        text = friend.subtitle,
                                                        fontSize = 13.sp,
                                                        color = TSecondaryText
                                                    )
                                                }
                                                Text(
                                                    text = "›",
                                                    fontSize = 22.sp,
                                                    color = TSecondaryText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Карточка «Карта» / «Карты»
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = TWhite,
                            shadowElevation = 6.dp
                        ) {
                            if (selectedCard == null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(onClick = onAddCardClick)
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "Карта",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TBlack,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Icon(
                                        painter = painterResource(Res.drawable.ic_plus_bold),
                                        contentDescription = null,
                                        tint = TBlack,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Добавить карту для\nсовместного путешествия",
                                        fontSize = 14.sp,
                                        lineHeight = 19.sp,
                                        color = TSecondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                }
                            } else {
                                val style = selectedCard.cardStyle.lowercase()
                                val isTravelCard = style.startsWith("travel") || style == "t_travel"
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Карты",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TBlack
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable(onClick = onAddCardClick),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_edit_pencil),
                                                contentDescription = "Изменить карту",
                                                tint = TSecondaryText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.ic_ruble_badge),
                                            contentDescription = "Баланс карты",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                        )

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = formatKopecks(selectedCard.balanceKopecks),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = TBlack
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isTravelCard) {
                                                    "${selectedCard.title} • ${selectedCard.last4}"
                                                } else {
                                                    selectedCard.title
                                                },
                                                fontSize = 14.sp,
                                                color = TSecondaryText
                                            )
                                            Spacer(modifier = Modifier.height(10.dp))
                                            CardMiniArtwork(
                                                cardStyle = selectedCard.cardStyle,
                                                last4 = selectedCard.last4
                                            )
                                        }

                                        if (!isTravelCard) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(Color(0xFF3A3A3C))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "♛ 0 ₽",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = TWhite
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                            }
                        }
                    }
                }
            }

            // Нижний таб-бар (фиксирован снизу, не скроллится)
            TTravelBottomTabBar(
                selectedTabIndex = selectedTab,
                onTabSelected = onSelectTab
            )
        }

        if (showCopiedBanner) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 84.dp)
                    .clip(RoundedCornerShape(50))
                    .background(TPurple)
                    .padding(horizontal = 22.dp, vertical = 10.dp)
            ) {
                Text(
                    text = bannerText,
                    fontSize = 13.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.sp,
                    color = TWhite
                )
            }
        }

        // Модальное окно с QR-кодом профиля; закрывается тапом по затемнённой области вокруг карточки
        if (showMyQrModal) {
            QrCodeModalOverlay(
                title = userName,
                code = resolvedInviteCode,
                isLoading = isLoadingQrCode,
                onDismiss = { showMyQrModal = false },
                onScanQrClick = {
                    showMyQrModal = false
                    onScanQrClick()
                }
            )
        }
    }
}

@Composable
private fun HomeNearestTripCard(
    trip: TripDto,
    roleText: String,
    pendingTransfer: PendingTransferPrompt?,
    onOpenTrip: () -> Unit,
    onSplitBillClick: () -> Unit,
    onTransferRequestClick: (PendingTransferPrompt) -> Unit
) {
    val hasCover = !trip.coverUrl.isNullOrBlank()
    val titleColor = if (hasCover) Color.White else Color(0xFF303030)
    val metaColor = if (hasCover) Color.White else Color(0xFF929498)
    val chevronColor = if (hasCover) Color.White else Color(0xFF929498)
    val durationText = formatDurationDaysRu(trip.startDate, trip.endDate)

    Surface(
        onClick = onOpenTrip,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(26.dp),
        color = TWhite,
        shadowElevation = 6.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (hasCover) {
                TripCoverBackground(
                    coverUrl = trip.coverUrl,
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = trip.title,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    ru.ttravel.app.ui.trips.TMiniTripChevron(
                        color = chevronColor,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(17.dp))

                Text(
                    text = roleText,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = metaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Время путешествия: $durationText",
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    color = metaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(18.dp))

                TPrimaryButton(
                    text = if (pendingTransfer != null) {
                        "Перевести ${formatEditableKopecks(pendingTransfer.amountKopecks)}₽"
                    } else {
                        "Поделить счет"
                    },
                    onClick = {
                        if (pendingTransfer != null) {
                            onTransferRequestClick(pendingTransfer)
                        } else {
                            onSplitBillClick()
                        }
                    },
                    height = 54.dp
                )
            }
        }
    }
}

@Composable
private fun StoryTile(
    title: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    Box(
        modifier = modifier
            .size(width = 104.dp, height = 94.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(TLightGray)
    ) {
        val artwork = StoryArtworks[title]
        if (artwork != null) {
            Image(
                painter = painterResource(artwork),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Белый градиент снизу: текст читается поверх любой иллюстрации
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        0.65f to TWhite.copy(alpha = 0.72f),
                        1f to TWhite
                    )
                )
        )

        Text(
            text = title,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TBlack,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        )
    }
}
