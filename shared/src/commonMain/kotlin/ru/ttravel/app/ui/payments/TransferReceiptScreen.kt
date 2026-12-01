package ru.ttravel.app.ui.payments

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSecondaryButton
import ru.ttravel.app.ui.expenses.AmountText
import ru.ttravel.app.ui.expenses.ElevatedInfoCard
import ru.ttravel.app.ui.expenses.TripCardThumbnail
import ru.ttravel.app.ui.expenses.formatKopecks
import kotlin.math.abs

/**
 * Экран 12: Квитанция успешного перевода («Готово»).
 * Соответствует макетам `259:463`, `262:633` в Figma.
 */
@Composable
fun TransferReceiptScreen(
    recipientName: String,
    recipientPhone: String,
    amountKopecks: Long,
    cardTitle: String,
    cardLast4: String,
    isTravelCard: Boolean,
    balanceBeforeKopecks: Long,
    balanceAfterKopecks: Long,
    onDoneClick: () -> Unit,
    cardStyle: String? = null,
    showTravelCardPromo: Boolean = !isTravelCard,
    onOrderTravelCardClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            TBankTransferEmblem()

            Spacer(modifier = Modifier.height(26.dp))

            Text(
                text = recipientName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            AmountText(
                text = recipientPhone,
                fontSize = 14.sp,
                color = TSecondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            AmountText(
                text = formatKopecks(-abs(amountKopecks)),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(26.dp))

            ElevatedInfoCard {
                Text(
                    text = "Перевод со счета",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TripCardThumbnail(
                        last4 = cardLast4,
                        isTravelCard = isTravelCard,
                        cardStyle = cardStyle
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = cardTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TBlack
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AmountText(
                                text = formatKopecks(balanceBeforeKopecks),
                                fontSize = 13.sp,
                                color = TSecondaryText,
                                extraStyle = TextStyle(textDecoration = TextDecoration.LineThrough)
                            )
                            Text(
                                text = "  →  ",
                                fontSize = 13.sp,
                                color = TSecondaryText
                            )
                            AmountText(
                                text = formatKopecks(balanceAfterKopecks),
                                fontSize = 13.sp,
                                color = TSecondaryText
                            )
                        }
                    }
                }
            }

            if (showTravelCardPromo) {
                Spacer(modifier = Modifier.height(16.dp))
                ElevatedInfoCard {
                    Text(
                        text = "Карта Т-путешествия",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "За границу – с выгодой! Получайте повышенный кэшбэк за рестораны, метро и такси. Оформите карту Т-Путешествия.",
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TSecondaryButton(
                        text = "Перейти к оформлению!",
                        onClick = onOrderTravelCardClick,
                        height = 54.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        TPrimaryButton(
            text = "Готово",
            onClick = onDoneClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TBankTransferEmblem() {
    Box(
        modifier = Modifier
            .size(78.dp)
            .clip(CircleShape)
            .background(TYellow),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(38.dp)) {
            val shieldPath = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.12f)
                lineTo(size.width * 0.86f, size.height * 0.12f)
                lineTo(size.width * 0.86f, size.height * 0.56f)
                quadraticTo(
                    size.width * 0.86f,
                    size.height * 0.82f,
                    size.width * 0.50f,
                    size.height * 0.94f
                )
                quadraticTo(
                    size.width * 0.14f,
                    size.height * 0.82f,
                    size.width * 0.14f,
                    size.height * 0.56f
                )
                close()
            }
            drawPath(path = shieldPath, color = TWhite)
        }
        Text(
            text = "Т",
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TBlack,
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferReceiptTravelPreview() {
    TTravelTheme {
        TransferReceiptScreen(
            recipientName = "Кирилл Р.",
            recipientPhone = "+7 909 536 03 09",
            amountKopecks = 612_300L,
            cardTitle = "T-travel",
            cardLast4 = "1345",
            isTravelCard = true,
            balanceBeforeKopecks = 4_713_345L,
            balanceAfterKopecks = 4_101_045L,
            onDoneClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransferReceiptBlackPromoPreview() {
    TTravelTheme {
        TransferReceiptScreen(
            recipientName = "Кирилл Р.",
            recipientPhone = "+7 909 536 03 09",
            amountKopecks = 763_100L,
            cardTitle = "T-bank Black",
            cardLast4 = "2847",
            isTravelCard = false,
            balanceBeforeKopecks = 5_219_800L,
            balanceAfterKopecks = 4_456_700L,
            showTravelCardPromo = true,
            onDoneClick = {}
        )
    }
}
