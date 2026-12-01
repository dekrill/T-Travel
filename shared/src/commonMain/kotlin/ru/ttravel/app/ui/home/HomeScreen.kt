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
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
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
import androidx.compose.ui.graphics.ColorFilter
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
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.cards.CardMiniArtwork
import ru.ttravel.app.ui.cards.formatKopecks
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.components.TTextField
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.media.TripCoverBackground
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.trips.TripsScreen
import ru.ttravel.app.ui.trips.formatDurationDaysRu
import ru.ttravel.app.ui.trips.resolveMyTripRoleText
import ru.ttravel.app.ui.trips.selectNearestTrip
import ru.ttravel.app.util.rememberClipboardWriter
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_edit_pencil
import ttravel.shared.generated.resources.ic_link
import ttravel.shared.generated.resources.ic_qr_scan
import ttravel.shared.generated.resources.ic_t_shield
import ttravel.shared.generated.resources.ic_tab_payments
import ttravel.shared.generated.resources.ic_tab_trips

data class FriendItem(
    val name: String,
    val subtitle: String,
    val hat: CountryHat = CountryHat.NONE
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
    onOrganizeTripClick: () -> Unit = {},
    onFriendAdded: (UserProfileDto) -> Unit = {},
    selectedCard: CardDto? = null,
    onAddCardClick: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCopiedBanner by remember { mutableStateOf(false) }
    var bannerText by remember { mutableStateOf("Ссылка скопирована") }
    var nearestTrip by remember { mutableStateOf<TripDto?>(null) }
    var nearestTripRoleText by remember { mutableStateOf("Моя роль: Организатор") }

    LaunchedEffect(tripsRefreshKey, selectedTab) {
        if (selectedTab != 0) return@LaunchedEffect
        if (repository.isBackendConfigured) {
            repository.fetchTrips().onSuccess { fetched ->
                val chosen = selectNearestTrip(fetched, currentCalendarDate().toEpochDay())
                nearestTrip = chosen
                if (chosen != null) {
                    val uid = repository.currentUserId()
                    var myMembership: ru.ttravel.app.data.model.TripMemberDto? = null
                    val chosenId = chosen.id
                    if (!chosenId.isNullOrBlank()) {
                        repository.fetchTripMembers(chosenId).onSuccess { members ->
                            myMembership = members.firstOrNull { it.userId == uid }
                        }
                    }
                    nearestTripRoleText = resolveMyTripRoleText(
                        trip = chosen,
                        membership = myMembership,
                        currentUserId = uid
                    )
                }
            }.onFailure {
                nearestTrip = null
            }
        } else {
            nearestTrip = null
        }
    }

    // Профиль по ссылке
    var showProfileDialog by remember { mutableStateOf(false) }
    var profileLinkInput by remember { mutableStateOf("") }
    var viewedProfile by remember { mutableStateOf<UserProfileDto?>(null) }
    var isLoadingProfile by remember { mutableStateOf(false) }
    var profileError by remember { mutableStateOf<String?>(null) }

    val copyToClipboard = rememberClipboardWriter()
    val scope = rememberCoroutineScope()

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
                                                .clickable(onClick = onScanQrClick),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(Res.drawable.ic_qr_scan),
                                                contentDescription = "Сканировать QR",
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

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(scrollState)
                        ) {
                            Spacer(modifier = Modifier.height(10.dp))

                        // Блок ближайшей поездки (Хорошей поездки!)
                        val featuredTrip = nearestTrip
                        if (featuredTrip != null) {
                            HomeNearestTripCard(
                                trip = featuredTrip,
                                roleText = nearestTripRoleText,
                                onOpenTrip = { onTripClick(featuredTrip) },
                                onSplitBillClick = { onTripClick(featuredTrip) }
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Карточка «Мои друзья»
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = TWhite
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
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                TAvatar(
                                                    name = friend.name,
                                                    role = TripRole.MEMBER,
                                                    hat = friend.hat,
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

                                Spacer(modifier = Modifier.height(14.dp))

                                // Открыть профиль другого пользователя по ссылке
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(TLightGray)
                                        .clickable { showProfileDialog = true }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Добавить друга по ссылке",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TBlack
                                    )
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
                                    Text(
                                        text = "+",
                                        fontSize = 28.sp,
                                        color = TBlack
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
                                val isTravelCard = selectedCard.cardStyle.startsWith("travel_")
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
                                        // Синий круг с голубо-белым градиентным кругом и буквой ₽
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF4B83F2)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.verticalGradient(
                                                            colors = listOf(
                                                                Color(0xFFFFFFFF),
                                                                Color(0xFFDCE9FF)
                                                            )
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "₽",
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF4B83F2)
                                                )
                                            }
                                        }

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

            // Нижний таб-бар (фиксирован снизу, не скроллится)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = TWhite,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BottomTabItem(
                        label = "Главная",
                        iconRes = Res.drawable.ic_t_shield,
                        selected = selectedTab == 0,
                        isBrandLogo = true,
                        onClick = { onSelectTab(0) }
                    )
                    BottomTabItem(
                        label = "Поездки",
                        iconRes = Res.drawable.ic_tab_trips,
                        selected = selectedTab == 1,
                        onClick = { onSelectTab(1) }
                    )
                    BottomTabItem(
                        label = "Платежи",
                        iconRes = Res.drawable.ic_tab_payments,
                        selected = selectedTab == 2,
                        onClick = { onSelectTab(2) }
                    )
                }
            }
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

        // Диалог: открыть профиль другого пользователя по ссылке
        if (showProfileDialog) {
            ProfileLinkDialog(
                linkInput = profileLinkInput,
                onLinkInputChange = { profileLinkInput = it },
                profile = viewedProfile,
                isLoading = isLoadingProfile,
                error = profileError,
                onOpenClick = {
                    val raw = profileLinkInput.trim()
                    val code = raw.substringAfterLast("/", raw).substringBefore("?").trim()
                    if (code.isEmpty()) {
                        profileError = "Вставьте ссылку на профиль"
                    } else {
                        isLoadingProfile = true
                        profileError = null
                        scope.launch {
                            repository.fetchProfileByInviteCode(code)
                                .onSuccess { result ->
                                    viewedProfile = result
                                    if (result == null) profileError = "Профиль по этой ссылке не найден"
                                }
                                .onFailure {
                                    profileError = "Не удалось загрузить профиль"
                                }
                            isLoadingProfile = false
                        }
                    }
                },
                onAddFriendClick = {
                    val code = profileLinkInput.trim()
                        .substringAfterLast("/", profileLinkInput.trim())
                        .substringBefore("?").trim()
                    val target = viewedProfile
                    if (target != null && code.isNotEmpty()) {
                        isLoadingProfile = true
                        scope.launch {
                            repository.addFriendByCode(code)
                                .onSuccess {
                                    onFriendAdded(target)
                                    bannerText = "Друг добавлен"
                                    showCopiedBanner = true
                                    showProfileDialog = false
                                    viewedProfile = null
                                    profileLinkInput = ""
                                }
                                .onFailure {
                                    profileError = "Не удалось добавить друга"
                                }
                            isLoadingProfile = false
                        }
                    }
                },
                onDismiss = {
                    showProfileDialog = false
                    viewedProfile = null
                    profileError = null
                }
            )
        }
    }
}

/**
 * Диалог просмотра чужого профиля по ссылке и добавления в друзья.
 */
@Composable
private fun ProfileLinkDialog(
    linkInput: String,
    onLinkInputChange: (String) -> Unit,
    profile: UserProfileDto?,
    isLoading: Boolean,
    error: String?,
    onOpenClick: () -> Unit,
    onAddFriendClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = TWhite,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Профиль по ссылке",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
                Spacer(modifier = Modifier.height(14.dp))

                TTextField(
                    value = linkInput,
                    onValueChange = onLinkInputChange,
                    placeholder = "Вставьте ссылку или код профиля"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TYellow)
                        .clickable(enabled = !isLoading, onClick = onOpenClick)
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isLoading) "Загрузка..." else "Открыть профиль",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TBlack
                    )
                }

                if (error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = error, fontSize = 13.sp, color = TRed)
                }

                if (profile != null) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TAvatar(
                            name = profile.name,
                            hat = CountryHat.NONE,
                            size = 44.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = profile.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TBlack
                            )
                            Text(
                                text = "Профиль в Т-путешествиях",
                                fontSize = 13.sp,
                                color = TSecondaryText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(TLightGray)
                            .clickable(enabled = !isLoading, onClick = onAddFriendClick)
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Добавить в друзья",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = TBlack
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNearestTripCard(
    trip: TripDto,
    roleText: String,
    onOpenTrip: () -> Unit,
    onSplitBillClick: () -> Unit
) {
    val hasCover = !trip.coverUrl.isNullOrBlank()
    val titleColor = if (hasCover) Color.White else Color(0xFF303030)
    val metaColor = if (hasCover) Color.White.copy(alpha = 0.92f) else Color(0xFF6B7280)
    val chevronColor = if (hasCover) Color.White else Color(0xFF9CA3AF)
    val durationText = formatDurationDaysRu(trip.startDate, trip.endDate)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onOpenTrip),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFF2F3F5)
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
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = trip.title,
                        fontSize = 30.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "›",
                        fontSize = 28.sp,
                        color = chevronColor,
                        fontWeight = FontWeight.Light
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = roleText,
                    fontSize = 15.sp,
                    color = metaColor
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Время путешествия: $durationText",
                    fontSize = 15.sp,
                    color = metaColor
                )

                Spacer(modifier = Modifier.height(18.dp))

                TPrimaryButton(
                    text = "Поделить счет",
                    onClick = onSplitBillClick,
                    height = 54.dp
                )
            }
        }
    }
}

@Composable
private fun BottomTabItem(
    label: String,
    iconRes: DrawableResource,
    selected: Boolean,
    isBrandLogo: Boolean = false,
    onClick: () -> Unit
) {
    val color = if (selected) TPurple else TSecondaryText
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isBrandLogo) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                colorFilter = if (selected) null else ColorFilter.tint(TSecondaryText),
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = color
        )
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
            .padding(10.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TBlack,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
