package ru.ttravel.app.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.trips.TripsScreen
import ttravel.shared.generated.resources.Res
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

private val StoryTitles = listOf(
    "Техника безопасности",
    "Что взять с собой?",
    "Обновление приложения",
    "Новые украшения"
)

/**
 * Главный экран профиля и поездок (iPhone 14 & 15 Pro - 5 / 10).
 */
@Composable
fun HomeScreen(
    userName: String,
    avatarPreset: AvatarPreset,
    friends: List<FriendItem>,
    onScanQrClick: () -> Unit,
    repository: TTravelRepository = remember { TTravelRepository() },
    selectedTab: Int = 0,
    onSelectTab: (Int) -> Unit = {},
    tripsRefreshKey: Int = 0,
    onTripClick: (ru.ttravel.app.data.model.TripDto) -> Unit = {},
    onOrganizeTripClick: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var showCopiedBanner by remember { mutableStateOf(false) }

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
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                // Верхний белый блок с поиском, профилем и сторис
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                        .background(TWhite)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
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

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StoryTitles.forEach { title ->
                            Box(
                                modifier = Modifier
                                    .size(width = 96.dp, height = 92.dp)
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
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Путешествие — это точные расходы",
                        fontSize = 13.sp,
                        color = TSecondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Карточка «Карта»
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    color = TWhite
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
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
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

            // Нижний таб-бар
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TWhite)
                    .navigationBarsPadding()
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
