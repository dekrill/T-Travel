package ru.ttravel.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton

/**
 * 3-й экран онбординга «Хорошей поездки» (iPhone 14 & 15 Pro - 4).
 */
@Composable
fun OnboardingGuideScreen(
    onBackClick: () -> Unit,
    onFinishClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Шапка закреплена: при прокрутке карточек она остаётся на месте
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Хорошей поездки",
            fontSize = 30.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = TBlack,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Теперь вы официально считаетесь Т-путешественником! Приглашайте своих друзей, планируйте путешествие и делите расходы в одно нажатие!",
            fontSize = 17.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp,
            color = TDarkGray,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Скроллятся только карточки — шапка выше остаётся закреплённой
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            GuideInfoCard(title = "Как пользоваться?") {
                GuideItem(
                    title = "Скопировать ссылку",
                    subtitle = "Отправьте её в любой мессенджер, чтобы быстро добавить человека в друзья."
                )
                Spacer(modifier = Modifier.height(18.dp))
                GuideItem(
                    title = "Показать QR-код",
                    subtitle = "Удобно при встрече: просто дайте отсканировать код с экрана."
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GuideInfoCard(title = "В чем плюсы?") {
                GuideItem(
                    title = "Дели счета",
                    subtitle = "Выберите участников поездки и разделите общую сумму в пару кликов — поровну или по долям."
                )
                Spacer(modifier = Modifier.height(18.dp))
                GuideItem(
                    title = "Управляй тратами",
                    subtitle = "Следите за общим бюджетом поездки и контролируйте расходы каждого участника в реальном времени."
                )
                Spacer(modifier = Modifier.height(18.dp))
                GuideItem(
                    title = "Создавай свои поездки",
                    subtitle = "Собери поездку за минуту, пригласи друзей и получай шляпы стран."
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))

        OnboardingDots(totalDots = 3, selectedIndex = 2)

        Spacer(modifier = Modifier.height(16.dp))

        TPrimaryButton(
            text = "В путешествие",
            onClick = onFinishClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun GuideInfoCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        shape = RoundedCornerShape(20.dp),
        color = TWhite,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )
            Spacer(modifier = Modifier.height(18.dp))
            content()
        }
    }
}

@Composable
private fun GuideItem(
    title: String,
    subtitle: String
) {
    Column {
        Text(
            text = title,
            fontSize = 16.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Normal,
            color = TSecondaryText
        )
    }
}
