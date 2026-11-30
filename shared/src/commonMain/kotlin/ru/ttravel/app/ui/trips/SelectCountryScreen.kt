package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.ui.components.TSearchField

fun getFlagEmojiForCode(code: String): String = countryCodeToFlagEmoji(code)

@Composable
fun SelectCountryScreen(
    repository: TTravelRepository,
    onBackClick: () -> Unit,
    onCountrySelected: (CountryDto) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var searchQuery by remember { mutableStateOf("") }
    var isSearchFocused by remember { mutableStateOf(false) }
    var remoteByCode by remember { mutableStateOf<Map<String, CountryDto>>(emptyMap()) }

    LaunchedEffect(Unit) {
        if (repository.isBackendConfigured) {
            repository.fetchCountries().onSuccess { fetched ->
                remoteByCode = fetched.associateBy { it.code.uppercase() }
            }
        }
    }

    val allCountries = remember(remoteByCode) {
        val merged = AllWorldCountries.map { base ->
            val remote = remoteByCode[base.code.uppercase()]
            if (remote != null) {
                base.copy(
                    name = remote.name,
                    currencyCode = remote.currencyCode
                )
            } else {
                base
            }
        }
        val knownCodes = merged.map { it.code.uppercase() }.toSet()
        val extraRemote = remoteByCode.values
            .filter { it.code.uppercase() !in knownCodes }
            .map { dto ->
                CountryDisplayItem(
                    code = dto.code,
                    name = dto.name,
                    flagEmoji = countryCodeToFlagEmoji(dto.code),
                    currencyCode = dto.currencyCode
                )
            }
        (merged + extraRemote).sortedBy { it.name }
    }

    val countriesByCode = remember(allCountries) {
        allCountries.associateBy { it.code.uppercase() }
    }

    val forYouCountries = remember(countriesByCode) {
        listOfNotNull(countriesByCode["AM"])
    }

    val popularCountries = remember(countriesByCode) {
        PopularCountryCodes.mapNotNull { countriesByCode[it] }
    }

    val isSearchActive = isSearchFocused || searchQuery.isNotBlank()

    val searchResults = remember(allCountries, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            allCountries
        } else {
            allCountries.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.code.equals(q, ignoreCase = true) ||
                    it.currencyCode.contains(q, ignoreCase = true)
            }
        }
    }

    fun selectCountry(item: CountryDisplayItem) {
        focusManager.clearFocus()
        keyboardController?.hide()
        val remote = remoteByCode[item.code.uppercase()]
        onCountrySelected(
            remote ?: CountryDto(
                code = item.code,
                name = item.name,
                currencyCode = item.currencyCode
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable {
                    if (isSearchActive) {
                        searchQuery = ""
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    } else {
                        onBackClick()
                    }
                },
            verticalAlignment = Alignment.CenterVertically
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

        TSearchField(
            query = searchQuery,
            onQueryChange = { searchQuery = it },
            placeholder = "Поиск страны",
            onFocusChanged = { focused -> isSearchFocused = focused }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            if (isSearchActive) {
                if (searchResults.isEmpty()) {
                    item(key = "empty_search") {
                        Text(
                            text = "Страна не найдена",
                            fontSize = 15.sp,
                            color = TSecondaryText,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(searchResults, key = { "search_${it.code}" }) { item ->
                        CountryRow(item = item, onClick = { selectCountry(item) })
                    }
                }
            } else {
                if (forYouCountries.isNotEmpty()) {
                    item(key = "header_for_you") {
                        Text(
                            text = "Для вас",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TBlack,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                    items(forYouCountries, key = { "foryou_${it.code}" }) { item ->
                        CountryRow(item = item, onClick = { selectCountry(item) })
                    }
                    item(key = "spacer_for_you") {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                item(key = "header_popular") {
                    Text(
                        text = "Популярные направления",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }
                items(popularCountries, key = { "pop_${it.code}" }) { item ->
                    CountryRow(item = item, onClick = { selectCountry(item) })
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
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.flagEmoji,
                fontSize = 28.sp
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = TBlack
                )
                Text(
                    text = item.currencyCode,
                    fontSize = 12.sp,
                    color = TSecondaryText
                )
            }
        }
        Text(
            text = "›",
            fontSize = 22.sp,
            fontWeight = FontWeight.Light,
            color = TSecondaryText
        )
    }
}
