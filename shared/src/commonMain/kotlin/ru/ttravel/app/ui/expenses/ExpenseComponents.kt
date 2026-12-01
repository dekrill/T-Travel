package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TBorderGray
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_ruble_badge
import ttravel.shared.generated.resources.ic_t_shield
import ttravel.shared.generated.resources.ic_tab_payments
import ttravel.shared.generated.resources.ic_tab_trips

private val CashCircleBlue = Color(0xFF4F80F7)
private val CashInnerBlue = Color(0xFF83A7FB)
private val RtMartRed = Color(0xFFE5232A)
private val PopMartRed = Color(0xFFD91E2A)
private val CardTravelBrownLight = Color(0xFF6B3A1E)
private val CardTravelBrownDark = Color(0xFF3E1E0E)
private val CardBlackTop = Color(0xFF2E3035)
private val CardBlackBottom = Color(0xFF151618)

/**
 * Текст суммы с моноширинными цифрами (tabular figures: fontFeatureSettings = "tnum").
 */
@Composable
fun AmountText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TBlack,
    fontSize: TextUnit = 16.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign? = null,
    maxLines: Int = 1,
    extraStyle: TextStyle = TextStyle.Default
) {
    val base = LocalTextStyle.current
    Text(
        text = text,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = base.merge(extraStyle).copy(fontFeatureSettings = "tnum")
    )
}

/**
 * Светлая приподнятая карточка в стиле экранов операций и платежей Т-Путешествий.
 */
@Composable
fun ElevatedInfoCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    backgroundColor: Color = TWhite,
    shadowElevation: Dp = 4.dp,
    contentPadding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(cornerRadius))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor,
        shadowElevation = shadowElevation,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Поле ввода денежной суммы с поддержкой tabular figures (`tnum`) и символом `₽`.
 */
@Composable
fun TAmountField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    errorText: String? = null,
    showCurrencySuffix: Boolean = true,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        isError -> TRed
        isFocused -> TYellow
        else -> Color.Transparent
    }
    val base = LocalTextStyle.current

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(TLightGray)
                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 16.sp,
                        color = TSecondaryText
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = { next -> onValueChange(sanitizeKopecksInput(next)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = base.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TBlack,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(TBlack),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource
                )
            }

            if (showCurrencySuffix && value.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                AmountText(
                    text = "₽",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack
                )
            }
        }

        when {
            isError && !errorText.isNullOrBlank() -> {
                Text(
                    text = errorText,
                    fontSize = 13.sp,
                    color = TRed,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
            !supportingText.isNullOrBlank() -> {
                Text(
                    text = supportingText,
                    fontSize = 13.sp,
                    color = TSecondaryText,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                )
            }
        }
    }
}

/**
 * Компактное инлайн-поле ввода суммы справа в строке участника (для ручного распределения долей).
 */
@Composable
fun InlineKopeckAmountInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = when {
        isError -> TRed
        isFocused -> TYellow
        else -> TBorderGray
    }
    val base = LocalTextStyle.current

    Row(
        modifier = modifier
            .widthIn(min = 84.dp, max = 132.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(TLightGray.copy(alpha = 0.65f))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End
    ) {
        Box(
            modifier = Modifier.weight(1f, fill = false),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (value.isEmpty()) {
                AmountText(
                    text = "0",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TSecondaryText,
                    textAlign = TextAlign.End
                )
            }
            BasicTextField(
                value = value,
                onValueChange = { next -> onValueChange(sanitizeKopecksInput(next)) },
                singleLine = true,
                textStyle = base.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TBlack,
                    textAlign = TextAlign.End,
                    fontFeatureSettings = "tnum"
                ),
                cursorBrush = SolidColor(TBlack),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                interactionSource = interactionSource,
                modifier = Modifier.widthIn(min = 24.dp, max = 94.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        AmountText(
            text = "₽",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TBlack
        )
    }
}

/**
 * Круглая иконка мерчанта или наличного расчёта.
 */
@Composable
fun MerchantLogoBadge(
    merchantName: String,
    logoKey: String? = null,
    paymentType: ExpensePaymentType = ExpensePaymentType.CARD,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    if (paymentType == ExpensePaymentType.CASH) {
        Image(
            painter = painterResource(Res.drawable.ic_ruble_badge),
            contentDescription = "Наличные",
            contentScale = ContentScale.Fit,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
        )
        return
    }

    val key = (logoKey ?: merchantName).lowercase()
    when {
        "asics" in key -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(TWhite)
                    .border(1.dp, TBorderGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "asics\nTIGER",
                    fontSize = (size.value * 0.19f).sp,
                    lineHeight = (size.value * 0.2f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TBlack,
                    textAlign = TextAlign.Center
                )
            }
        }

        "adidas" in key -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(TWhite)
                    .border(1.dp, TBorderGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Canvas(modifier = Modifier.size(width = size * 0.56f, height = size * 0.34f)) {
                        val w = this.size.width
                        val h = this.size.height
                        val barW = w * 0.16f
                        drawLine(
                            color = TBlack,
                            start = Offset(w * 0.22f, h * 0.92f),
                            end = Offset(w * 0.35f, h * 0.56f),
                            strokeWidth = barW,
                            cap = StrokeCap.Butt
                        )
                        drawLine(
                            color = TBlack,
                            start = Offset(w * 0.48f, h * 0.92f),
                            end = Offset(w * 0.63f, h * 0.32f),
                            strokeWidth = barW,
                            cap = StrokeCap.Butt
                        )
                        drawLine(
                            color = TBlack,
                            start = Offset(w * 0.74f, h * 0.92f),
                            end = Offset(w * 0.91f, h * 0.08f),
                            strokeWidth = barW,
                            cap = StrokeCap.Butt
                        )
                    }
                    Text(
                        text = "adidas",
                        fontSize = (size.value * 0.16f).sp,
                        lineHeight = (size.value * 0.17f).sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                }
            }
        }

        "rt" in key -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(RtMartRed),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(size * 0.62f)) {
                    drawArc(
                        color = TWhite,
                        startAngle = 210f,
                        sweepAngle = 235f,
                        useCenter = false,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        "pop" in key -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(PopMartRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "POP\nMART",
                    fontSize = (size.value * 0.18f).sp,
                    lineHeight = (size.value * 0.19f).sp,
                    fontWeight = FontWeight.Bold,
                    color = TWhite,
                    textAlign = TextAlign.Center
                )
            }
        }

        else -> {
            val initials = merchantName.trim()
                .split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
                .ifEmpty { "₽" }
            Box(
                modifier = modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(TLightGray),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    fontSize = (size.value * 0.34f).sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
            }
        }
    }
}

/**
 * Строка финансовой операции в ленте поездки или выбора траты.
 */
@Composable
fun ExpenseOperationRow(
    operation: ExpenseOperationUi,
    modifier: Modifier = Modifier,
    showOnlyTotal: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MerchantLogoBadge(
            merchantName = operation.merchantName,
            logoKey = operation.logoKey,
            paymentType = operation.paymentType,
            size = 40.dp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = operation.merchantName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (operation.status == ExpenseStatus.DISPUTED) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFF1F0))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Спорная",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TRed
                        )
                    }
                }
            }
            Text(
                text = operation.category,
                fontSize = 13.sp,
                color = TSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            val delta = operation.splitDeltaKopecks
            if (!showOnlyTotal && delta != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AmountText(
                        text = "${formatKopecks(operation.totalAmountKopecks, showCurrency = false)}₽ / ",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = TBlack
                    )
                    AmountText(
                        text = "${formatKopecks(delta, showPlusSign = delta > 0L, showCurrency = false)}₽",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (delta >= 0L) TGreen else TRed
                    )
                }
            } else {
                AmountText(
                    text = formatKopecks(
                        amountKopecks = operation.totalAmountKopecks,
                        showPlusSign = operation.totalAmountKopecks > 0L && operation.isSplit
                    ),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack
                )
            }
            Text(
                text = operation.cardTitle,
                fontSize = 13.sp,
                color = TSecondaryText,
                maxLines = 1
            )
        }
    }
}

/**
 * Компактная миниатюра банковской карты (T-travel / Black).
 */
@Composable
fun TripCardThumbnail(
    last4: String,
    isTravelCard: Boolean,
    modifier: Modifier = Modifier,
    cardStyle: String? = null
) {
    val normalizedStyle = cardStyle?.lowercase()
    if (normalizedStyle != null && (normalizedStyle.startsWith("travel") || normalizedStyle == "t_travel")) {
        ru.ttravel.app.ui.cards.CardMiniArtwork(
            cardStyle = normalizedStyle,
            last4 = last4
        )
        return
    }

    val brush = when {
        normalizedStyle == "debit" || normalizedStyle == "red" ->
            Brush.linearGradient(listOf(Color(0xFFE6003A), Color(0xFF9E0028)))
        normalizedStyle == "money" || normalizedStyle == "white" ->
            Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F4F7)))
        isTravelCard ->
            Brush.linearGradient(listOf(CardTravelBrownLight, CardTravelBrownDark))
        else ->
            Brush.linearGradient(listOf(CardBlackTop, CardBlackBottom))
    }
    val isLight = normalizedStyle == "money" || normalizedStyle == "white"
    val contentColor = if (isLight) TBlack else TWhite

    Box(
        modifier = modifier
            .size(width = 58.dp, height = 38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(brush)
            .then(
                if (isLight) {
                    Modifier.border(0.75.dp, TBorderGray, RoundedCornerShape(8.dp))
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        if (!isTravelCard && !isLight && normalizedStyle != "debit" && normalizedStyle != "red") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(TYellow.copy(alpha = 0.85f))
            )
        }
        AmountText(
            text = last4,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.align(Alignment.BottomStart)
        )
        Text(
            text = "МИР",
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor.copy(alpha = 0.8f),
            modifier = Modifier.align(Alignment.BottomEnd)
        )
    }
}

/**
 * Кружок выбора участника при делении чека.
 */
@Composable
fun ParticipantSelectionCircle(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) TYellow else Color.Transparent)
            .border(
                width = 1.5.dp,
                color = if (selected) TYellow else TBorderGray,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawPath(
                    path = Path().apply {
                        moveTo(size.width * 0.12f, size.height * 0.52f)
                        lineTo(size.width * 0.42f, size.height * 0.82f)
                        lineTo(size.width * 0.88f, size.height * 0.22f)
                    },
                    color = TBlack,
                    style = Stroke(
                        width = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }
    }
}

/**
 * Единая нижняя панель навигации: 0 — «Главная», 1 — «Поездки», 2 — «Платежи».
 */
@Composable
fun TTravelBottomTabBar(
    selectedTabIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = TWhite,
        shadowElevation = 8.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomNavTabItem(
                label = "Главная",
                iconRes = Res.drawable.ic_t_shield,
                selected = selectedTabIndex == 0,
                isBrandLogo = true,
                onClick = { onTabSelected(0) }
            )
            BottomNavTabItem(
                label = "Поездки",
                iconRes = Res.drawable.ic_tab_trips,
                selected = selectedTabIndex == 1,
                onClick = { onTabSelected(1) }
            )
            BottomNavTabItem(
                label = "Платежи",
                iconRes = Res.drawable.ic_tab_payments,
                selected = selectedTabIndex == 2,
                onClick = { onTabSelected(2) }
            )
        }
    }
}

/**
 * Перекрашивает фиолетовый щит `ic_t_shield` в `TSecondaryText` (#8E8E93),
 * сохраняя белую букву «Т» (#FFFFFF) и прозрачный фон вокруг щита.
 */
private val BrandShieldUnselectedColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0f, 0.636f, 0.364f, 0f, 0f,
            0f, 0.636f, 0.364f, 0f, 0f,
            0f, 0.608f, 0.392f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

@Composable
private fun BottomNavTabItem(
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
                colorFilter = if (selected) null else BrandShieldUnselectedColorFilter,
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
