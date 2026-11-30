package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import ru.ttravel.app.data.model.CardDto
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TYellow

@Composable
fun CreateTripScreen(
    repository: TTravelRepository,
    selectedCountry: CountryDto?,
    selectedPeriodDisplay: String,
    startDate: String,
    endDate: String,
    onBackClick: () -> Unit,
    onOpenCountryPicker: () -> Unit,
    onOpenDatesPicker: () -> Unit,
    onTripCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var title by remember { mutableStateOf("") }
    var budgetText by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    var availableFriends by remember { mutableStateOf<List<UserProfileDto>>(emptyList()) }
    val selectedFriendIds = remember { mutableStateListOf<String>() }

    var availableCards by remember { mutableStateOf<List<CardDto>>(emptyList()) }
    var selectedCardId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (repository.isBackendConfigured) {
            repository.fetchFriends().onSuccess { friends ->
                availableFriends = friends
            }
            repository.fetchCards().onSuccess { cards ->
                availableCards = cards
                if (cards.isNotEmpty()) {
                    selectedCardId = cards.first().id
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 100.dp)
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
                text = "Организуйте поездку",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Создайте группу для совместной поездки и забудьте о спорах и подсчётах – все общие траты под контролем.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Normal,
                color = TSecondaryText,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            StepHeader(
                stepNumber = "1. Назовите поездку",
                description = "Чтобы легко находить её среди других путешествий"
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormInputContainer {
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = TBlack
                    ),
                    cursorBrush = SolidColor(TBlack),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    decorationBox = { innerTextField ->
                        if (title.isEmpty()) {
                            Text(
                                text = "Введите название",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = Color(0xFF9E9E9E)
                            )
                        }
                        innerTextField()
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            StepHeader(
                stepNumber = "2. Выберите страну",
                description = "Подскажем актуальный курс и настроим нужную валюту"
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormPickerContainer(
                onClick = {
                    focusManager.clearFocus()
                    onOpenCountryPicker()
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectedCountry != null) {
                            Text(
                                text = getFlagEmojiForCode(selectedCountry.code),
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = selectedCountry?.name ?: "Выберите страну",
                            fontSize = 16.sp,
                            fontWeight = if (selectedCountry != null) FontWeight.Medium else FontWeight.Normal,
                            color = if (selectedCountry != null) TBlack else Color(0xFF9E9E9E)
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF8E8E93)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            StepHeader(
                stepNumber = "3. Укажите даты",
                description = "Автоматически соберём историю общих трат за время поездки"
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormPickerContainer(
                onClick = {
                    focusManager.clearFocus()
                    onOpenDatesPicker()
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedPeriodDisplay.isNotEmpty()) selectedPeriodDisplay else "Указать период",
                        fontSize = 16.sp,
                        fontWeight = if (selectedPeriodDisplay.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                        color = if (selectedPeriodDisplay.isNotEmpty()) TBlack else Color(0xFF9E9E9E)
                    )
                    Text(
                        text = "›",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF8E8E93)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            StepHeader(
                stepNumber = "4. Задайте бюджет",
                description = "Поможем следить за расходами, чтобы отпуск прошёл без сюрпризов"
            )
            Spacer(modifier = Modifier.height(12.dp))
            FormInputContainer {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = budgetText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            budgetText = digits
                        },
                        modifier = Modifier.weight(1f),
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = TBlack
                        ),
                        cursorBrush = SolidColor(TBlack),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        decorationBox = { innerTextField ->
                            if (budgetText.isEmpty()) {
                                Text(
                                    text = "Бюджет поездки (₽)",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Color(0xFF9E9E9E)
                                )
                            }
                            innerTextField()
                        }
                    )
                    if (budgetText.isNotEmpty()) {
                        Text(
                            text = " ₽",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TBlack
                        )
                    }
                }
            }

            if (availableFriends.isNotEmpty()) {
                Spacer(modifier = Modifier.height(24.dp))
                StepHeader(
                    stepNumber = "5. Пригласите друзей",
                    description = "Соберите компанию в одной группе и распределите роли"
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = TLightGray
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Мои друзья",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TBlack
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        availableFriends.forEach { friend ->
                            val isSelected = selectedFriendIds.contains(friend.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (isSelected) {
                                            selectedFriendIds.remove(friend.id)
                                        } else {
                                            selectedFriendIds.add(friend.id)
                                        }
                                    }
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE2E4E8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = friend.name.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = TBlack
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TBlack
                                    )
                                    Text(
                                        text = if (isSelected) "Включён в поездку" else "Нажмите, чтобы добавить",
                                        fontSize = 13.sp,
                                        color = if (isSelected) Color(0xFF2E7D32) else TSecondaryText
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) TBlack else Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Text(text = "✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Button(
                onClick = {
                    val finalTitle = title.trim()
                    if (finalTitle.isEmpty()) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Введите название поездки")
                        }
                        return@Button
                    }
                    val countryCode = selectedCountry?.code ?: "RU"
                    val budgetKopecks = budgetText.toLongOrNull()?.let { it * 100L } ?: 0L

                    isSubmitting = true
                    coroutineScope.launch {
                        val currentUid = repository.currentUserId() ?: ""
                        val newTrip = TripDto(
                            title = finalTitle,
                            countryCode = countryCode,
                            startDate = startDate,
                            endDate = endDate,
                            budgetKopecks = budgetKopecks,
                            status = "planned",
                            paymentCardId = selectedCardId,
                            createdBy = currentUid
                        )
                        val result = repository.createTrip(newTrip)
                        isSubmitting = false
                        result.onSuccess {
                            onTripCreated()
                        }.onFailure { err ->
                            snackbarHostState.showSnackbar(err.message ?: "Не удалось создать поездку")
                        }
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TYellow,
                    contentColor = TBlack,
                    disabledContainerColor = TYellow.copy(alpha = 0.5f)
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = TBlack,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Создать",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}

@Composable
private fun StepHeader(
    stepNumber: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stepNumber,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = TSecondaryText,
            lineHeight = 18.sp
        )
    }
}

@Composable
private fun FormInputContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(TLightGray)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}

@Composable
private fun FormPickerContainer(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(TLightGray)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}
