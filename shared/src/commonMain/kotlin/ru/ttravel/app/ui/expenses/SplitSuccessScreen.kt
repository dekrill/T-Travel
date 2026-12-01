package ru.ttravel.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TPrimaryButton

/**
 * Экран 9: «Успешно» — экран подтверждения деления траты (безнал/наличные, поровну/по долям).
 * Соответствует макетам `142:2855`, `142:3121`, `142:3463`, `142:3468` в Figma.
 */
@Composable
fun SplitSuccessScreen(
    splitMode: SplitMode,
    origin: SplitSuccessOrigin,
    onReturnHomeClick: () -> Unit
) {
    val message = when (origin) {
        SplitSuccessOrigin.CARD_EXPENSE -> when (splitMode) {
            SplitMode.EQUAL -> "Покупка поделена поровну. Все отмеченные участники получат уведомление о переводе"
            SplitMode.BY_SHARES -> "Покупка поделена. Все отмеченные участники получат уведомление о переводе в соответствии с указанными суммами"
        }
        SplitSuccessOrigin.CASH_EXPENSE -> when (splitMode) {
            SplitMode.EQUAL -> "Покупка поделена поровну. Все отмеченные участники получат напоминание о долге, а действие сохранится в истории поездки"
            SplitMode.BY_SHARES -> "Покупка поделена. Все отмеченные участники получат напоминание о долге, а действие сохранится в истории поездки"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(58.dp))

        Text(
            text = "Успешно",
            fontSize = 32.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = message,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = TDarkGray
        )

        Spacer(modifier = Modifier.weight(1f))

        TPrimaryButton(
            text = "Вернуться на главную",
            onClick = onReturnHomeClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitSuccessCardEqualPreview() {
    TTravelTheme {
        SplitSuccessScreen(
            splitMode = SplitMode.EQUAL,
            origin = SplitSuccessOrigin.CARD_EXPENSE,
            onReturnHomeClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplitSuccessCashSharesPreview() {
    TTravelTheme {
        SplitSuccessScreen(
            splitMode = SplitMode.BY_SHARES,
            origin = SplitSuccessOrigin.CASH_EXPENSE,
            onReturnHomeClick = {}
        )
    }
}
