package ru.ttravel.app.ui.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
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
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TYellow

@Composable
fun CreateTripScreen(
    repository: TTravelRepository,
    title: String,
    onTitleChange: (String) -> Unit,
    budgetText: String,
    onBudgetChange: (String) -> Unit,
    selectedCountry: CountryDto?,
    selectedPeriodDisplay: String,
    startDate: String,
    endDate: String,
    onBackClick: () -> Unit,
    onOpenCountryPicker: () -> Unit,
    onOpenDatesPicker: () -> Unit,
    onScanQrClick: () -> Unit = {},
    onTripCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    val titleFocusRequester = remember { FocusRequester() }
    val budgetFocusRequester = remember { FocusRequester() }

    var isSubmitting by remember { mutableStateOf(false) }
    var validationAttempted by remember { mutableStateOf(false) }

    var availableFriends by remember { mutableStateOf<List<UserProfileDto>>(emptyList()) }
    val selectedFriendIds = remember { mutableStateListOf<String>() }

    var availableCards by remember { mutableStateOf<List<CardDto>>(emptyList()) }
    var selectedCardId by remember { mutableStateOf<String?>(null) }

    val isTitleValid = title.trim().isNotEmpty()
    val isCountryValid = selectedCountry != null
    val isDatesValid = startDate.isNotBlank() && endDate.isNotBlank() && selectedPeriodDisplay.isNotBlank()
    val parsedBudgetRub = budgetText.toLongOrNull() ?: 0L
    val isBudgetValid = parsedBudgetRub > 0L
    val isFormValid = isTitleValid && isCountryValid && isDatesValid && isBudgetValid

    val missingFieldsText = remember(isTitleValid, isCountryValid, isDatesValid, isBudgetValid) {
        buildList {
            if (!isTitleValid) add("название")
            if (!isCountryValid) add("страну")
            if (!isDatesValid) add("даты")
            if (!isBudgetValid) add("бюджет")
        }.joinToString(", ")
    }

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
            .imePadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Закреплённая шапка: при прокрутке формы остаётся на месте
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 28.dp)
                        .clip(CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.CenterStart
                ) {
                    ru.ttravel.app.ui.components.TBackArrowIcon()
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Организуйте поездку",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = TBlack,
                    lineHeight = 36.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Создайте группу для совместной поездки и забудьте о спорах и подсчётах – все общие траты под контролем.",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal,
                    color = TBlack,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Прокручивается только форма — шапка выше закреплена
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 88.dp)
            ) {
                StepHeader(
                    stepNumber = "1. Назовите поездку",
                    description = "Чтобы легко находить её среди других путешествий"
                )
                Spacer(modifier = Modifier.height(16.dp))
                FormInputContainer(
                    isError = validationAttempted && !isTitleValid,
                    onClick = {
                        titleFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = title,
                            onValueChange = { next -> onTitleChange(next.take(MAX_TRIP_TITLE_LENGTH)) },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(titleFocusRequester),
                            textStyle = TextStyle(
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium,
                                color = TBlack
                            ),
                            cursorBrush = SolidColor(TBlack),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = {
                                    budgetFocusRequester.requestFocus()
                                    keyboardController?.show()
                                }
                            ),
                            decorationBox = { innerTextField ->
                                if (title.isEmpty()) {
                                    Text(
                                        text = "Введите название",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = TSecondaryText
                                    )
                                }
                                innerTextField()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${title.length}/$MAX_TRIP_TITLE_LENGTH",
                            fontSize = 12.sp,
                            color = TSecondaryText
                        )
                    }
                }
                if (validationAttempted && !isTitleValid) {
                    FieldErrorText("Введите название поездки")
                }

                Spacer(modifier = Modifier.height(20.dp))

                StepHeader(
                    stepNumber = "2. Выберите страну",
                    description = "Подскажем актуальный курс и настроим нужную валюту"
                )
                Spacer(modifier = Modifier.height(16.dp))
                FormPickerContainer(
                    isError = validationAttempted && !isCountryValid,
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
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
                                fontSize = 17.sp,
                                fontWeight = if (selectedCountry != null) FontWeight.Medium else FontWeight.Normal,
                                color = if (selectedCountry != null) TBlack else TSecondaryText
                            )
                        }
                        Text(
                            text = "›",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            color = TSecondaryText
                        )
                    }
                }
                if (validationAttempted && !isCountryValid) {
                    FieldErrorText("Выберите страну из списка")
                }

                Spacer(modifier = Modifier.height(20.dp))

                StepHeader(
                    stepNumber = "3. Укажите даты",
                    description = "Автоматически соберём историю общих трат за время поездки"
                )
                Spacer(modifier = Modifier.height(16.dp))
                FormPickerContainer(
                    isError = validationAttempted && !isDatesValid,
                    onClick = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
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
                            fontSize = 17.sp,
                            fontWeight = if (selectedPeriodDisplay.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                            color = if (selectedPeriodDisplay.isNotEmpty()) TBlack else TSecondaryText
                        )
                        Text(
                            text = "›",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            color = TSecondaryText
                        )
                    }
                }
                if (validationAttempted && !isDatesValid) {
                    FieldErrorText("Укажите даты начала и окончания поездки")
                }

                Spacer(modifier = Modifier.height(20.dp))

                StepHeader(
                    stepNumber = "4. Задайте бюджет",
                    description = "Поможем следить за расходами, чтобы отпуск прошёл без сюрпризов"
                )
                Spacer(modifier = Modifier.height(16.dp))
                FormInputContainer(
                    isError = validationAttempted && !isBudgetValid,
                    onClick = {
                        budgetFocusRequester.requestFocus()
                        keyboardController?.show()
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = budgetText,
                            onValueChange = { input ->
                                val digits = input.filter { it.isDigit() }.take(10)
                                onBudgetChange(digits)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .focusRequester(budgetFocusRequester),
                            textStyle = TextStyle(
                                fontSize = 17.sp,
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
                                onDone = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            decorationBox = { innerTextField ->
                                if (budgetText.isEmpty()) {
                                    Text(
                                        text = "Бюджет поездки",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Normal,
                                        color = TSecondaryText
                                    )
                                }
                                innerTextField()
                            }
                        )
                        if (budgetText.isNotEmpty()) {
                            Text(
                                text = " ₽",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TBlack
                            )
                        }
                    }
                }
                if (validationAttempted && !isBudgetValid) {
                    FieldErrorText("Укажите бюджет больше 0 ₽")
                }

                Spacer(modifier = Modifier.height(20.dp))

                TripFriendsSection(
                    friends = availableFriends,
                    selectedFriendIds = selectedFriendIds,
                    canEditMembers = true,
                    onToggleFriend = { friendId ->
                        if (selectedFriendIds.contains(friendId)) {
                            selectedFriendIds.remove(friendId)
                        } else {
                            selectedFriendIds.add(friendId)
                        }
                    },
                    onCopyInviteLinkClick = {
                        val uid = repository.currentUserId().orEmpty()
                        if (uid.isNotBlank()) {
                            clipboardManager.setText(AnnotatedString(uid))
                        }
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Ссылка для приглашения будет доступна после создания поездки")
                        }
                    },
                    onScanQrClick = onScanQrClick
                )

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.96f))
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 16.dp)
        ) {
            Button(
                onClick = {
                    validationAttempted = true
                    if (!isFormValid) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Заполните: $missingFieldsText")
                        }
                        return@Button
                    }

                    val finalTitle = title.trim()
                    val country = checkNotNull(selectedCountry)
                    val budgetKopecks = parsedBudgetRub * 100L

                    isSubmitting = true
                    coroutineScope.launch {
                        val currentUid = repository.currentUserId() ?: ""
                        val newTrip = TripDto(
                            title = finalTitle,
                            countryCode = country.code,
                            startDate = startDate,
                            endDate = endDate,
                            budgetKopecks = budgetKopecks,
                            status = "planned",
                            paymentCardId = selectedCardId,
                            createdBy = currentUid
                        )
                        val result = repository.createTrip(newTrip)
                        result.onSuccess { createdTrip ->
                            val tripId = createdTrip.id
                            if (tripId != null && selectedFriendIds.isNotEmpty()) {
                                repository.addMembersToTrip(tripId, selectedFriendIds.toList())
                            }
                            isSubmitting = false
                            onTripCreated()
                        }.onFailure { err ->
                            isSubmitting = false
                            snackbarHostState.showSnackbar(formatTripCreationError(err))
                        }
                    }
                },
                enabled = isFormValid && !isSubmitting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TYellow,
                    contentColor = TBlack,
                    disabledContainerColor = TYellow.copy(alpha = 0.45f),
                    disabledContentColor = TBlack.copy(alpha = 0.45f)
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
                        fontWeight = FontWeight.Medium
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
private fun FieldErrorText(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = TRed,
        modifier = Modifier.padding(top = 6.dp, start = 4.dp)
    )
}

private fun formatTripCreationError(error: Throwable): String {
    val msg = error.message.orEmpty()
    return when {
        "trips_country_code_fkey" in msg || "23503" in msg ->
            "Страна не найдена в базе. Выполните миграцию стран в Supabase."
        "network" in msg.lowercase() || "unable to resolve host" in msg.lowercase() ->
            "Нет связи с сервером. Проверьте интернет."
        else -> msg.lineSequence().firstOrNull()?.take(120) ?: "Не удалось создать поездку"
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
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal,
            color = TSecondaryText,
            lineHeight = 21.sp
        )
    }
}

@Composable
private fun FormInputContainer(
    isError: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(TLightGray)
            .border(
                width = 1.5.dp,
                color = if (isError) TRed else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 19.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}

@Composable
private fun FormPickerContainer(
    isError: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(TLightGray)
            .border(
                width = 1.5.dp,
                color = if (isError) TRed else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 19.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        content()
    }
}
