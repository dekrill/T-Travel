package ru.ttravel.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TRedSoft
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow

/**
 * Прогресс-бар общего бюджета поездки в стиле макетов Т-Путешествий.
 */
@Composable
fun TBudgetProgressBar(
    spentAmount: Long,
    totalBudget: Long,
    modifier: Modifier = Modifier
) {
    val safeTotal = totalBudget.coerceAtLeast(1L)
    val progress = (spentAmount.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val isOverBudget = spentAmount > totalBudget && totalBudget > 0L

    val trackColor = if (isOverBudget) TRedSoft else TLightGray
    val fillColor = if (isOverBudget) TRed else TYellow

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .clip(RoundedCornerShape(50))
            .background(trackColor),
        contentAlignment = Alignment.Center
    ) {
        if (progress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .align(Alignment.CenterStart)
                    .clip(RoundedCornerShape(50))
                    .background(fillColor)
            )
        }

        Text(
            text = "${formatRubles(spentAmount)} / ${formatRubles(totalBudget)} ₽",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isOverBudget) TRed else TBlack
        )
    }
}

/**
 * Единая векторная стрелка назад из макета Figma (24x19 dp, скруглённые концы, #A44FFE).
 */
@Composable
fun TBackArrowIcon(
    modifier: Modifier = Modifier,
    color: Color = TPurple
) {
    Canvas(modifier = modifier.size(width = 24.dp, height = 19.dp)) {
        val strokePx = 2.4.dp.toPx()
        val midY = size.height / 2f
        val leftX = size.width * 0.08f
        val rightX = size.width * 0.92f
        val tipWingX = size.width * 0.43f

        drawLine(
            color = color,
            start = Offset(rightX, midY),
            end = Offset(leftX, midY),
            strokeWidth = strokePx,
            cap = StrokeCap.Round
        )
        val chevron = Path().apply {
            moveTo(tipWingX, size.height * 0.12f)
            lineTo(leftX, midY)
            lineTo(tipWingX, size.height * 0.88f)
        }
        drawPath(
            path = chevron,
            color = color,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

/**
 * Единый верхний бар экрана с аккуратной фиолетовой стрелкой назад из Figma.
 */
@Composable
fun TBackTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.CenterStart
            ) {
                TBackArrowIcon()
            }

            if (!title.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
            }
        }

        if (trailingContent != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailingContent
            )
        }
    }
}

/**
 * Простое форматирование суммы с пробелами между тысячами (например, `150 000`).
 */
fun formatRubles(amount: Long): String {
    val isNegative = amount < 0
    val digits = kotlin.math.abs(amount).toString()
    val result = buildString {
        for (i in digits.indices) {
            if (i > 0 && (digits.length - i) % 3 == 0) {
                append(' ')
            }
            append(digits[i])
        }
    }
    return if (isNegative) "-$result" else result
}
