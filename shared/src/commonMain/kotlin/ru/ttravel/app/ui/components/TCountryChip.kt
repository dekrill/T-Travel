package ru.ttravel.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TYellow

/**
 * Описание страны для выбора направления, локализованного приветствия и шляпы.
 */
data class CountryInfo(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val greeting: String,
    val hat: CountryHat = CountryHat.NONE
)

val PopularCountries = listOf(
    CountryInfo("RU", "Россия", "🇷🇺", "Добрый день", CountryHat.RUSSIA),
    CountryInfo("TH", "Таиланд", "🇹🇭", "Саватди", CountryHat.THAILAND),
    CountryInfo("TR", "Турция", "🇹🇷", "Мерхаба", CountryHat.NONE),
    CountryInfo("VN", "Вьетнам", "🇻🇳", "Син чао", CountryHat.VIETNAM),
    CountryInfo("AM", "Армения", "🇦🇲", "Барев", CountryHat.NONE),
    CountryInfo("CN", "Китай", "🇨🇳", "Нихао", CountryHat.CHINA),
    CountryInfo("JP", "Япония", "🇯🇵", "Коннитива", CountryHat.JAPAN),
    CountryInfo("FR", "Франция", "🇫🇷", "Бонжур", CountryHat.FRANCE),
    CountryInfo("MX", "Мексика", "🇲🇽", "Ола", CountryHat.MEXICO),
    CountryInfo("GB", "Англия", "🇬🇧", "Гуд морнинг", CountryHat.ENGLAND)
)

/**
 * Компактный чипс страны (для фильтров, быстрых тегов и выбранных направлений).
 */
@Composable
fun TCountryChip(
    country: CountryInfo,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) TYellow else TLightGray

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = country.flagEmoji,
            fontSize = 15.sp
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = country.name,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = TBlack
        )
    }
}

/**
 * Строка выбора страны в списке популярных направлений.
 */
@Composable
fun TCountryRow(
    country: CountryInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = country.flagEmoji,
            fontSize = 22.sp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = country.name,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal,
            color = TBlack,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "›",
            fontSize = 22.sp,
            color = TSecondaryText
        )
    }
}
