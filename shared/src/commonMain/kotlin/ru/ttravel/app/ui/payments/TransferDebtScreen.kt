package ru.ttravel.app.ui.payments

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.expenses.AmountText
import ru.ttravel.app.ui.expenses.formatEditableKopecks
import ru.ttravel.app.ui.expenses.formatKopecks
import ru.ttravel.app.ui.expenses.parseKopecksInput
import ru.ttravel.app.ui.expenses.sanitizeKopecksInput
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.travel_card_gold
import ttravel.shared.generated.resources.travel_card_leather
import ttravel.shared.generated.resources.travel_card_silver

private val FigmaTitleColor = Color(0xFF303030)
private val AmountFieldBg = Color(0xFFF0F1F3)
private val BlackBannerLight = Color(0xFF33353A)
private val BlackBannerDark = Color(0xFF151618)
private val DebitBannerLight = Color(0xFFE6003A)
private val DebitBannerDark = Color(0xFF9E0028)
private val NoCardBannerBg = Color(0xFFECEEF2)
private val NoCardBannerBorder = Color(0xFFDADCE0)

/**
 * Экран 11: «Перевести» — экран перевода долга с выбранной карты.
 * Соответствует макетам `252:415`, `262:616` в Figma.
 */
@Composable
fun TransferDebtScreen(
    card: PaymentCardUi?,
    initialAmountKopecks: Long,
    onBackClick: () -> Unit,
    onTransferClick: (amountKopecks: Long, selectedCard: PaymentCardUi) -> Unit,
    availableCards: List<PaymentCardUi> = listOfNotNull(card),
    recipientName: String? = null
) {
    var selectedCard by remember(card, availableCards) {
        mutableStateOf(card ?: availableCards.firstOrNull())
    }
    var amountText by remember(initialAmountKopecks) {
        mutableStateOf(formatEditableKopecks(initialAmountKopecks))
    }

    val activeCard = selectedCard
    val parsedAmount = parseKopecksInput(amountText)
    val insufficientBalance = activeCard != null && parsedAmount != null && parsedAmount > activeCard.balanceKopecks
    val isValid = activeCard != null && parsedAmount != null && parsedAmount > 0L && !insufficientBalance
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                // Тап вне поля ввода: клавиатура скрывается, выделение уходит
                onClick = { focusManager.clearFocus() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Перевести",
            fontSize = 30.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.Bold,
            color = FigmaTitleColor
        )

        Spacer(modifier = Modifier.height(20.dp))

        TransferCardBanner(
            card = activeCard,
            canSwitchCard = availableCards.size > 1,
            onSwitchCard = {
                if (availableCards.size > 1 && activeCard != null) {
                    val idx = availableCards.indexOfFirst { it.id == activeCard.id }
                    val nextIdx = if (idx < 0) 0 else (idx + 1) % availableCards.size
                    selectedCard = availableCards[nextIdx]
                }
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Сумма перевода",
            fontSize = 21.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Bold,
            color = FigmaTitleColor
        )

        Spacer(modifier = Modifier.height(15.dp))

        TransferAmountInputBox(
            value = amountText,
            onValueChange = { amountText = it },
            isError = activeCard == null || insufficientBalance,
            errorText = when {
                activeCard == null -> "Перевод недоступен — сначала оформите карту"
                else -> "Недостаточно средств на карте (${formatKopecks(activeCard.balanceKopecks)})"
            },
            onDone = {
                if (isValid && parsedAmount != null && activeCard != null) {
                    onTransferClick(parsedAmount, activeCard)
                }
            }
        )

        Spacer(modifier = Modifier.weight(1f))

        TPrimaryButton(
            text = "Перевести",
            enabled = isValid,
            onClick = {
                if (parsedAmount != null && activeCard != null) {
                    onTransferClick(parsedAmount, activeCard)
                }
            },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TransferAmountInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    isError: Boolean,
    errorText: String,
    onDone: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val borderColor = when {
        isError -> TRed
        isFocused -> TYellow
        else -> Color.Transparent
    }
    val base = LocalTextStyle.current
    // TextFieldValue позволяет программно управлять кареткой (переносить её в конец)
    var fieldValue by remember { mutableStateOf(TextFieldValue(value)) }

    // Синхронизация при внешнем изменении value (например, очистка)
    LaunchedEffect(value) {
        if (fieldValue.text != value) {
            fieldValue = TextFieldValue(value, selection = TextRange(value.length))
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(AmountFieldBg)
                .border(1.5.dp, borderColor, RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        // Каретка — всегда в конец введённой суммы, поле в фокусе
                        focusRequester.requestFocus()
                        fieldValue = fieldValue.copy(
                            selection = TextRange(fieldValue.text.length)
                        )
                    }
                )
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.width(IntrinsicSize.Min)) {
                if (value.isEmpty()) {
                    Text(
                        text = "Введите сумму",
                        fontSize = 17.sp,
                        color = TSecondaryText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                BasicTextField(
                    value = fieldValue,
                    onValueChange = { next ->
                        val sanitized = sanitizeKopecksInput(next.text)
                        // Каретка сохраняется там, где поставил пользователь
                        // (позиция ограничивается длиной санитизированной строки)
                        val caret = next.selection.end.coerceIn(0, sanitized.length)
                        fieldValue = TextFieldValue(
                            text = sanitized,
                            selection = TextRange(caret)
                        )
                        onValueChange(sanitized)
                    },
                    modifier = Modifier.focusRequester(focusRequester),
                    singleLine = true,
                    textStyle = base.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = TBlack,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(TBlack),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    keyboardActions = KeyboardActions(onDone = { onDone() }),
                    interactionSource = interactionSource
                )
            }
            if (value.isNotEmpty()) {
                Spacer(modifier = Modifier.width(6.dp))
                AmountText(
                    text = "₽",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        if (isError) {
            Text(
                text = errorText,
                fontSize = 13.sp,
                color = TRed,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )
        } else {
            Text(
                text = "Без комиссии",
                fontSize = 13.sp,
                color = FigmaTitleColor.copy(alpha = 0.72f),
                modifier = Modifier.padding(top = 10.dp, start = 4.dp)
            )
        }
    }
}

@Composable
private fun TransferCardBanner(
    card: PaymentCardUi?,
    canSwitchCard: Boolean,
    onSwitchCard: () -> Unit
) {
    val shape = RoundedCornerShape(26.dp)
    if (card == null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(97.dp),
            shape = shape,
            color = NoCardBannerBg,
            shadowElevation = 6.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(1.dp, NoCardBannerBorder, shape)
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text(
                        text = "Нет карты",
                        fontSize = 15.sp,
                        color = TSecondaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Перевод недоступен",
                        fontSize = 21.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaTitleColor
                    )
                }
            }
        }
        return
    }

    val style = card.cardStyle.lowercase()
    val travelDrawable: DrawableResource? = when {
        style == "travel_metal" -> Res.drawable.travel_card_silver
        style == "travel_gold" -> Res.drawable.travel_card_gold
        style == "travel_leather" || style == "t_travel" || card.isTravelCard ->
            Res.drawable.travel_card_leather
        else -> null
    }
    val isLightCard = style == "money" || style == "white" ||
        style == "travel_metal" || style == "travel_gold"
    val primaryTextColor = if (isLightCard) Color(0xFF1C1D20) else TWhite
    val secondaryTextColor = if (isLightCard) {
        Color(0xFF1C1D20).copy(alpha = 0.78f)
    } else {
        TWhite.copy(alpha = 0.88f)
    }

    val fallbackBrush = when {
        style == "debit" || style == "red" -> Brush.linearGradient(listOf(DebitBannerLight, DebitBannerDark))
        style == "money" || style == "white" -> Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF3F4F7)))
        else -> Brush.linearGradient(listOf(BlackBannerLight, BlackBannerDark))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(97.dp),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = 12.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .then(
                    if (travelDrawable == null) {
                        Modifier.background(fallbackBrush)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (style == "money" || style == "white") {
                        Modifier.border(1.dp, Color(0xFFE2E4E9), shape)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (canSwitchCard) {
                        Modifier.clickable(onClick = onSwitchCard)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (travelDrawable != null) {
                Image(
                    painter = painterResource(travelDrawable),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                val overlayBrush = when (style) {
                    "travel_metal" -> Brush.horizontalGradient(
                        listOf(Color(0x66EAECEF), Color(0x1AEAECEF))
                    )
                    "travel_gold" -> Brush.horizontalGradient(
                        listOf(Color(0x4DF7C957), Color(0x14F7C957))
                    )
                    else -> Brush.horizontalGradient(
                        listOf(Color(0x40000000), Color(0x1F000000))
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(overlayBrush)
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 24.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "с ${card.title} • ${card.last4}",
                        fontSize = 15.sp,
                        lineHeight = 18.sp,
                        color = secondaryTextColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (canSwitchCard) {
                        Text(
                            text = "Сменить",
                            fontSize = 12.sp,
                            color = secondaryTextColor.copy(alpha = 0.85f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                AmountText(
                    text = formatKopecks(card.balanceKopecks),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryTextColor
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferDebtTravelCardPreview() {
    TTravelTheme {
        TransferDebtScreen(
            card = PaymentPreviewSamples.travelCard,
            initialAmountKopecks = 612_300L,
            availableCards = listOf(PaymentPreviewSamples.travelCard, PaymentPreviewSamples.blackCard),
            onBackClick = {},
            onTransferClick = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferDebtNoCardPreview() {
    TTravelTheme {
        TransferDebtScreen(
            card = null,
            initialAmountKopecks = 612_300L,
            availableCards = emptyList(),
            onBackClick = {},
            onTransferClick = { _, _ -> }
        )
    }
}
