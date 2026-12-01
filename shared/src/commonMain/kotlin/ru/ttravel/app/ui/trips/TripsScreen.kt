package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.*
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.media.TripCoverBackground

data class TripUiModel(
    val id: String,
    val title: String,
    val sectionHeader: String,
    val roleText: String,
    val durationText: String,
    val originalDto: TripDto
)

private val FallbackTrips = listOf(
    TripUiModel(
        id = "trip_chuvachki",
        title = "ЧУВАЧКИ",
        sectionHeader = "Запланирована на 2026 год",
        roleText = "Моя роль: Организатор",
        durationText = "Время путешествия: 10 дней",
        originalDto = TripDto(
            id = "trip_chuvachki",
            title = "ЧУВАЧКИ",
            countryCode = "JP",
            startDate = "2026-11-30",
            endDate = "2026-12-14",
            budgetKopecks = 15000000L,
            status = "active",
            createdBy = "kirill"
        )
    ),
    TripUiModel(
        id = "trip_china",
        title = "Китай",
        sectionHeader = "2026 год",
        roleText = "Роль Полины: Переводчик",
        durationText = "Время путешествия: 14 дней",
        originalDto = TripDto(
            id = "trip_china",
            title = "Китай",
            countryCode = "CN",
            startDate = "2026-06-01",
            endDate = "2026-06-15",
            budgetKopecks = 12000000L,
            status = "completed",
            createdBy = "kirill"
        )
    ),
    TripUiModel(
        id = "trip_thailand",
        title = "Тайланд",
        sectionHeader = "2025 год",
        roleText = "Роль Полины: Гид",
        durationText = "Время путешествия: 21 день",
        originalDto = TripDto(
            id = "trip_thailand",
            title = "Тайланд",
            countryCode = "TH",
            startDate = "2025-11-01",
            endDate = "2025-11-22",
            budgetKopecks = 18000000L,
            status = "completed",
            createdBy = "kirill"
        )
    ),
    TripUiModel(
        id = "trip_belarus",
        title = "Беларусь",
        sectionHeader = "2025 год",
        roleText = "Роль Полины: Гид",
        durationText = "Время путешествия: 7 дней",
        originalDto = TripDto(
            id = "trip_belarus",
            title = "Беларусь",
            countryCode = "BY",
            startDate = "2025-05-01",
            endDate = "2025-05-08",
            budgetKopecks = 6000000L,
            status = "completed",
            createdBy = "kirill"
        )
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripsScreen(
    repository: TTravelRepository,
    onOrganizeTripClick: () -> Unit,
    onTripClick: (TripDto) -> Unit = {},
    refreshKey: Int = 0,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var tripsList by remember { mutableStateOf<List<TripUiModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var isRefreshing by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    suspend fun reloadTrips(showFullLoading: Boolean) {
        if (showFullLoading) isLoading = true
        if (repository.isBackendConfigured) {
            val currentUid = repository.currentUserId()
            val rolesByTripId = repository.fetchMyTripRoles().getOrDefault(emptyMap())
            repository.fetchTrips().onSuccess { fetched ->
                tripsList = fetched.map { dto ->
                    val durationDays = formatDurationDaysRu(dto.startDate, dto.endDate)
                    val year = dto.startDate.take(4)
                    val header = if (dto.status == "active" || dto.status == "planned") {
                        "Запланирована на $year год"
                    } else {
                        "$year год"
                    }
                    TripUiModel(
                        id = dto.id ?: dto.title,
                        title = dto.title,
                        sectionHeader = header,
                        roleText = resolveMyTripRoleText(
                            trip = dto,
                            membership = dto.id?.let { rolesByTripId[it] },
                            currentUserId = currentUid
                        ),
                        durationText = "Время путешествия: $durationDays",
                        originalDto = dto
                    )
                }
            }.onFailure {
                tripsList = FallbackTrips
            }
        } else {
            tripsList = FallbackTrips
        }
        if (showFullLoading) isLoading = false
    }

    LaunchedEffect(refreshKey) {
        reloadTrips(showFullLoading = true)
    }

    val filteredTrips = remember(tripsList, searchQuery) {
        if (searchQuery.isBlank()) {
            tripsList
        } else {
            tripsList.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                    it.roleText.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val groupedTrips = remember(filteredTrips) {
        filteredTrips.groupBy { it.sectionHeader }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            TSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Поиск"
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Поездки",
                fontSize = 30.sp,
                lineHeight = 35.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF303030),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    coroutineScope.launch {
                        isRefreshing = true
                        try {
                            reloadTrips(showFullLoading = false)
                        } finally {
                            isRefreshing = false
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF303030),
                            strokeWidth = 2.5.dp
                        )
                    }
                } else if (filteredTrips.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Не вижу ни одного путешествия",
                            fontSize = 17.sp,
                            color = Color(0xFF929498),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 90.dp)
                    ) {
                        groupedTrips.forEach { (sectionHeader, tripsInSection) ->
                            item(key = "header_$sectionHeader") {
                                Text(
                                    text = sectionHeader,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF303030),
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }

                            items(tripsInSection, key = { it.id }) { item ->
                                TripCardFigma(
                                    item = item,
                                    onClick = { onTripClick(item.originalDto) }
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            TPrimaryButton(
                text = "Организовать поездку",
                onClick = onOrganizeTripClick,
                height = 60.dp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun TripCardFigma(
    item: TripUiModel,
    onClick: () -> Unit
) {
    val coverUrl = item.originalDto.coverUrl
    val hasCover = !coverUrl.isNullOrBlank()
    val titleColor = if (hasCover) Color.White else Color(0xFF303030)
    val metaColor = if (hasCover) Color.White.copy(alpha = 0.9f) else Color(0xFF6B7280)
    val chevronColor = if (hasCover) Color.White else Color(0xFF9CA3AF)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(134.dp)
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        color = Color(0xFFF2F3F5)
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
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = item.title,
                        fontSize = 30.sp,
                        lineHeight = 35.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = item.roleText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = metaColor
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.durationText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = metaColor
                    )
                }

                Text(
                    text = "›",
                    fontSize = 28.sp,
                    color = chevronColor,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp)
                )
            }
        }
    }
}
