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
        TBackTopBar(onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Хорошей поездки",
                fontSize = 30.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Теперь вы официально считаетесь Т-путешественником! Приглашайте своих друзей, планируйте путешествие и делите расходы в одно нажатие!",
                fontSize = 17.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp,
                color = TDarkGray
            )

            Spacer(modifier = Modifier.height(22.dp))

            GuideInfoCard(title = "Как пользоваться?") {
                GuideItem(
                    title = "Скопировать ссылку",
                    subtitle = "Просто отправь ссылку своему другу и вы уже в пути."
                )
                Spacer(modifier = Modifier.height(14.dp))
                GuideItem(
                    title = "Показать QR-код",
                    subtitle = "Отсканируй QR-код камерой и отправляйся в незабываемое путешествие."
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            GuideInfoCard(title = "В чем плюсы?") {
                GuideItem(
                    title = "Дели счета в одно нажатие",
                    subtitle = "Выбери количество персон, между которыми нужно поделить счёт."
                )
                Spacer(modifier = Modifier.height(14.dp))
                GuideItem(
                    title = "Пользуйся готовыми планами",
                    subtitle = "Открой раздел «Поездки» и выбери план, который подойдёт каждому."
                )
                Spacer(modifier = Modifier.height(14.dp))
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
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )
            Spacer(modifier = Modifier.height(14.dp))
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
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = subtitle,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Normal,
            color = TSecondaryText
        )
    }
}
