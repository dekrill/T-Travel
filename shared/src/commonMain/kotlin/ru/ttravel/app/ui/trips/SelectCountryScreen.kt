package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText

data class CountryDisplayItem(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val currencyCode: String = "RUB"
)

private val FallbackPopularCountries = listOf(
    CountryDisplayItem(code = "UZ", name = "Узбекистан", flagEmoji = "🇺🇿", currencyCode = "UZS"),
    CountryDisplayItem(code = "TJ", name = "Таджикистан", flagEmoji = "🇹🇯", currencyCode = "TJS"),
    CountryDisplayItem(code = "KG", name = "Кыргызстан", flagEmoji = "🇰🇬", currencyCode = "KGS"),
    CountryDisplayItem(code = "GE-AB", name = "Абхазия", flagEmoji = "🇬🇪", currencyCode = "RUB"),
    CountryDisplayItem(code = "BY", name = "Беларусь", flagEmoji = "🇧🇾", currencyCode = "BYN"),
    CountryDisplayItem(code = "CN", name = "Китай", flagEmoji = "🇨🇳", currencyCode = "CNY"),
    CountryDisplayItem(code = "KZ", name = "Казахстан", flagEmoji = "🇰🇿", currencyCode = "KZT"),
    CountryDisplayItem(code = "AZ", name = "Азербайджан", flagEmoji = "🇦🇿", currencyCode = "AZN"),
    CountryDisplayItem(code = "GE", name = "Грузия", flagEmoji = "🇬🇪", currencyCode = "GEL"),
    CountryDisplayItem(code = "AM", name = "Армения", flagEmoji = "🇦🇲", currencyCode = "AMD"),
    CountryDisplayItem(code = "TH", name = "Таиланд", flagEmoji = "🇹🇭", currencyCode = "THB"),
    CountryDisplayItem(code = "JP", name = "Япония", flagEmoji = "🇯🇵", currencyCode = "JPY"),
    CountryDisplayItem(code = "TR", name = "Турция", flagEmoji = "🇹🇷", currencyCode = "TRY"),
    CountryDisplayItem(code = "AE", name = "ОАЭ", flagEmoji = "🇦🇪", currencyCode = "AED"),
    CountryDisplayItem(code = "RU", name = "Россия", flagEmoji = "🇷🇺", currencyCode = "RUB")
)

private val ForYouCountries = listOf(
    CountryDisplayItem(code = "AM", name = "Армения", flagEmoji = "🇦🇲", currencyCode = "AMD")
)

fun getFlagEmojiForCode(code: String): String {
    return when (code.uppercase()) {
        "UZ" -> "🇺🇿"
        "TJ" -> "🇹🇯"
        "KG" -> "🇰🇬"
        "BY" -> "🇧🇾"
        "CN" -> "🇨🇳"
        "KZ" -> "🇰🇿"
        "AZ" -> "🇦🇿"
        "GE" -> "🇬🇪"
        "AM" -> "🇦🇲"
        "TH" -> "🇹🇭"
        "JP" -> "🇯🇵"
        "TR" -> "🇹🇷"
        "AE" -> "🇦🇪"
        "RU" -> "🇷🇺"
        else -> "🌍"
    }
}

@Composable
fun SelectCountryScreen(
    repository: TTravelRepository,
    onBackClick: () -> Unit,
    onCountrySelected: (CountryDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var popularCountries by remember { mutableStateOf(FallbackPopularCountries) }

    LaunchedEffect(Unit) {
        if (repository.isBackendConfigured) {
            repository.fetchCountries().onSuccess { fetched ->
                if (fetched.isNotEmpty()) {
                    popularCountries = fetched.map { dto ->
                        CountryDisplayItem(
                            code = dto.code,
                            name = dto.name,
                            flagEmoji = getFlagEmojiForCode(dto.code),
                            currencyCode = dto.currencyCode
                        )
                    }
                }
            }
        }
    }

    val filteredForYou = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            ForYouCountries
        } else {
            ForYouCountries.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    val filteredPopular = remember(popularCountries, searchQuery) {
        if (searchQuery.isBlank()) {
            popularCountries
        } else {
            popularCountries.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable { onBackClick() },
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = "←",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8A3FFC)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Выберите страну",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(TLightGray)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "🔍",
                    fontSize = 14.sp,
                    color = TSecondaryText
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontSize = 15.sp,
                        color = TBlack,
                        fontWeight = FontWeight.Normal
                    ),
                    singleLine = true,
                    cursorBrush = SolidColor(TBlack),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Поиск",
                                fontSize = 15.sp,
                                color = TSecondaryText
                            )
                        }
                        innerTextField()
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (filteredForYou.isNotEmpty() && searchQuery.isBlank()) {
                item {
                    Text(
                        text = "Для вас",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                items(filteredForYou.size) { index ->
                    val item = filteredForYou[index]
                    CountryRow(
                        item = item,
                        onClick = {
                            onCountrySelected(
                                CountryDto(
                                    code = item.code,
                                    name = item.name,
                                    currencyCode = item.currencyCode
                                )
                            )
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            if (filteredPopular.isNotEmpty()) {
                item {
                    Text(
                        text = "Популярные направления",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                items(filteredPopular.size) { index ->
                    val item = filteredPopular[index]
                    CountryRow(
                        item = item,
                        onClick = {
                            onCountrySelected(
                                CountryDto(
                                    code = item.code,
                                    name = item.name,
                                    currencyCode = item.currencyCode
                                )
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CountryRow(
    item: CountryDisplayItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.flagEmoji,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack
            )
        }
        Text(
            text = "›",
            fontSize = 22.sp,
            fontWeight = FontWeight.Light,
            color = TSecondaryText
        )
    }
}
