package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Экран 1: «Операции путешествия» (лента трат поездки, сводка и долг группы).
 * Соответствует макетам `200:1117`, `213:1890`, `18:2394` в Figma.
 */
@Composable
fun TripOperationsScreen(
    tripHeader: TripSummaryHeaderUi,
    myExpensesKopecks: Long,
    myTransfersKopecks: Long,
    groupDebtTotalKopecks: Long,
    debtors: List<ParticipantDebtUi>,
    operations: List<ExpenseOperationUi>,
    onBackClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
    onCoverClick: () -> Unit = {},
    onRequestDebtClick: () -> Unit = {},
    onDebtorClick: (ParticipantDebtUi) -> Unit = {},
    onOperationClick: (ExpenseOperationUi) -> Unit = {},
    onTabSelected: (Int) -> Unit = {},
    initialHeaderExpanded: Boolean = true
) {
    var isHeaderExpanded by remember { mutableStateOf(initialHeaderExpanded) }
    val groupedOperations = remember(operations) {
        operations.groupBy { it.dateGroup }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            color = TWhite,
            shadowElevation = 6.dp,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
            ) {
                TBackTopBar(onBackClick = onBackClick)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tripHeader.tripTitle,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.weight(1f)
                    )
                    HeaderActionIconButton(
                        onClick = onSettingsClick,
                        content = { SettingsGearIcon() }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    HeaderActionIconButton(
                        onClick = onCoverClick,
                        content = { LandscapeGalleryIcon() }
                    )
                }

                if (isHeaderExpanded) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tripHeader.durationLabel,
                        fontSize = 15.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tripHeader.organizerName,
                        fontSize = 15.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tripHeader.cardLabel,
                        fontSize = 15.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tripHeader.groupNamesLabel,
                        fontSize = 15.sp,
                        color = TDarkGray
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { isHeaderExpanded = !isHeaderExpanded }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(TDarkGray)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Операции путешествия",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatTile(
                    amountKopecks = myExpensesKopecks,
                    label = "Мои траты",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    amountKopecks = myTransfersKopecks,
                    label = "Мои переводы",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            ElevatedInfoCard(
                cornerRadius = 18.dp,
                shadowElevation = 2.dp,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        AmountText(
                            text = formatKopecks(groupDebtTotalKopecks),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TBlack
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Долг группы",
                            fontSize = 13.sp,
                            color = TSecondaryText
                        )
                    }

                    if (debtors.isNotEmpty()) {
                        Text(
                            text = "Запросить",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = TPurple,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onRequestDebtClick)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (debtors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        debtors.forEach { debtor ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onDebtorClick(debtor) }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = debtor.participant.name,
                                    fontSize = 15.sp,
                                    color = TBlack,
                                    modifier = Modifier.weight(1f)
                                )
                                AmountText(
                                    text = "${formatKopecks(debtor.amountKopecks, showCurrency = false)}₽",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TBlack
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (groupedOperations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Пока нет операций в этой поездке",
                        fontSize = 15.sp,
                        color = TSecondaryText
                    )
                }
            } else {
                groupedOperations.forEach { (dateLabel, items) ->
                    Text(
                        text = dateLabel,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items.forEach { operation ->
                            ExpenseOperationRow(
                                operation = operation,
                                onClick = { onOperationClick(operation) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        TTravelBottomTabBar(
            selectedTabIndex = 1,
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun SummaryStatTile(
    amountKopecks: Long,
    label: String,
    modifier: Modifier = Modifier
) {
    ElevatedInfoCard(
        modifier = modifier,
        cornerRadius = 18.dp,
        shadowElevation = 2.dp,
        contentPadding = 16.dp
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
private fun HeaderActionIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SettingsGearIcon() {
    Canvas(modifier = Modifier.size(21.dp)) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val innerR = size.minDimension * 0.17f
        val ringR = size.minDimension * 0.34f
        val toothOuterR = size.minDimension * 0.45f

        drawCircle(color = TBlack, radius = innerR, center = Offset(cx, cy), style = stroke)
        drawCircle(color = TBlack, radius = ringR, center = Offset(cx, cy), style = stroke)
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val startX = cx + (ringR * cos(angle)).toFloat()
            val startY = cy + (ringR * sin(angle)).toFloat()
            val endX = cx + (toothOuterR * cos(angle)).toFloat()
            val endY = cy + (toothOuterR * sin(angle)).toFloat()
            drawLine(
                color = TBlack,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun LandscapeGalleryIcon() {
    Canvas(modifier = Modifier.size(21.dp)) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        val pad = 2.dp.toPx()
        val rectSize = Size(size.width - pad * 2, size.height - pad * 2)
        drawRoundRect(
            color = TBlack,
            topLeft = Offset(pad, pad),
            size = rectSize,
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            style = stroke
        )
        drawCircle(
            color = TBlack,
            radius = 1.8.dp.toPx(),
            center = Offset(size.width * 0.36f, size.height * 0.36f)
        )
        drawPath(
            path = Path().apply {
                moveTo(pad + 2.dp.toPx(), size.height - pad - 2.dp.toPx())
                lineTo(size.width * 0.48f, size.height * 0.56f)
                lineTo(size.width * 0.64f, size.height * 0.70f)
                lineTo(size.width * 0.76f, size.height * 0.52f)
                lineTo(size.width - pad - 2.dp.toPx(), size.height - pad - 2.dp.toPx())
            },
            color = TBlack,
            style = stroke
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TripOperationsScreenPreview() {
    TTravelTheme {
        TripOperationsScreen(
            tripHeader = ExpensePreviewSamples.chuvachkiHeader,
            myExpensesKopecks = 7_937_500L,
            myTransfersKopecks = 1_835_400L,
            groupDebtTotalKopecks = 123_954L,
            debtors = ExpensePreviewSamples.sampleDebtors,
            operations = ExpensePreviewSamples.sampleOperations,
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TripOperationsCollapsedPreview() {
    TTravelTheme {
        TripOperationsScreen(
            tripHeader = ExpensePreviewSamples.chuvachkiHeader,
            myExpensesKopecks = 7_937_500L,
            myTransfersKopecks = 1_835_400L,
            groupDebtTotalKopecks = 123_954L,
            debtors = ExpensePreviewSamples.sampleDebtors,
            operations = ExpensePreviewSamples.sampleOperations,
            onBackClick = {},
            initialHeaderExpanded = false
        )
    }
}
