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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TGreenSoft
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TRedSoft
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TDangerSoftButton
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSecondaryButton
import kotlin.math.abs

private val CashbackPillDark = Color(0xFF3C3C40)

/**
 * Экран 2: Детали операции / траты (неподелённая, поделённая, чек и адрес).
 * Соответствует макетам `213:1744`, `213:1286`, `213:1683`, `213:1822` в Figma.
 */
@Composable
fun ExpenseDetailScreen(
    operation: ExpenseOperationUi,
    onBackClick: () -> Unit,
    onSplitClick: () -> Unit = {},
    onEditSplitsClick: () -> Unit = {},
    onUploadReceiptClick: () -> Unit = {},
    onCardHelpClick: () -> Unit = {},
    onDisputeClick: (() -> Unit)? = null,
    onResolveDisputeClick: (() -> Unit)? = null,
    onTabSelected: (Int) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TWhite)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            TBackTopBar(onBackClick = onBackClick)
            Text(
                text = operation.dateTimeLabel,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = TBlack,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            MerchantLogoBadge(
                merchantName = operation.merchantName,
                logoKey = operation.logoKey,
                paymentType = operation.paymentType,
                size = 78.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = operation.merchantName,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = operation.category,
                fontSize = 14.sp,
                color = TSecondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            val delta = operation.splitDeltaKopecks
            if (operation.isSplit && delta != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AmountText(
                        text = "${formatKopecks(operation.totalAmountKopecks)} / ",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                    AmountText(
                        text = formatKopecks(delta, showPlusSign = delta > 0L),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (delta >= 0L) TGreen else TRed
                    )
                }
            } else {
                AmountText(
                    text = formatKopecks(operation.totalAmountKopecks),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
            }

            if (operation.status == ExpenseStatus.DISPUTED) {
                Spacer(modifier = Modifier.height(14.dp))
                ElevatedInfoCard(
                    backgroundColor = TRedSoft,
                    shadowElevation = 0.dp,
                    cornerRadius = 16.dp,
                    contentPadding = 14.dp
                ) {
                    Text(
                        text = "Трата оспорена и временно не учитывается во взаиморасчётах",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TRed
                    )
                    if (!operation.disputeReason.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = operation.disputeReason,
                            fontSize = 13.sp,
                            color = TDarkGray
                        )
                    }
                    if (onResolveDisputeClick != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TSecondaryButton(
                            text = "Снять спор",
                            onClick = onResolveDisputeClick,
                            height = 44.dp
                        )
                    }
                }
            }

            if (operation.cashbackKopecks > 0L) {
                Spacer(modifier = Modifier.height(18.dp))
                ElevatedInfoCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Кэшбек за покупку",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TBlack,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(CashbackPillDark)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            AmountText(
                                text = "+${formatKopecks(operation.cashbackKopecks, showCurrency = false)}₽",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TWhite
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (operation.isSplit && operation.splits.isNotEmpty()) {
                val sharedTotalKopecks = operation.splitDeltaKopecks?.let { abs(it) }
                    ?: operation.splits.sumOf { it.shareKopecks }

                ElevatedInfoCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AmountText(
                            text = "Разделили ${formatKopecks(sharedTotalKopecks)}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TBlack,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onEditSplitsClick),
                            contentAlignment = Alignment.Center
                        ) {
                            EditPencilIcon()
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        operation.splits.forEach { share ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TAvatar(
                                    name = share.participant.name,
                                    role = share.participant.role,
                                    hat = share.participant.hat,
                                    size = 44.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = share.participant.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TBlack
                                    )
                                    Text(
                                        text = share.participant.subtitle,
                                        fontSize = 13.sp,
                                        color = TSecondaryText
                                    )
                                }
                                AmountText(
                                    text = formatKopecks(share.shareKopecks),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TBlack
                                )
                            }
                        }
                    }
                }
            } else {
                ElevatedInfoCard {
                    Text(
                        text = "Разделить покупку",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Выберите участников и распределите сумму поровну или по долям",
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TPrimaryButton(
                        text = "Поделить счет",
                        onClick = onSplitClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ElevatedInfoCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (operation.paymentType == ExpensePaymentType.CASH) {
                            "Наличный расчёт"
                        } else {
                            "Покупка по карте"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Справка",
                        fontSize = 14.sp,
                        color = TSecondaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onCardHelpClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TripCardThumbnail(
                        last4 = operation.cardLast4,
                        isTravelCard = "travel" in operation.cardTitle.lowercase()
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = operation.cardTitle,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TBlack
                        )
                        if (operation.cardBalanceKopecks != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            AmountText(
                                text = formatKopecks(operation.cardBalanceKopecks),
                                fontSize = 13.sp,
                                color = TSecondaryText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            ElevatedInfoCard {
                Text(
                    text = "Добавить чек",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (operation.receiptAttached) {
                        "Чек прикреплён и доступен всем участникам поездки"
                    } else {
                        "Прикрепите чек, чтобы все участники поездки были в курсе расходов"
                    },
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = if (operation.receiptAttached) TGreen else TDarkGray
                )
                if (operation.receiptAttached) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TGreenSoft)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Фото чека загружено",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TGreen
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                TPrimaryButton(
                    text = if (operation.receiptAttached) "Заменить фото" else "Загрузить фото",
                    onClick = onUploadReceiptClick
                )
            }

            if (!operation.address.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                ElevatedInfoCard {
                    Text(
                        text = "Адрес",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = operation.address,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = TDarkGray
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(TLightGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "📍 ${operation.merchantName}",
                            fontSize = 14.sp,
                            color = TSecondaryText
                        )
                    }
                }
            }

            if (onDisputeClick != null && operation.status != ExpenseStatus.DISPUTED) {
                Spacer(modifier = Modifier.height(14.dp))
                TDangerSoftButton(
                    text = "Оспорить трату",
                    onClick = onDisputeClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
        }

        TTravelBottomTabBar(
            selectedTabIndex = 1,
            onTabSelected = onTabSelected
        )
    }
}

@Composable
private fun EditPencilIcon() {
    Canvas(modifier = Modifier.size(16.dp)) {
        val stroke = 1.6.dp.toPx()
        drawLine(
            color = TSecondaryText,
            start = Offset(size.width * 0.22f, size.height * 0.78f),
            end = Offset(size.width * 0.78f, size.height * 0.22f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = TSecondaryText,
            start = Offset(size.width * 0.65f, size.height * 0.16f),
            end = Offset(size.width * 0.84f, size.height * 0.35f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = TSecondaryText,
            start = Offset(size.width * 0.15f, size.height * 0.85f),
            end = Offset(size.width * 0.34f, size.height * 0.82f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailUnsplitPreview() {
    TTravelTheme {
        ExpenseDetailScreen(
            operation = ExpensePreviewSamples.adidasUnsplit,
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseDetailSplitPreview() {
    TTravelTheme {
        ExpenseDetailScreen(
            operation = ExpensePreviewSamples.asicsSplit,
            onBackClick = {}
        )
    }
}
