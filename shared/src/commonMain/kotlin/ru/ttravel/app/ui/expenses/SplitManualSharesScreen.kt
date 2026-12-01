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
 * Экран 8: «Установите сумму» — ручной ввод долей для каждого выбранного участника.
 * Соответствует макетам `142:3041`, `142:3001`, `142:3387`, `142:3352` в Figma.
 */
@Composable
fun SplitManualSharesScreen(
    amountToSplitKopecks: Long,
    participants: List<TripParticipantUi>,
    onBackClick: () -> Unit,
    onRequestTransferClick: (List<ParticipantShareUi>) -> Unit,
    operation: ExpenseOperationUi? = null,
    initialSharesKopecks: Map<String, Long> = emptyMap()
) {
    val shareInputs = remember(participants, initialSharesKopecks) {
        mutableStateMapOf<String, String>().apply {
            participants.forEach { participant ->
                val initial = initialSharesKopecks[participant.id] ?: 0L
                put(participant.id, if (initial > 0L) formatEditableKopecks(initial) else "")
            }
        }
    }

    val shares = participants.map { participant ->
        val kopecks = parseKopecksInput(shareInputs[participant.id].orEmpty()) ?: 0L
        ParticipantShareUi(participant = participant, shareKopecks = kopecks)
    }
    val enteredSumKopecks = shares.sumOf { it.shareKopecks }
    val diffKopecks = amountToSplitKopecks - enteredSumKopecks
    val isValidSum = enteredSumKopecks > 0L && enteredSumKopecks <= amountToSplitKopecks && amountToSplitKopecks > 0L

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
                text = "Установите сумму",
                fontSize = 30.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Если каждый путешественник потратил разную сумму, то просто укажите ее вручную и запросите перевод",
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

                Spacer(modifier = Modifier.height(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    participants.forEach { participant ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TAvatar(
                                name = participant.name,
                                role = participant.role,
                                hat = participant.hat,
                                avatarPreset = participant.avatarPreset,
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
                            Spacer(modifier = Modifier.width(8.dp))
                            InlineKopeckAmountInput(
                                value = shareInputs[participant.id].orEmpty(),
                                onValueChange = { next ->
                                    shareInputs[participant.id] = next
                                },
                                isError = enteredSumKopecks > amountToSplitKopecks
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
            text = "Запросить перевод",
            enabled = isValidSum,
            onClick = { onRequestTransferClick(shares) },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitManualSharesCardPreview() {
    TTravelTheme {
        SplitManualSharesScreen(
            amountToSplitKopecks = 1_375_400L,
            participants = listOf(ExpensePreviewSamples.polina, ExpensePreviewSamples.eva),
            operation = ExpensePreviewSamples.asicsUnsplit,
            initialSharesKopecks = mapOf(
                ExpensePreviewSamples.polina.id to 612_300L,
                ExpensePreviewSamples.eva.id to 763_100L
            ),
            onBackClick = {},
            onRequestTransferClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitManualSharesCashPreview() {
    TTravelTheme {
        SplitManualSharesScreen(
            amountToSplitKopecks = 1_435_617L,
            participants = listOf(
                ExpensePreviewSamples.polina,
                ExpensePreviewSamples.eva,
                ExpensePreviewSamples.kirill
            ),
            operation = null,
            initialSharesKopecks = mapOf(
                ExpensePreviewSamples.polina.id to 578_900L,
                ExpensePreviewSamples.eva.id to 489_600L,
                ExpensePreviewSamples.kirill.id to 367_117L
            ),
            onBackClick = {},
            onRequestTransferClick = {}
        )
    }
}
