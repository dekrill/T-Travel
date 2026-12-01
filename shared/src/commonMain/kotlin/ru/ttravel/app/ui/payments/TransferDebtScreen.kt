package ru.ttravel.app.ui.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.expenses.AmountText
import ru.ttravel.app.ui.expenses.TAmountField
import ru.ttravel.app.ui.expenses.formatEditableKopecks
import ru.ttravel.app.ui.expenses.formatKopecks
import ru.ttravel.app.ui.expenses.parseKopecksInput

private val TravelBannerLight = Color(0xFF6B3A1E)
private val TravelBannerDark = Color(0xFF3E1E0E)
private val BlackBannerLight = Color(0xFF33353A)
private val BlackBannerDark = Color(0xFF151618)

/**
 * Экран 11: «Перевести» — экран перевода долга с выбранной карты.
 * Соответствует макетам `252:415`, `262:616` в Figma.
 */
@Composable
fun TransferDebtScreen(
    card: PaymentCardUi,
    initialAmountKopecks: Long,
    onBackClick: () -> Unit,
    onTransferClick: (amountKopecks: Long, selectedCard: PaymentCardUi) -> Unit,
    availableCards: List<PaymentCardUi> = listOf(card),
    recipientName: String? = null
) {
    var selectedCard by remember(card, availableCards) { mutableStateOf(card) }
    var amountText by remember(initialAmountKopecks) {
        mutableStateOf(formatEditableKopecks(initialAmountKopecks))
    }

    val parsedAmount = parseKopecksInput(amountText)
    val insufficientBalance = parsedAmount != null && parsedAmount > selectedCard.balanceKopecks
    val isValid = parsedAmount != null && parsedAmount > 0L && !insufficientBalance

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Перевести",
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        if (!recipientName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Получатель: $recipientName",
                fontSize = 14.sp,
                color = TSecondaryText
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        val bannerBrush = if (selectedCard.isTravelCard) {
            Brush.linearGradient(listOf(TravelBannerLight, TravelBannerDark))
        } else {
            Brush.linearGradient(listOf(BlackBannerLight, BlackBannerDark))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(bannerBrush)
                .then(
                    if (availableCards.size > 1) {
                        Modifier.clickable {
                            val idx = availableCards.indexOfFirst { it.id == selectedCard.id }
                            val nextIdx = if (idx < 0) 0 else (idx + 1) % availableCards.size
                            selectedCard = availableCards[nextIdx]
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 22.dp, vertical = 18.dp)
        ) {
            Column(
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "с ${selectedCard.title} • ${selectedCard.last4}",
                        fontSize = 14.sp,
                        color = TWhite.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f)
                    )
                    if (availableCards.size > 1) {
                        Text(
                            text = "Сменить",
                            fontSize = 12.sp,
                            color = TWhite.copy(alpha = 0.7f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                AmountText(
                    text = formatKopecks(selectedCard.balanceKopecks),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TWhite
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        TAmountField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "Сумма перевода",
            placeholder = "Введите сумму",
            supportingText = "Без комиссии",
            isError = insufficientBalance,
            errorText = "Недостаточно средств на карте (${formatKopecks(selectedCard.balanceKopecks)})",
            keyboardActions = KeyboardActions(
                onDone = {
                    if (isValid && parsedAmount != null) {
                        onTransferClick(parsedAmount, selectedCard)
                    }
                }
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        TPrimaryButton(
            text = "Перевести",
            enabled = isValid,
            onClick = { parsedAmount?.let { onTransferClick(it, selectedCard) } },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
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
private fun TransferDebtBlackCardPreview() {
    TTravelTheme {
        TransferDebtScreen(
            card = PaymentPreviewSamples.blackCard,
            initialAmountKopecks = 763_100L,
            onBackClick = {},
            onTransferClick = { _, _ -> }
        )
    }
}
