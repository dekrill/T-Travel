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
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TYellow

private val DayHeaders = listOf("ПН", "ВТ", "СР", "ЧТ", "ПТ", "СБ", "ВС")

private val NovemberDays2026 = listOf(
    null, null, null, null, null, null, 1,
    2, 3, 4, 5, 6, 7, 8,
    9, 10, 11, 12, 13, 14, 15,
    16, 17, 18, 19, 20, 21, 22,
    23, 24, 25, 26, 27, 28, 29,
    30, null, null, null, null, null, null
)

private val DecemberDays2026 = listOf(
    null, 1, 2, 3, 4, 5, 6,
    7, 8, 9, 10, 11, 12, 13,
    14, 15, 16, 17, 18, 19, 20,
    21, 22, 23, 24, 25, 26, 27,
    28, 29, 30, 31, null, null, null
)

@Composable
fun SelectDatesScreen(
    initialStartDate: String = "2026-11-30",
    initialEndDate: String = "2026-12-14",
    onBackClick: () -> Unit,
    onDatesSelected: (displayPeriod: String, startIso: String, endIso: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedStartDay by remember { mutableStateOf(30) }
    var selectedStartMonth by remember { mutableStateOf(11) }
    var selectedEndDay by remember { mutableStateOf(14) }
    var selectedEndMonth by remember { mutableStateOf(12) }

    val startDisplay = "с $selectedStartDay ноября"
    val endDisplay = "до $selectedEndDay декабря"
    val fullDisplay = "$selectedStartDay.11.26 – $selectedEndDay.12.26"
    val startIso = "2026-11-${selectedStartDay.toString().padStart(2, '0')}"
    val endIso = "2026-12-${selectedEndDay.toString().padStart(2, '0')}"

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
                    color = Color(0xFF8A3FFC)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Выберите период",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = startDisplay,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TBlack
                )
                Text(
                    text = endDisplay,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TBlack
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(Color(0xFF8A3FFC), RoundedCornerShape(1.5.dp))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.dp)
                        .background(Color(0xFFE5E5EA), RoundedCornerShape(1.5.dp))
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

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

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ноябрь, 2026",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(14.dp))

            MonthGrid(
                days = NovemberDays2026,
                month = 11,
                startDay = selectedStartDay,
                startMonth = selectedStartMonth,
                endDay = selectedEndDay,
                endMonth = selectedEndMonth,
                onDayClick = { day ->
                    selectedStartDay = day
                    selectedStartMonth = 11
                }
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Декабрь, 2026",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(14.dp))

            MonthGrid(
                days = DecemberDays2026,
                month = 12,
                startDay = selectedStartDay,
                startMonth = selectedStartMonth,
                endDay = selectedEndDay,
                endMonth = selectedEndMonth,
                onDayClick = { day ->
                    selectedEndDay = day
                    selectedEndMonth = 12
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Button(
                onClick = {
                    onDatesSelected(fullDisplay, startIso, endIso)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TYellow,
                    contentColor = TBlack
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "Выбрать",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
            }
        }
    }
}

@Composable
private fun MonthGrid(
    days: List<Int?>,
    month: Int,
    startDay: Int,
    startMonth: Int,
    endDay: Int,
    endMonth: Int,
    onDayClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = days.chunked(7)

    Column(modifier = modifier.fillMaxWidth()) {
        rows.forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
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
                            val isStart = (month == startMonth && dayNumber == startDay)
                            val isEnd = (month == endMonth && dayNumber == endDay)
                            val inRange = when {
                                startMonth == 11 && endMonth == 12 -> {
                                    (month == 11 && dayNumber > startDay) ||
                                        (month == 12 && dayNumber < endDay)
                                }
                                startMonth == month && endMonth == month -> {
                                    dayNumber > startDay && dayNumber < endDay
                                }
                                else -> false
                            }

                            if (inRange) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFFF2F3F5))
                                )
                            }

                            if (isStart || isEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF8A3FFC)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable { onDayClick(dayNumber) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNumber.toString(),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = TBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
