package ru.ttravel.app.ui.cards

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TPurple
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.formatRubles
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_t_shield
import ttravel.shared.generated.resources.ic_tab_payments
import ttravel.shared.generated.resources.ic_tab_trips

/**
 * Экран выбора карты для путешествия (два состояния: есть карты Т-Банка / пусто)
 * с фиксированной верхней шапкой и скроллом карточек.
 */
@Composable
fun SelectTravelCardScreen(
    cards: List<CardDto>,
    initialSelectedCardId: String? = null,
    onBackClick: () -> Unit,
    onConfirmCardClick: (CardDto) -> Unit,
    onCreateTravelCardClick: () -> Unit,
    onHomeTabClick: () -> Unit = onBackClick,
    onTripsTabClick: () -> Unit = {},
    onPaymentsTabClick: () -> Unit = {}
) {
    var selectedCardId by remember(initialSelectedCardId, cards) {
        mutableStateOf(initialSelectedCardId)
    }
    val selectedCard = cards.firstOrNull { (it.id ?: it.last4) == selectedCardId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
    ) {
        // Зафиксированный верхний блок с заголовком и описанием
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(TWhite)
                .padding(horizontal = 20.dp)
        ) {
            TBackTopBar(onBackClick = onBackClick)

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Карта для\nпутешествия",
                fontSize = 30.sp,
                lineHeight = 33.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
                color = TBlack
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Выберите карту, которой будете оплачивать покупки во время путешествия и делить счет в один клик.",
                fontSize = 16.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp,
                color = TDarkGray
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Прокручиваемая область с карточками
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Карточка 1: «Карты Т-банка»
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                shape = RoundedCornerShape(22.dp),
                color = TWhite,
                shadowElevation = 6.dp,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Карты Т-банка",
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )

                    if (cards.isEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Странно, но ... тут пусто",
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            color = TSecondaryText
                        )
                    } else {
                        Spacer(modifier = Modifier.height(16.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            cards.forEach { card ->
                                val cardKey = card.id ?: card.last4
                                val isSelected = cardKey == selectedCardId
                                BankCardRow(
                                    card = card,
                                    isSelected = isSelected,
                                    onClick = { selectedCardId = cardKey }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        ConfirmCardButton(
                            enabled = selectedCard != null,
                            onClick = {
                                if (selectedCard != null) {
                                    onConfirmCardClick(selectedCard)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Карточка 2: «Карта Т-путешествия»
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                shape = RoundedCornerShape(22.dp),
                color = TWhite,
                shadowElevation = 6.dp,
                tonalElevation = 0.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Карта Т-путешествия",
                        fontSize = 20.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "За границу – с выгодой! Получайте повышенный кэшбэк за рестораны, метро и такси. Оформите карту Т-Путешествия.",
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = TSecondaryText
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    TPrimaryButton(
                        text = "Перейти к оформлению!",
                        onClick = onCreateTravelCardClick,
                        height = 54.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Нижняя панель навигации
        CardsBottomNavigationBar(
            selectedTab = 0,
            onHomeTabClick = onHomeTabClick,
            onTripsTabClick = onTripsTabClick,
            onPaymentsTabClick = onPaymentsTabClick
        )
    }
}

@Composable
private fun BankCardRow(
    card: CardDto,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CardMiniArtwork(
            cardStyle = card.cardStyle,
            last4 = card.last4
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatKopecks(card.balanceKopecks),
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "${card.title} • ${card.last4}",
                fontSize = 14.sp,
                lineHeight = 18.sp,
                color = TSecondaryText
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Радио-индикатор как в макете
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .then(
                    if (isSelected) {
                        Modifier.background(Color(0xFFD6D6DB))
                    } else {
                        Modifier.border(
                            width = 1.5.dp,
                            color = Color(0xFFDCDCE0),
                            shape = CircleShape
                        )
                    }
                )
        )
    }
}

@Composable
private fun ConfirmCardButton(
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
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
            text = "Готово",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CardMiniArtwork(
    cardStyle: String,
    last4: String
) {
    when (cardStyle.lowercase()) {
        "black" -> {
            Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 38.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF141416))
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFFFFDD2D),
                        radius = 4.dp.toPx(),
                        center = Offset(size.width * 0.65f, size.height * 0.25f)
                    )
                    drawCircle(
                        color = Color(0xFF34C759),
                        radius = 3.dp.toPx(),
                        center = Offset(size.width * 0.85f, size.height * 0.55f)
                    )
                    drawCircle(
                        color = Color(0xFFA44FFE),
                        radius = 3.dp.toPx(),
                        center = Offset(size.width * 0.52f, size.height * 0.65f)
                    )
                }
                Text(
                    text = last4,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TWhite,
                    modifier = Modifier.align(Alignment.BottomStart)
                )
                Text(
                    text = "МИР",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = TWhite,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }

        "debit", "red" -> {
            Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 38.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFE01E5A), Color(0xFF9E113B))
                        )
                    )
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFFFFDD2D).copy(alpha = 0.85f),
                        radius = 5.dp.toPx(),
                        center = Offset(size.width * 0.82f, size.height * 0.72f)
                    )
                }
            }
        }

        else -> {
            Box(
                modifier = Modifier
                    .size(width = 58.dp, height = 38.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFFFAFAFC))
                    .border(1.dp, Color(0xFFE6E6EA), RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.dp, vertical = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4B83F2))
                        .align(Alignment.TopStart)
                )
                Text(
                    text = "МИР",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack,
                    modifier = Modifier.align(Alignment.BottomEnd)
                )
            }
        }
    }
}

@Composable
private fun CardsBottomNavigationBar(
    selectedTab: Int,
    onHomeTabClick: () -> Unit,
    onTripsTabClick: () -> Unit,
    onPaymentsTabClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = TWhite,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CardsBottomTabItem(
                label = "Главная",
                iconRes = Res.drawable.ic_t_shield,
                selected = selectedTab == 0,
                isBrandLogo = true,
                onClick = onHomeTabClick
            )
            CardsBottomTabItem(
                label = "Поездки",
                iconRes = Res.drawable.ic_tab_trips,
                selected = selectedTab == 1,
                onClick = onTripsTabClick
            )
            CardsBottomTabItem(
                label = "Платежи",
                iconRes = Res.drawable.ic_tab_payments,
                selected = selectedTab == 2,
                onClick = onPaymentsTabClick
            )
        }
    }
}

@Composable
private fun CardsBottomTabItem(
    label: String,
    iconRes: DrawableResource,
    selected: Boolean,
    isBrandLogo: Boolean = false,
    onClick: () -> Unit
) {
    val color = if (selected) TPurple else TSecondaryText
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isBrandLogo) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                colorFilter = if (selected) null else ColorFilter.tint(TSecondaryText),
                modifier = Modifier.size(22.dp)
            )
        } else {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = color
        )
    }
}

/**
 * Форматирует сумму в копейках (`Long`) без Float/Double: `0 ₽` или `120,36 ₽`.
 */
fun formatKopecks(kopecks: Long): String {
    val isNegative = kopecks < 0L
    val absKopecks = kotlin.math.abs(kopecks)
    val rubles = absKopecks / 100L
    val cents = absKopecks % 100L
    val formattedRubles = formatRubles(rubles)
    val sign = if (isNegative) "-" else ""
    return if (cents == 0L) {
        "$sign$formattedRubles ₽"
    } else {
        val centsStr = if (cents < 10L) "0$cents" else "$cents"
        "$sign$formattedRubles,$centsStr ₽"
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectTravelCardWithCardsPreview() {
    TTravelTheme {
        SelectTravelCardScreen(
            cards = listOf(
                CardDto(
                    id = "1",
                    userId = "u1",
                    title = "Black",
                    last4 = "2846",
                    cardStyle = "black",
                    balanceKopecks = 0L
                ),
                CardDto(
                    id = "2",
                    userId = "u1",
                    title = "Дебетовая карта",
                    last4 = "2373",
                    cardStyle = "debit",
                    balanceKopecks = 12036L
                ),
                CardDto(
                    id = "3",
                    userId = "u1",
                    title = "Деньги",
                    last4 = "9701",
                    cardStyle = "money",
                    balanceKopecks = 12036L
                )
            ),
            onBackClick = {},
            onConfirmCardClick = {},
            onCreateTravelCardClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SelectTravelCardEmptyPreview() {
    TTravelTheme {
        SelectTravelCardScreen(
            cards = emptyList(),
            onBackClick = {},
            onConfirmCardClick = {},
            onCreateTravelCardClick = {}
        )
    }
}
