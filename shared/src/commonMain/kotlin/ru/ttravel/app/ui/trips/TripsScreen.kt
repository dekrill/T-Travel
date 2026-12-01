package ru.ttravel.app.ui.trips

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.*
import ru.ttravel.app.ui.components.TBudgetProgressBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.media.TripCoverBackground

data class TripUiModel(
    val id: String,
    val title: String,
    val sectionHeader: String,
    val roleText: String,
    val durationText: String,
    val spentKopecks: Long = 0L,
    val originalDto: TripDto
)

private val FallbackTrips = listOf(
    TripUiModel(
        id = "trip_chuvachki",
        title = "ЧУВАЧКИ",
        sectionHeader = "Запланирована на 2026 год",
        roleText = "Моя роль: Организатор",
        durationText = "Время путешествия: 10 дней",
        spentKopecks = 1221600L,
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
        spentKopecks = 1221600L,
        originalDto = TripDto(
            id = "trip_china",
            title = "Китай",
            countryCode = "CN",
            startDate = "2026-06-01",
            endDate = "2026-06-15",
            budgetKopecks = 15000000L,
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
        spentKopecks = 8400000L,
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
        spentKopecks = 3500000L,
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
                val tripIds = fetched.mapNotNull { it.id }
                val expensesByTrip = repository.fetchExpensesForTrips(tripIds)
                    .getOrDefault(emptyList())
                    .filter { it.status != "disputed" && it.tripId.isNotBlank() }
                    .groupBy { it.tripId }
                    .mapValues { (_, list) -> list.sumOf { it.totalAmountKopecks } }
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
                        spentKopecks = dto.id?.let { expensesByTrip[it] } ?: 0L,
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
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF303030),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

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
                    val sectionEntries = remember(groupedTrips) { groupedTrips.entries.toList() }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        sectionEntries.forEachIndexed { sectionIndex, (sectionHeader, tripsInSection) ->
                            item(key = "header_$sectionHeader") {
                                Text(
                                    text = sectionHeader,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF303030),
                                    modifier = Modifier.padding(
                                        top = if (sectionIndex == 0) 0.dp else 20.dp,
                                        bottom = 10.dp
                                    )
                                )
                            }

                            itemsIndexed(tripsInSection, key = { _, item -> item.id }) { cardIndex, item ->
                                TMiniTripCard(
                                    title = item.title,
                                    roleText = item.roleText,
                                    durationText = item.durationText,
                                    coverUrl = item.originalDto.coverUrl,
                                    spentKopecks = item.spentKopecks,
                                    budgetKopecks = item.originalDto.budgetKopecks ?: 0L,
                                    onClick = { onTripClick(item.originalDto) },
                                    modifier = Modifier.padding(
                                        bottom = if (cardIndex < tripsInSection.lastIndex) 20.dp else 0.dp
                                    )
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

/**
 * Мини-карточка поездки в списке («Поездки» и «История путешествий» профиля друга)
 * по макету `142:2185` в Figma.
 */
@Composable
fun TMiniTripCard(
    title: String,
    roleText: String,
    durationText: String,
    coverUrl: String?,
    spentKopecks: Long = 0L,
    budgetKopecks: Long = 0L,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCover = !coverUrl.isNullOrBlank()
    val titleColor = if (hasCover) TWhite else Color(0xFF303030)
    val metaColor = if (hasCover) TWhite else Color(0xFF929498)
    val chevronColor = if (hasCover) TWhite else Color(0xFF929498)

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 144.dp),
        shape = RoundedCornerShape(26.dp),
        color = TWhite,
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 144.dp)
        ) {
            if (hasCover) {
                TripCoverBackground(
                    coverUrl = coverUrl,
                    modifier = Modifier.matchParentSize()
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 144.dp)
                    .padding(horizontal = 25.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = title,
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        TMiniTripChevron(
                            color = chevronColor,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    TBudgetProgressBar(
                        spentKopecks = spentKopecks,
                        budgetKopecks = budgetKopecks,
                        compact = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = roleText,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = durationText,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = metaColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
internal fun TMiniTripChevron(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 8.dp, height = 15.dp)) {
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(stroke * 0.5f, stroke * 0.5f),
            end = Offset(size.width - stroke * 0.5f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color,
            start = Offset(size.width - stroke * 0.5f, size.height * 0.5f),
            end = Offset(stroke * 0.5f, size.height - stroke * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
