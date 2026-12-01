package ru.ttravel.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TYellow

internal fun computeBudgetProgressFraction(spentKopecks: Long, budgetKopecks: Long): Float {
    val safeSpent = spentKopecks.coerceAtLeast(0L)
    val safeBudget = budgetKopecks.coerceAtLeast(0L)
    return when {
        safeBudget <= 0L && safeSpent > 0L -> 1f
        safeBudget <= 0L -> 0f
        else -> (safeSpent.toFloat() / safeBudget.toFloat()).coerceIn(0f, 1f)
    }
}

internal fun formatProgressAmountKopecks(kopecks: Long): String {
    val absKopecks = kotlin.math.abs(kopecks)
    val rubles = absKopecks / 100L
    val cents = absKopecks % 100L
    val sign = if (kopecks < 0L) "-" else ""
    val rublesText = formatRubles(rubles)
    return if (cents != 0L) {
        "$sign$rublesText,${cents.toString().padStart(2, '0')}"
    } else {
        "$sign$rublesText"
    }
}

/**
 * Прогресс-бар общего бюджета поездки в стиле макетов Т-Путешествий.
 * При превышении бюджета шкала остаётся полностью заполненной (100%), а текст показывает фактические траты / бюджет.
 */
@Composable
fun TBudgetProgressBar(
    spentKopecks: Long,
    budgetKopecks: Long,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val safeSpent = spentKopecks.coerceAtLeast(0L)
    val safeBudget = budgetKopecks.coerceAtLeast(0L)
    val animatedProgress by animateFloatAsState(
        targetValue = computeBudgetProgressFraction(safeSpent, safeBudget),
        label = "budgetProgress"
    )

    val barHeight = if (compact) 18.dp else 36.dp
    val fontSize = if (compact) 11.sp else 15.sp
    val horizontalPadding = if (compact) 10.dp else 14.dp
    val trackColor = if (compact) Color(0xFFF3F4F6) else TLightGray

    val containerModifier = if (compact) {
        modifier
            .widthIn(min = 154.dp)
            .height(barHeight)
    } else {
        modifier
            .fillMaxWidth()
            .height(barHeight)
    }

    Box(
        modifier = containerModifier
            .clip(RoundedCornerShape(50))
            .background(trackColor),
        contentAlignment = Alignment.Center
    ) {
        if (animatedProgress > 0f) {
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(TYellow)
                )
            }
        }

        Text(
            text = "${formatProgressAmountKopecks(safeSpent)} / ${formatProgressAmountKopecks(safeBudget)} ₽",
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
            color = TBlack,
            maxLines = 1,
            softWrap = false,
            style = TextStyle(fontFeatureSettings = "tnum"),
            modifier = Modifier.padding(horizontal = horizontalPadding)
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
