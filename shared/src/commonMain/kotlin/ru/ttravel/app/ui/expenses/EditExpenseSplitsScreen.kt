package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton

/**
 * Экран 3: «Измените сумму» — редактирование долей уже поделённой траты.
 * Соответствует макетам `213:1570`, `213:1640` в Figma.
 */
@Composable
fun EditExpenseSplitsScreen(
    operation: ExpenseOperationUi,
    totalSplitAmountKopecks: Long,
    initialShares: List<ParticipantShareUi>,
    onBackClick: () -> Unit,
    onSaveChanges: (List<ParticipantShareUi>) -> Unit
) {
    val shareInputs = remember(initialShares) {
        mutableStateMapOf<String, String>().apply {
            initialShares.forEach { share ->
                put(share.participant.id, formatEditableKopecks(share.shareKopecks))
            }
        }
    }

    val parsedShares = initialShares.map { share ->
        val amount = parseKopecksInput(shareInputs[share.participant.id].orEmpty()) ?: 0L
        ParticipantShareUi(participant = share.participant, shareKopecks = amount)
    }
    val enteredSumKopecks = parsedShares.sumOf { it.shareKopecks }
    val diffKopecks = totalSplitAmountKopecks - enteredSumKopecks
    val isValidSum = enteredSumKopecks > 0L && enteredSumKopecks <= totalSplitAmountKopecks && totalSplitAmountKopecks > 0L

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
                text = "Измените сумму",
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Указали неверную сумму? Не беда, исправьте её на верную и участники получат уведомление",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                color = TDarkGray
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = operation.dateGroup,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(6.dp))

            ExpenseOperationRow(
                operation = operation.copy(
                    totalAmountKopecks = -kotlin.math.abs(operation.totalAmountKopecks),
                    splitDeltaKopecks = null,
                    isSplit = false
                ),
                showOnlyTotal = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedInfoCard {
                AmountText(
                    text = "Делим ${formatKopecks(totalSplitAmountKopecks)}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    initialShares.forEach { share ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TAvatar(
                                name = share.participant.name,
                                role = share.participant.role,
                                hat = share.participant.hat,
                                avatarPreset = share.participant.avatarPreset,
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
                            Spacer(modifier = Modifier.width(8.dp))
                            InlineKopeckAmountInput(
                                value = shareInputs[share.participant.id].orEmpty(),
                                onValueChange = { next ->
                                    shareInputs[share.participant.id] = next
                                },
                                isError = enteredSumKopecks > totalSplitAmountKopecks
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when {
                    diffKopecks == 0L -> {
                        AmountText(
                            text = "Сумма распределена полностью",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TGreen
                        )
                    }
                    diffKopecks > 0L -> {
                        AmountText(
                            text = "Не распределено: ${formatKopecks(diffKopecks)}",
                            fontSize = 13.sp,
                            color = TSecondaryText
                        )
                    }
                    else -> {
                        AmountText(
                            text = "Превышение на: ${formatKopecks(-diffKopecks)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TRed
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        TPrimaryButton(
            text = "Сохранить изменения",
            enabled = isValidSum,
            onClick = { onSaveChanges(parsedShares) },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun EditExpenseSplitsScreenPreview() {
    TTravelTheme {
        EditExpenseSplitsScreen(
            operation = ExpensePreviewSamples.asicsSplit,
            totalSplitAmountKopecks = 13_754_00L,
            initialShares = listOf(
                ParticipantShareUi(ExpensePreviewSamples.polina, 6_023_00L),
                ParticipantShareUi(ExpensePreviewSamples.eva, 7_731_00L)
            ),
            onBackClick = {},
            onSaveChanges = {}
        )
    }
}
