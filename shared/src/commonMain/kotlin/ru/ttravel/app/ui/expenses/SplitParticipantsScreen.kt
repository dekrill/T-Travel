package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSecondaryButton

/**
 * Экран 7: «Поделите покупку» — выбор участников и способа распределения («Поровну» / «По долям»).
 * Соответствует макетам `142:2694`, `142:2817`, `142:3204`, `142:3316` в Figma.
 */
@Composable
fun SplitParticipantsScreen(
    amountToSplitKopecks: Long,
    participants: List<TripParticipantUi>,
    onBackClick: () -> Unit,
    onSplitEquallyClick: (List<TripParticipantUi>) -> Unit,
    onSplitBySharesClick: (List<TripParticipantUi>) -> Unit,
    operation: ExpenseOperationUi? = null,
    initialSelectedIds: Set<String> = emptySet()
) {
    val selectionMap = remember(participants, initialSelectedIds) {
        mutableStateMapOf<String, Boolean>().apply {
            participants.forEach { p ->
                put(p.id, p.id in initialSelectedIds)
            }
        }
    }
    val selectedParticipants = participants.filter { selectionMap[it.id] == true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Поделите покупку",
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Вы можете поделить покупку поровну между определенным количеством участников или установить конкретную сумму для каждого человека",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TDarkGray
            )

            Spacer(modifier = Modifier.height(22.dp))

            OperationContextHeader(
                operation = operation,
                amountToSplitKopecks = amountToSplitKopecks
            )

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedInfoCard {
                AmountText(
                    text = "Делим ${formatKopecks(amountToSplitKopecks)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    participants.forEach { participant ->
                        val isSelected = selectionMap[participant.id] == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { selectionMap[participant.id] = !isSelected }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TAvatar(
                                name = participant.name,
                                role = participant.role,
                                hat = participant.hat,
                                avatarPreset = participant.avatarPreset,
                                isSelected = isSelected,
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = participant.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TBlack
                                )
                                Text(
                                    text = participant.subtitle,
                                    fontSize = 13.sp,
                                    color = TSecondaryText
                                )
                            }
                            ParticipantSelectionCircle(selected = isSelected)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TSecondaryButton(
                        text = "Поровну",
                        enabled = selectedParticipants.isNotEmpty(),
                        onClick = { onSplitEquallyClick(selectedParticipants) },
                        modifier = Modifier.weight(1f),
                        height = 56.dp
                    )
                    TPrimaryButton(
                        text = "По долям",
                        enabled = selectedParticipants.isNotEmpty(),
                        onClick = { onSplitBySharesClick(selectedParticipants) },
                        modifier = Modifier.weight(1f),
                        height = 56.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun OperationContextHeader(
    operation: ExpenseOperationUi?,
    amountToSplitKopecks: Long
) {
    if (operation != null) {
        Text(
            text = operation.dateGroup,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(6.dp))
        ExpenseOperationRow(
            operation = operation.copy(
                totalAmountKopecks = kotlin.math.abs(operation.totalAmountKopecks),
                splitDeltaKopecks = -kotlin.math.abs(amountToSplitKopecks),
                isSplit = true
            )
        )
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MerchantLogoBadge(
                merchantName = "Наличный расчет",
                paymentType = ExpensePaymentType.CASH,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Наличный расчет",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack,
                modifier = Modifier.weight(1f)
            )
            AmountText(
                text = "${formatKopecks(amountToSplitKopecks, showCurrency = false)}₽",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitParticipantsCardPreview() {
    TTravelTheme {
        SplitParticipantsScreen(
            amountToSplitKopecks = 1_375_400L,
            participants = listOf(ExpensePreviewSamples.polina, ExpensePreviewSamples.eva),
            operation = ExpensePreviewSamples.asicsUnsplit,
            initialSelectedIds = setOf(ExpensePreviewSamples.polina.id, ExpensePreviewSamples.eva.id),
            onBackClick = {},
            onSplitEquallyClick = {},
            onSplitBySharesClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitParticipantsCashPreview() {
    TTravelTheme {
        SplitParticipantsScreen(
            amountToSplitKopecks = 1_435_617L,
            participants = listOf(
                ExpensePreviewSamples.polina,
                ExpensePreviewSamples.eva,
                ExpensePreviewSamples.kirill
            ),
            operation = null,
            initialSelectedIds = setOf(ExpensePreviewSamples.polina.id, ExpensePreviewSamples.eva.id),
            onBackClick = {},
            onSplitEquallyClick = {},
            onSplitBySharesClick = {}
        )
    }
}
