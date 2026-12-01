package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton

/**
 * Экран 4: «Выберите операцию» — выбор карточной траты для деления или переход к наличным.
 * Соответствует макетам `142:2574`, `200:840` в Figma.
 */
@Composable
fun SelectOperationToSplitScreen(
    operations: List<ExpenseOperationUi>,
    onBackClick: () -> Unit,
    onOperationSelected: (ExpenseOperationUi) -> Unit,
    onCashCalculationClick: () -> Unit
) {
    val grouped = remember(operations) { operations.groupBy { it.dateGroup } }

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
            text = "Выберите операцию",
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Выберите операцию, после чего определите количество людей, между которыми будет поделен счет",
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = TDarkGray
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (grouped.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Все операции поделены",
                    fontSize = 16.sp,
                    color = TSecondaryText,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                grouped.forEach { (dateLabel, items) ->
                    Text(
                        text = dateLabel,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items.forEach { op ->
                            ExpenseOperationRow(
                                operation = op,
                                showOnlyTotal = true,
                                onClick = { onOperationSelected(op) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TPrimaryButton(
            text = "Расчет наличными",
            onClick = onCashCalculationClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectOperationToSplitPreview() {
    TTravelTheme {
        SelectOperationToSplitScreen(
            operations = ExpensePreviewSamples.sampleUnsplitOperations,
            onBackClick = {},
            onOperationSelected = {},
            onCashCalculationClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectOperationEmptyPreview() {
    TTravelTheme {
        SelectOperationToSplitScreen(
            operations = emptyList(),
            onBackClick = {},
            onOperationSelected = {},
            onCashCalculationClick = {}
        )
    }
}
