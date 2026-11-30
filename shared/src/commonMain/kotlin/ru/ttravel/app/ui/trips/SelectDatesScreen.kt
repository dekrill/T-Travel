package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TYellow

private val DayHeaders = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")
private val PurpleAccent = Color(0xFF8A3FFC)

@Composable
fun SelectDatesScreen(
    initialStartDate: String = "",
    initialEndDate: String = "",
    onBackClick: () -> Unit,
    onDatesSelected: (displayPeriod: String, startIso: String, endIso: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedStart = remember(initialStartDate) { CalendarDate.parseIsoOrNull(initialStartDate) }
    val parsedEnd = remember(initialEndDate) { CalendarDate.parseIsoOrNull(initialEndDate) }

    var startDate by remember { mutableStateOf(parsedStart) }
    var endDate by remember { mutableStateOf(parsedEnd) }

    var viewedYear by remember { mutableStateOf(parsedStart?.year ?: 2026) }
    var viewedMonth by remember { mutableStateOf(parsedStart?.month ?: 11) }

    val nextYear = if (viewedMonth == 12) viewedYear + 1 else viewedYear
    val nextMonth = if (viewedMonth == 12) 1 else viewedMonth + 1

    fun shiftMonth(delta: Int) {
        val totalMonths = viewedYear * 12 + (viewedMonth - 1) + delta
        val safeMonths = totalMonths.coerceIn(2020 * 12, 2035 * 12 + 11)
        viewedYear = safeMonths / 12
        viewedMonth = (safeMonths % 12) + 1
    }

    fun handleDayClick(tapped: CalendarDate) {
        val currentStart = startDate
        val currentEnd = endDate
        when {
            // Первый тап (или сброс уже выбранного диапазона) -> дата начала
            currentStart == null || currentEnd != null -> {
                startDate = tapped
                endDate = null
            }
            // Второй тап раньше начала -> переносим начало на более раннюю дату
            tapped < currentStart -> {
                startDate = tapped
            }
            // Второй тап >= начала -> дата окончания поездки
            else -> {
                endDate = tapped
            }
        }
    }

    val showYearsInSummary = startDate != null && endDate != null && startDate?.year != endDate?.year
    val startDisplay = startDate?.let { "с ${it.toDayMonthGenitive(showYearsInSummary)}" } ?: "Дата начала"
    val endDisplay = endDate?.let { "до ${it.toDayMonthGenitive(showYearsInSummary)}" }
        ?: if (startDate != null) "Выберите окончание" else "Дата окончания"

    val isRangeComplete = startDate != null && endDate != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "←",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PurpleAccent
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Выберите период",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = startDisplay,
                    fontSize = 17.sp,
                    fontWeight = if (startDate != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (startDate != null) TBlack else TSecondaryText
                )
                Text(
                    text = endDisplay,
                    fontSize = 17.sp,
                    fontWeight = if (endDate != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (endDate != null) TBlack else if (startDate != null) PurpleAccent else TSecondaryText
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                val selectingStart = startDate == null || endDate != null
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(
                            if (selectingStart || isRangeComplete) PurpleAccent else Color(0xFFE5E5EA),
                            RoundedCornerShape(1.5.dp)
                        )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(
                            if (!selectingStart || isRangeComplete) PurpleAccent else Color(0xFFE5E5EA),
                            RoundedCornerShape(1.5.dp)
                        )
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Переключатель года и месяца
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TLightGray)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CalendarNavButton(label = "‹", onClick = { shiftMonth(-1) })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = CalendarDate.MonthNamesNominative[viewedMonth - 1],
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TBlack
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CalendarNavButton(label = "›", onClick = { shiftMonth(1) })
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    CalendarNavButton(
                        label = "‹",
                        onClick = { viewedYear = (viewedYear - 1).coerceAtLeast(2020) }
                    )
                    Text(
                        text = viewedYear.toString(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    CalendarNavButton(
                        label = "›",
                        onClick = { viewedYear = (viewedYear + 1).coerceAtMost(2035) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayHeaders.forEach { header ->
                    Text(
                        text = header,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TSecondaryText,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "${CalendarDate.MonthNamesNominative[viewedMonth - 1]}, $viewedYear",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            MonthGrid(
                year = viewedYear,
                month = viewedMonth,
                startDate = startDate,
                endDate = endDate,
                onDayClick = ::handleDayClick
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "${CalendarDate.MonthNamesNominative[nextMonth - 1]}, $nextYear",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            MonthGrid(
                year = nextYear,
                month = nextMonth,
                startDate = startDate,
                endDate = endDate,
                onDayClick = ::handleDayClick
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.95f))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Button(
                onClick = {
                    val s = startDate ?: return@Button
                    val e = endDate ?: return@Button
                    val fullDisplay = "${s.toShortDisplay()} – ${e.toShortDisplay()}"
                    onDatesSelected(fullDisplay, s.toIso(), e.toIso())
                },
                enabled = isRangeComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TYellow,
                    contentColor = TBlack,
                    disabledContainerColor = TYellow.copy(alpha = 0.4f),
                    disabledContentColor = TBlack.copy(alpha = 0.45f)
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = if (isRangeComplete) {
                        val days = CalendarDate.daysInclusive(startDate!!, endDate!!)
                        "Выбрать ($days дн.)"
                    } else {
                        "Выберите даты"
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CalendarNavButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = PurpleAccent
        )
    }
}

@Composable
private fun MonthGrid(
    year: Int,
    month: Int,
    startDate: CalendarDate?,
    endDate: CalendarDate?,
    onDayClick: (CalendarDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val cells = remember(year, month) { CalendarDate.buildMonthCells(year, month) }
    val rows = remember(cells) { cells.chunked(7) }

    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                week.forEach { dayNumber ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (dayNumber != null) {
                            val cellDate = CalendarDate(year, month, dayNumber)
                            val isStart = cellDate == startDate
                            val isEnd = cellDate == endDate
                            val inRange = startDate != null &&
                                endDate != null &&
                                cellDate > startDate &&
                                cellDate < endDate

                            if (inRange) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFEDE4FF))
                                )
                            } else if (isStart && endDate != null && startDate != endDate) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.5f)
                                        .height(40.dp)
                                        .align(Alignment.CenterEnd)
                                        .background(Color(0xFFEDE4FF))
                                )
                            } else if (isEnd && startDate != null && startDate != endDate) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.5f)
                                        .height(40.dp)
                                        .align(Alignment.CenterStart)
                                        .background(Color(0xFFEDE4FF))
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isStart || isEnd) PurpleAccent else Color.Transparent)
                                    .clickable { onDayClick(cellDate) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayNumber.toString(),
                                    fontSize = 15.sp,
                                    fontWeight = if (isStart || isEnd) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isStart || isEnd) Color.White else TBlack
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
