package ru.ttravel.app.ui.cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_blue_check
import ttravel.shared.generated.resources.travel_card_gold
import ttravel.shared.generated.resources.travel_card_leather
import ttravel.shared.generated.resources.travel_card_silver

enum class TravelCardDesign(val title: String, val drawableRes: DrawableResource) {
    METAL("Металл", Res.drawable.travel_card_silver),
    GOLD("Золото", Res.drawable.travel_card_gold),
    LEATHER("Кожа", Res.drawable.travel_card_leather)
}

private val FigmaTitleColor = Color(0xFF303030)
private val FigmaSubtitleColor = Color(0xFF929498)
private val FigmaRadioGray = Color(0xFFD9D9D9)

/**
 * Экран 1 оформления (iPhone 14 & 15 Pro - 26): «Для кого вы хотите выпустить карту Т-путешествия?».
 * Радиокнопки изначально не нажаты; нажимаются обе, но кнопка «Продолжить» активна только для «Для себя».
 */
@Composable
fun TravelCardRecipientScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Для кого вы хотите\nвыпустить карту Т-\nпутешествия?",
            fontSize = 30.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = FigmaTitleColor
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OptionRadioCard(
                title = "Для себя",
                subtitle = "Например, для покупок в интернете – чтобы не переживать о безопасности",
                isSelected = selectedIndex == 0,
                onClick = { selectedIndex = 0 }
            )

            OptionRadioCard(
                title = "Для другого человека",
                subtitle = "Сможет тратить деньги с вашего счета, а вы – получать уведомления о тратах",
                isSelected = selectedIndex == 1,
                onClick = { selectedIndex = 1 }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        CreationContinueButton(
            enabled = selectedIndex == 0,
            onClick = {
                if (selectedIndex == 0) onContinueClick()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Экран 2 оформления (iPhone 14 & 15 Pro - 41): «Выберите тип карты».
 * Радиокнопки изначально не нажаты; нажимаются все, но кнопка «Продолжить» активна только для «Виртуальная».
 */
@Composable
fun TravelCardTypeScreen(
    onBackClick: () -> Unit,
    onContinueClick: () -> Unit
) {
    var selectedIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Выберите тип\nкарты",
            fontSize = 30.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = FigmaTitleColor
        )

        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OptionRadioCard(
                title = "Виртуальная",
                subtitle = "Можно платить онлайн и добавить в T-pay. Не нужна доставка",
                isSelected = selectedIndex == 0,
                onClick = { selectedIndex = 0 }
            )

            OptionRadioCard(
                title = "Пластиковая",
                subtitle = "Чтобы платить где угодно",
                isSelected = selectedIndex == 1,
                onClick = { selectedIndex = 1 }
            )

            OptionRadioCard(
                title = "Стикеры T-pay",
                subtitle = "Наклейте на телефон и пользуйтесь в самые неожиданные моменты",
                isSelected = selectedIndex == 2,
                onClick = { selectedIndex = 2 }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        CreationContinueButton(
            enabled = selectedIndex == 0,
            onClick = {
                if (selectedIndex == 0) onContinueClick()
            }
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Экран 3 оформления (iPhone 14 & 15 Pro - 42): «Выберите дизайн».
 * Картинки карт обрезаны снизу по границе белой карточки, как в макете Figma.
 */
@Composable
fun TravelCardDesignScreen(
    initialDesign: TravelCardDesign = TravelCardDesign.METAL,
    onBackClick: () -> Unit,
    onContinueClick: (TravelCardDesign) -> Unit
) {
    var selectedDesign by remember(initialDesign) { mutableStateOf(initialDesign) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Выберите дизайн",
            fontSize = 30.sp,
            lineHeight = 33.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = FigmaTitleColor
        )

        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TravelCardDesign.entries.forEach { design ->
                DesignOptionCard(
                    design = design,
                    isSelected = design == selectedDesign,
                    onClick = { selectedDesign = design }
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        TPrimaryButton(
            text = "Продолжить",
            onClick = { onContinueClick(selectedDesign) },
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

/**
 * Экран 4 оформления (iPhone 14 & 15 Pro - 43): «Виртуальная карта *1345 выпущена».
 */
@Composable
fun TravelCardIssuedScreen(
    selectedDesign: TravelCardDesign = TravelCardDesign.METAL,
    cardLast4: String = "1345",
    onAddToTPayClick: () -> Unit,
    onAddLaterClick: () -> Unit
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
        Spacer(modifier = Modifier.weight(1f))

        IssuedCardIllustration(selectedDesign = selectedDesign)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Виртуальная карта *$cardLast4\nвыпущена",
            fontSize = 24.sp,
            lineHeight = 29.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = FigmaTitleColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Добавьте ее в T-pay, чтобы\nоплачивать покупки телефоном",
            fontSize = 16.sp,
            lineHeight = 21.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp,
            color = FigmaSubtitleColor,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(1.25f))

        TPrimaryButton(
            text = "Добавить в T-pay",
            onClick = onAddToTPayClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Добавить позже",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = FigmaSubtitleColor,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onAddLaterClick)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun CreationContinueButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = TYellow,
            contentColor = TBlack,
            disabledContainerColor = Color(0xFFD8D8DC),
            disabledContentColor = TBlack
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        Text(
            text = "Продолжить",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun OptionRadioCard(
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 18.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = FigmaTitleColor
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subtitle,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Normal,
                        color = FigmaSubtitleColor
                    )
                }

                Spacer(modifier = Modifier.size(14.dp))

                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .then(
                            if (isSelected) {
                                Modifier.background(FigmaRadioGray)
                            } else {
                                Modifier.border(
                                    width = 1.5.dp,
                                    color = FigmaRadioGray,
                                    shape = CircleShape
                                )
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun DesignOptionCard(
    design: TravelCardDesign,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderModifier = if (isSelected) {
        Modifier.border(2.dp, TYellow, RoundedCornerShape(20.dp))
    } else {
        Modifier
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .then(borderModifier),
        shape = RoundedCornerShape(20.dp),
        color = TWhite,
        shadowElevation = 6.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .clipToBounds()
                .padding(top = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = design.title,
                fontSize = 18.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Bold,
                color = FigmaTitleColor
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Контейнер обрезает нижние ~38% карты ровно по краю белой карточки
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 44.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                    .clipToBounds()
            ) {
                Image(
                    painter = painterResource(design.drawableRes),
                    contentDescription = design.title,
                    contentScale = ContentScale.FillWidth,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(166.dp)
                )
            }
        }
    }
}

@Composable
private fun IssuedCardIllustration(selectedDesign: TravelCardDesign) {
    Box(
        modifier = Modifier.size(172.dp),
        contentAlignment = Alignment.Center
    ) {
        // Серый круг на фоне
        Box(
            modifier = Modifier
                .size(156.dp)
                .clip(CircleShape)
                .background(Color(0xFFF2F3F5))
        )

        // Выбранная пользователем карта (Металл / Золото / Кожа)
        Image(
            painter = painterResource(selectedDesign.drawableRes),
            contentDescription = selectedDesign.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width = 132.dp, height = 84.dp)
                .offset(x = (-6).dp)
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(10.dp))
                .clip(RoundedCornerShape(10.dp))
        )

        // Синяя галочка справа поверх карты
        Image(
            painter = painterResource(Res.drawable.ic_blue_check),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(52.dp)
                .align(Alignment.CenterEnd)
                .offset(x = (-4).dp, y = 10.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelCardRecipientPreview() {
    TTravelTheme {
        TravelCardRecipientScreen(onBackClick = {}, onContinueClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelCardTypePreview() {
    TTravelTheme {
        TravelCardTypeScreen(onBackClick = {}, onContinueClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelCardDesignPreview() {
    TTravelTheme {
        TravelCardDesignScreen(onBackClick = {}, onContinueClick = {})
    }
}

@Preview(showBackground = true)
@Composable
private fun TravelCardIssuedPreview() {
    TTravelTheme {
        TravelCardIssuedScreen(onAddToTPayClick = {}, onAddLaterClick = {})
    }
}
