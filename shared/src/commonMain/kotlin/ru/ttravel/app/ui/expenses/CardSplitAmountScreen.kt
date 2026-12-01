package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton

/**
 * Экран 5: «Безналичный расчет» — ввод суммы к разделению без учёта своей доли.
 * Соответствует макетам `213:1970`, `221:1990` в Figma.
 */
@Composable
fun CardSplitAmountScreen(
    onBackClick: () -> Unit,
    onNextClick: (Long) -> Unit,
    initialAmountKopecks: Long? = null,
    maxAmountKopecks: Long? = null
) {
    var amountText by remember(initialAmountKopecks) {
        mutableStateOf(initialAmountKopecks?.let { formatEditableKopecks(it) }.orEmpty())
    }
    val parsedAmount = parseKopecksInput(amountText)
    val exceedsMax = maxAmountKopecks != null && parsedAmount != null && parsedAmount > maxAmountKopecks
    val isValid = parsedAmount != null && parsedAmount > 0L && !exceedsMax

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
            text = "Безналичный расчет",
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Укажите часть чека без учёта вашей доли – мы поделим её между остальными участниками",
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = TDarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        TAmountField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "Сумма к разделению",
            placeholder = "Введите сумму",
            isError = exceedsMax,
            errorText = if (exceedsMax && maxAmountKopecks != null) {
                "Сумма не может превышать ${formatKopecks(maxAmountKopecks)}"
            } else {
                null
            },
            keyboardActions = KeyboardActions(
                onDone = {
                    if (isValid && parsedAmount != null) {
                        onNextClick(parsedAmount)
                    }
                }
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        TPrimaryButton(
            text = "Далее",
            enabled = isValid,
            onClick = { parsedAmount?.let(onNextClick) },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun CardSplitAmountEmptyPreview() {
    TTravelTheme {
        CardSplitAmountScreen(
            onBackClick = {},
            onNextClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CardSplitAmountFilledPreview() {
    TTravelTheme {
        CardSplitAmountScreen(
            initialAmountKopecks = 1_375_400L,
            maxAmountKopecks = 2_135_600L,
            onBackClick = {},
            onNextClick = {}
        )
    }
}
