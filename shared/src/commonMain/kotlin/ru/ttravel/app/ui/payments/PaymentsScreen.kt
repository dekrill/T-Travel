package ru.ttravel.app.ui.payments

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TBorderGray
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TSearchField
import ru.ttravel.app.ui.expenses.AmountText
import ru.ttravel.app.ui.expenses.ElevatedInfoCard
import ru.ttravel.app.ui.expenses.TTravelBottomTabBar
import ru.ttravel.app.ui.expenses.formatKopecks
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_ruble_badge

private val CoinSilverLight = Color(0xFFE7EAEE)
private val CoinSilverDark = Color(0xFFB5BCC6)
private val AnalyticsArrowLime = Color(0xFFAEEA36)
private val InterestBadgeBlue = Color(0xFFDCE4EC)
private val InterestTextSlate = Color(0xFF6B7C93)
private val TransferGreen = Color(0xFF28B446)
private val TransportRed = Color(0xFFE53935)
private val SupermarketLime = Color(0xFF8CD211)

/**
 * Экран 10: Вкладка «Платежи» — общие траты, переводы, аналитика финансов и лента операций.
 * Соответствует макету `19:2717` в Figma.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentsScreen(
    totalSpentKopecks: Long,
    totalTransfersKopecks: Long,
    operations: List<PaymentFeedItemUi>,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    onAnalyticsClick: () -> Unit = {},
    onOperationClick: (PaymentFeedItemUi) -> Unit = {},
    onTabSelected: (Int) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredOperations = remember(operations, searchQuery) {
        if (searchQuery.isBlank()) {
            operations
        } else {
            val q = searchQuery.trim()
            operations.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true) ||
                    it.cardTitle.contains(q, ignoreCase = true)
            }
        }
    }
    val grouped = remember(filteredOperations) {
        filteredOperations.groupBy { it.dateGroup }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
    ) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
            Spacer(modifier = Modifier.height(10.dp))

            TSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Поиск"
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Платежи",
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.43f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PaymentMetricTile(
                        amountKopecks = totalSpentKopecks,
                        label = "Траты",
                        modifier = Modifier.weight(1f)
                    )
                    PaymentMetricTile(
                        amountKopecks = totalTransfersKopecks,
                        label = "Переводы",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(0.57f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(onClick = onAnalyticsClick),
                    shape = RoundedCornerShape(20.dp),
                    color = TWhite,
                    shadowElevation = 3.dp,
                    tonalElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Аналитика финансов",
                            fontSize = 16.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TBlack,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                        AnalyticsCoinArt(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(78.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (grouped.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank()) "Пока нет операций" else "Ничего не найдено",
                        fontSize = 15.sp,
                        color = TSecondaryText
                    )
                }
            } else {
                grouped.forEach { (dateLabel, items) ->
                    val dayTotal = items.firstOrNull()?.dayTotalKopecks
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dateLabel,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TBlack,
                            modifier = Modifier.weight(1f)
                        )
                        if (dayTotal != null) {
                            AmountText(
                                text = formatKopecks(dayTotal),
                                fontSize = 14.sp,
                                color = TSecondaryText
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items.forEach { item ->
                            PaymentFeedRow(
                                item = item,
                                onClick = { onOperationClick(item) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            }
        }

        TTravelBottomTabBar(
            selectedTabIndex = 2,
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun PaymentMetricTile(
    amountKopecks: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    ElevatedInfoCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        shadowElevation = 3.dp,
        contentPadding = 14.dp
    ) {
        AmountText(
            text = formatKopecks(amountKopecks),
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = TSecondaryText
        )
    }
}

@Composable
private fun PaymentFeedRow(
    item: PaymentFeedItemUi,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PaymentFeedIcon(iconType = item.iconType)

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.category,
                fontSize = 13.sp,
                color = TSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            AmountText(
                text = formatKopecks(
                    amountKopecks = item.amountKopecks,
                    showPlusSign = item.amountKopecks > 0L
                ),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = if (item.amountKopecks > 0L) TGreen else TBlack
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!item.cashbackBadge.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TBorderGray)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        AmountText(
                            text = item.cashbackBadge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TSecondaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = item.cardTitle,
                    fontSize = 13.sp,
                    color = TSecondaryText,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PaymentFeedIcon(iconType: PaymentFeedIconType) {
    when (iconType) {
        PaymentFeedIconType.INTEREST -> {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(InterestBadgeBlue),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InterestTextSlate
                )
            }
        }
        PaymentFeedIconType.TRANSFER -> {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TransferGreen),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    drawCircle(
                        color = TWhite,
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(size.width * 0.28f, size.height * 0.52f)
                            lineTo(size.width * 0.45f, size.height * 0.68f)
                            lineTo(size.width * 0.74f, size.height * 0.34f)
                        },
                        color = TWhite,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
        PaymentFeedIconType.TRANSPORT -> {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(TransportRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "OMCK",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TWhite
                )
            }
        }
        PaymentFeedIconType.SUPERMARKET -> {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SupermarketLime),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ярче!",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TWhite
                )
            }
        }
        PaymentFeedIconType.DEFAULT -> {
            Image(
                painter = painterResource(Res.drawable.ic_ruble_badge),
                contentDescription = "Деньги",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
private fun AnalyticsCoinArt(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val coinCenter = Offset(size.width * 0.46f, size.height * 0.54f)
            val coinRadius = size.minDimension * 0.36f
            drawCircle(
                brush = Brush.linearGradient(listOf(CoinSilverLight, CoinSilverDark)),
                radius = coinRadius,
                center = coinCenter
            )
            drawCircle(
                color = TWhite.copy(alpha = 0.65f),
                radius = coinRadius * 0.84f,
                center = coinCenter,
                style = Stroke(width = 2.dp.toPx())
            )
            val arrowPath = Path().apply {
                moveTo(size.width * 0.56f, size.height * 0.92f)
                lineTo(size.width * 0.78f, size.height * 0.72f)
                lineTo(size.width * 0.68f, size.height * 0.72f)
                lineTo(size.width * 0.86f, size.height * 0.52f)
                lineTo(size.width * 0.98f, size.height * 0.72f)
                lineTo(size.width * 0.90f, size.height * 0.72f)
                lineTo(size.width * 0.82f, size.height * 0.92f)
                close()
            }
            drawPath(path = arrowPath, color = AnalyticsArrowLime)
        }
        Text(
            text = "₽",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TWhite,
            modifier = Modifier.padding(end = 6.dp, top = 6.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentsScreenPreview() {
    TTravelTheme {
        PaymentsScreen(
            totalSpentKopecks = 14_286_700L,
            totalTransfersKopecks = 5_145_800L,
            operations = PaymentPreviewSamples.feedItems
        )
    }
}
