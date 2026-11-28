package ru.ttravel.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TSurfaceBg
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow

/**
 * Демо-экран со всеми общими UI-компонентами (Issue #8) для визуальной проверки.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UiKitShowcaseScreen(
    onBackClick: () -> Unit = {}
) {
    var tripName by remember { mutableStateOf("Поездка в Тайланд") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf(PopularCountries[1]) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TSurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        TBackTopBar(
            onBackClick = onBackClick,
            title = "UI Kit · Т-Путешествия"
        )

        Spacer(modifier = Modifier.height(12.dp))

        SectionCard(title = "Кнопки") {
            TPrimaryButton(text = "Собрать поездку", onClick = {})
            Spacer(modifier = Modifier.height(10.dp))
            TSecondaryButton(text = "Скопировать ссылку", onClick = {})
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TDangerSoftButton(text = "Оспорить", onClick = {})
                TIconButtonBox(onClick = {}, containerColor = TYellow) {
                    Text(text = "QR", fontWeight = FontWeight.Bold, color = TBlack)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionCard(title = "Поля ввода и поиск") {
            TTextField(
                value = tripName,
                onValueChange = { tripName = it },
                placeholder = "Введите название",
                label = "Название приключения"
            )
            Spacer(modifier = Modifier.height(10.dp))
            TSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Поиск страны"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionCard(title = "Аватары, роли и шляпы стран") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TAvatar(
                    name = "Кирилл",
                    role = TripRole.ORGANIZER,
                    hat = CountryHat.CHINA,
                    isSelected = true,
                    showNameAndRole = true
                )
                TAvatar(
                    name = "Полина",
                    role = TripRole.TRANSLATOR,
                    hat = CountryHat.THAILAND,
                    showNameAndRole = true
                )
                TAvatar(
                    name = "Ева",
                    role = TripRole.GUIDE,
                    hat = CountryHat.JAPAN,
                    showNameAndRole = true
                )
                TAvatar(
                    name = "Евгений",
                    role = TripRole.PHOTOGRAPHER,
                    hat = CountryHat.FRANCE,
                    showNameAndRole = true
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TRoleBadge(role = TripRole.ORGANIZER)
                TRoleBadge(role = TripRole.GUIDE)
                TRoleBadge(role = TripRole.TRANSLATOR)
                TRoleBadge(role = TripRole.TREASURER)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionCard(title = "Чипсы стран и прогресс бюджета") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PopularCountries.take(6).forEach { country ->
                    TCountryChip(
                        country = country,
                        selected = country.code == selectedCountry.code,
                        onClick = { selectedCountry = country }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            TBudgetProgressBar(spentAmount = 42_500, totalBudget = 150_000)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(TWhite)
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun UiKitShowcasePreview() {
    TTravelTheme {
        UiKitShowcaseScreen()
    }
}
