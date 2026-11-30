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
import ru.ttravel.app.theme.TGreen
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSecondaryButton

/**
 * Экран 6: «Расчет наличными» — ввод суммы наличного чека и опциональное прикрепление фото чека.
 * Соответствует макетам `142:3166`, `142:3236` в Figma.
 */
@Composable
fun CashExpenseAmountScreen(
    onBackClick: () -> Unit,
    onNextClick: (Long) -> Unit,
    initialAmountKopecks: Long? = null,
    receiptAttached: Boolean = false,
    onAttachReceiptClick: (() -> Unit)? = null
) {
    var amountText by remember(initialAmountKopecks) {
        mutableStateOf(initialAmountKopecks?.let { formatEditableKopecks(it) }.orEmpty())
    }
    val parsedAmount = parseKopecksInput(amountText)
    val isValid = parsedAmount != null && parsedAmount > 0L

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
            text = "Расчет наличными",
            fontSize = 30.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Оплатили наличными? Добавьте чек, укажите сумму и поделите счёт — приложение учтёт расход и отправит напоминания.",
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = TDarkGray
        )

        Spacer(modifier = Modifier.height(24.dp))

        TAmountField(
            value = amountText,
            onValueChange = { amountText = it },
            label = "Укажите сумму чека",
            placeholder = "Сумма чека",
            keyboardActions = KeyboardActions(
                onDone = {
                    if (isValid && parsedAmount != null) {
                        onNextClick(parsedAmount)
                    }
                }
            )
        )

        if (onAttachReceiptClick != null) {
            Spacer(modifier = Modifier.height(16.dp))
            TSecondaryButton(
                text = if (receiptAttached) "Чек прикреплён" else "Добавить чек",
                onClick = onAttachReceiptClick,
                height = 50.dp
            )
            if (receiptAttached) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Фото чека готово к отправке",
                    fontSize = 13.sp,
                    color = TGreen
                )
            }
        }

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
private fun CashExpenseAmountEmptyPreview() {
    TTravelTheme {
        CashExpenseAmountScreen(
            onBackClick = {},
            onNextClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CashExpenseAmountFilledPreview() {
    TTravelTheme {
        CashExpenseAmountScreen(
            initialAmountKopecks = 1_435_617L,
            onBackClick = {},
            onNextClick = {}
        )
    }
}
