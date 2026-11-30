package ru.ttravel.app.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.graphicsLayer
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
import ru.ttravel.app.data.model.CardDto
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
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.onboarding.AvatarPreset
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
 * Главный экран профиля и поездок (iPhone 14 & 15 Pro - 5 / 10).
 */
@Composable
fun HomeScreen(
    userName: String,
    avatarPreset: AvatarPreset,
    friends: List<FriendItem>,
    selectedCard: CardDto? = null,
    onScanQrClick: () -> Unit,
    onAddCardClick: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCopiedBanner by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }

    // 0f = свёрнуто (горизонтальный скролл), 1f = раскрыто (сетка 3×3)
    val headerProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    // Высоты в dp: свёрнутый ряд ~94dp, раскрытая сетка ~3*94 + 2*10 = 302dp
    val collapsedHeightDp = 94f
    val expandedHeightDp = 302f

    LaunchedEffect(showCopiedBanner) {
        if (showCopiedBanner) {
            delay(2000)
            showCopiedBanner = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Верхний белый блок с поиском, профилем и сторис + мягкая тень
                val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp) // место для тени
                        .pointerInput(Unit) {
                            val collapsedPx = collapsedHeightDp * density
                            val expandedPx = expandedHeightDp * density
                            val rangePx = expandedPx - collapsedPx
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    // При отпускании — snap к ближайшему краю
                                    scope.launch {
                                        val target = if (headerProgress.value > 0.4f) 1f else 0f
                                        headerProgress.animateTo(
                                            target,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                },
                                onDragCancel = {
                                    scope.launch {
                                        val target = if (headerProgress.value > 0.4f) 1f else 0f
                                        headerProgress.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                },
                                onVerticalDrag = { change, dragAmount ->
                                    change.consume()
                                    val delta = dragAmount / rangePx
                                    scope.launch {
                                        headerProgress.snapTo(
                                            (headerProgress.value + delta).coerceIn(0f, 1f)
                                        )
                                    }
                                }
                            )
                        }
                        .shadow(
                            elevation = 8.dp,
                            shape = headerShape,
                            clip = false
                        )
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
                                        .clickable { showCopiedBanner = true },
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

                        Spacer(modifier = Modifier.height(16.dp))

                        // Плитки-сторис: плавная интерполяция высоты пальцем
                        val progress = headerProgress.value
                        val currentHeightDp = collapsedHeightDp + (expandedHeightDp - collapsedHeightDp) * progress

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(currentHeightDp.dp)
                        ) {
                            // Горизонтальный ряд (свёрнутое состояние) — видим при progress < 1
                            if (progress < 1f) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState())
                                        .graphicsLayer { alpha = 1f - progress },
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Spacer(modifier = Modifier.width(10.dp))
                                    AllStoryTitles.forEach { title ->
                                        StoryTile(title = title)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                            }

                            // Сетка 3×3 (раскрытое состояние) — видим при progress > 0
                            if (progress > 0f) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp)
                                        .graphicsLayer { alpha = progress },
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AllStoryTitles.chunked(3).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            rowItems.forEach { title ->
                                                StoryTile(
                                                    title = title,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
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

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    scope.launch {
                                        val target = if (headerProgress.value < 0.5f) 1f else 0f
                                        headerProgress.animateTo(
                                            target,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 24.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 36.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFD1D5DB))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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
                                            .background(androidx.compose.ui.graphics.Color(0xFF3A3A3C))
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

            // Нижний таб-бар
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = TWhite,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                BottomTabItem(
                    label = "Главная",
                    iconRes = Res.drawable.ic_t_shield,
                    selected = selectedTab == 0,
                    isBrandLogo = true,
                    onClick = { selectedTab = 0 }
                )
                BottomTabItem(
                    label = "Поездки",
                    iconRes = Res.drawable.ic_tab_trips,
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
                BottomTabItem(
                    label = "Платежи",
                    iconRes = Res.drawable.ic_tab_payments,
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 }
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
                    text = "Ссылка скопирована",
                    fontSize = 13.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.sp,
                    color = TWhite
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
    modifier: Modifier = Modifier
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
