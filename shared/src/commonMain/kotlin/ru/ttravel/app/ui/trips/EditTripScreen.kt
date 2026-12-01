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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.alpha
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ru.ttravel.app.data.model.CountryDto
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.data.repository.TTravelRepository
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TRed
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.media.rememberGalleryImagePicker
import ru.ttravel.app.ui.qr.QrCodeModalOverlay

@Composable
fun EditTripScreen(
    trip: TripDto?,
    repository: TTravelRepository,
    title: String,
    onTitleChange: (String) -> Unit,
    budgetText: String,
    onBudgetChange: (String) -> Unit,
    selectedCountry: CountryDto?,
    selectedPeriodDisplay: String,
    startDate: String,
    endDate: String,
    coverBytes: ByteArray? = null,
    onCoverBytesChange: (ByteArray?) -> Unit = {},
    onBackClick: () -> Unit,
    onOpenCountryPicker: () -> Unit,
    onOpenDatesPicker: () -> Unit,
    onScanQrClick: () -> Unit = {},
    onTripCoverUpdated: (TripDto) -> Unit = {},
    onTripSaved: (TripDto) -> Unit,
    onTripDeletedOrLeft: () -> Unit,
    refreshKey: Int = 0,
    modifier: Modifier = Modifier
) {
    val tripId = trip?.id
    val currentUserId = repository.currentUserId()

    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    val titleFocusRequester = remember { FocusRequester() }
    val budgetFocusRequester = remember { FocusRequester() }

    var isSubmitting by remember { mutableStateOf(false) }
    var isUploadingCover by remember { mutableStateOf(false) }
    var isDeletingOrLeaving by remember { mutableStateOf(false) }
    var showConfirmDangerDialog by remember { mutableStateOf(false) }
    var showTripQrModal by remember { mutableStateOf(false) }
    var wasTripQrModalOpen by remember { mutableStateOf(false) }
    var validationAttempted by remember { mutableStateOf(false) }

    var isOrganizer by remember { mutableStateOf(trip?.createdBy == currentUserId) }

    val openCoverPicker = rememberGalleryImagePicker { bytes ->
        onCoverBytesChange(bytes)
        if (!isOrganizer && !tripId.isNullOrBlank()) {
            isUploadingCover = true
            coroutineScope.launch {
                repository.uploadTripCover(tripId, bytes).onSuccess { publicUrl ->
                    repository.updateTripCover(tripId, publicUrl).onSuccess { updatedTrip ->
                        isUploadingCover = false
                        onCoverBytesChange(null)
                        onTripCoverUpdated(updatedTrip)
                        snackbarHostState.showSnackbar("Обложка поездки обновлена")
                    }.onFailure { err ->
                        isUploadingCover = false
                        onCoverBytesChange(null)
                        snackbarHostState.showSnackbar(
                            err.message?.lineSequence()?.firstOrNull()?.take(120)
                                ?: "Не удалось сохранить обложку"
                        )
                    }
                }.onFailure { err ->
                    isUploadingCover = false
                    onCoverBytesChange(null)
                    snackbarHostState.showSnackbar(
                        err.message?.lineSequence()?.firstOrNull()?.take(120)
                            ?: "Не удалось загрузить обложку"
                    )
                }
            }
        }
    }
    var initialMemberIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var availableUsers by remember { mutableStateOf<List<UserProfileDto>>(emptyList()) }
    val selectedMemberIds = remember { mutableStateListOf<String>() }

    suspend fun reloadMembersAndFriends() {
        if (!repository.isBackendConfigured || tripId.isNullOrBlank()) return

        val members = repository.fetchTripMembers(tripId).getOrDefault(emptyList())
        val myMember = members.firstOrNull { it.userId == currentUserId }
        val organizerId = members.firstOrNull { it.systemRole == "organizer" }?.userId ?: trip.createdBy
        isOrganizer = (myMember?.systemRole == "organizer") || (trip.createdBy == currentUserId)

        val currentNonOrganizerIds = members
            .map { it.userId }
            .filter { it != organizerId && it != currentUserId }
            .distinct()
        val prevInitial = initialMemberIds.toSet()
        if (prevInitial.isEmpty()) {
            selectedMemberIds.clear()
            selectedMemberIds.addAll(currentNonOrganizerIds)
        } else {
            // Добавляем новых участников (например, зашедших по QR), сохраняя локально переключённые галочки
            currentNonOrganizerIds.forEach { memberId ->
                if (memberId !in prevInitial && memberId !in selectedMemberIds) {
                    selectedMemberIds.add(memberId)
                }
            }
        }
        initialMemberIds = currentNonOrganizerIds

        val friends = repository.fetchFriends().getOrDefault(emptyList())
        val friendIds = friends.map { it.id }.toSet()
        val missingMemberIds = currentNonOrganizerIds.filterNot { it in friendIds }
        val extraProfiles = if (missingMemberIds.isNotEmpty()) {
            repository.fetchUsersByIds(missingMemberIds).getOrDefault(emptyList())
        } else {
            emptyList()
        }
        availableUsers = (friends + extraProfiles).distinctBy { it.id }
            .filter { it.id != currentUserId && it.id != organizerId }
    }

    LaunchedEffect(tripId, refreshKey) {
        reloadMembersAndFriends()
    }

    LaunchedEffect(showTripQrModal) {
        if (showTripQrModal) {
            wasTripQrModalOpen = true
            while (true) {
                reloadMembersAndFriends()
                delay(2_500L)
            }
        } else if (wasTripQrModalOpen) {
            wasTripQrModalOpen = false
            reloadMembersAndFriends()
        }
    }

    val isTitleValid = title.trim().isNotEmpty()
    val isCountryValid = selectedCountry != null
    val isDatesValid = startDate.isNotBlank() && endDate.isNotBlank() && selectedPeriodDisplay.isNotBlank()
    val parsedBudgetRub = budgetText.toLongOrNull() ?: 0L
    val isBudgetValid = parsedBudgetRub > 0L
    val isFormValid = isTitleValid && isCountryValid && isDatesValid && isBudgetValid

    if (showConfirmDangerDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDangerDialog = false },
            containerColor = TWhite,
            title = {
                Text(
                    text = if (isOrganizer) "Удалить поездку?" else "Покинуть поездку?",
                    fontWeight = FontWeight.Bold,
                    color = TBlack
                )
            },
            text = {
                Text(
                    text = if (isOrganizer) {
                        "Поездка и все связанные с ней расходы будут удалены для всех участников."
                    } else {
                        "Поездка исчезнет только у вас. Для остальных участников она сохранится."
                    },
                    color = TSecondaryText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDangerDialog = false
                        if (tripId.isNullOrBlank()) {
                            onTripDeletedOrLeft()
                            return@TextButton
                        }
                        isDeletingOrLeaving = true
                        coroutineScope.launch {
                            val result = if (isOrganizer) {
                                repository.deleteTrip(tripId)
                            } else {
                                repository.leaveTrip(tripId)
                            }
                            isDeletingOrLeaving = false
                            result.onSuccess {
                                onTripDeletedOrLeft()
                            }.onFailure { err ->
                                snackbarHostState.showSnackbar(
                                    err.message?.lineSequence()?.firstOrNull()?.take(120)
                                        ?: "Не удалось выполнить действие"
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = if (isOrganizer) "Удалить" else "Покинуть",
                        color = TRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDangerDialog = false }) {
                    Text(text = "Отмена", color = TBlack)
                }
            }
        )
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
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 185.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onBackClick() },
                contentAlignment = Alignment.CenterStart
            ) {
                ru.ttravel.app.ui.components.TBackArrowIcon()
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Настройки поездки",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isOrganizer) {
                    "Планы изменились? Измените параметры поездки, чтобы все прошло по плану"
                } else {
                    "Изменять настройки поездки может только организатор"
                },
                fontSize = 15.sp,
                color = TSecondaryText,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(26.dp))

            TripFormStepHeader(
                stepNumber = "1. Назовите поездку",
                description = "Чтобы легко находить её среди других путешествий"
            )
            Spacer(modifier = Modifier.height(12.dp))
            EditInputContainer(
                enabled = isOrganizer,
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
                        enabled = isOrganizer,
                        readOnly = !isOrganizer,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(titleFocusRequester),
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isOrganizer) TBlack else TSecondaryText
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
                                    fontSize = 16.sp,
                                    color = Color(0xFF9E9E9E)
                                )
                            }
                            innerTextField()
                        }
                    )

                    if (isOrganizer) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${title.length}/$MAX_TRIP_TITLE_LENGTH",
                            fontSize = 12.sp,
                            color = TSecondaryText
                        )
                    }

                    if (isOrganizer && title.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✕",
                            fontSize = 15.sp,
                            color = TSecondaryText,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onTitleChange("") }
                                .padding(4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            TripFormStepHeader(
                stepNumber = "2. Выберите страну",
                description = "Подскажем актуальный курс и настроим нужную валюту"
            )
            Spacer(modifier = Modifier.height(12.dp))
            EditPickerContainer(
                enabled = isOrganizer,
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
                    Text(
                        text = selectedCountry?.name ?: "Выберите страну",
                        fontSize = 16.sp,
                        fontWeight = if (selectedCountry != null) FontWeight.Medium else FontWeight.Normal,
                        color = when {
                            selectedCountry == null -> Color(0xFF9E9E9E)
                            isOrganizer -> TBlack
                            else -> TSecondaryText
                        }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selectedCountry != null) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = getFlagEmojiForCode(selectedCountry.code),
                                    fontSize = 18.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = "›",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            color = Color(0xFF8E8E93)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            TripFormStepHeader(
                stepNumber = "3. Укажите даты",
                description = "Автоматически соберём историю общих трат за время поездки"
            )
            Spacer(modifier = Modifier.height(12.dp))
            EditPickerContainer(
                enabled = isOrganizer,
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
                        fontSize = 16.sp,
                        fontWeight = if (selectedPeriodDisplay.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                        color = when {
                            selectedPeriodDisplay.isEmpty() -> Color(0xFF9E9E9E)
                            isOrganizer -> TBlack
                            else -> TSecondaryText
                        }
                    )
                    Text(
                        text = "›",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Light,
                        color = Color(0xFF8E8E93)
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            TripFormStepHeader(
                stepNumber = "4. Задайте бюджет",
                description = "Поможем следить за расходами, чтобы отпуск прошёл без сюрпризов"
            )
            Spacer(modifier = Modifier.height(12.dp))
            EditInputContainer(
                enabled = isOrganizer,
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
                            onBudgetChange(input.filter { it.isDigit() }.take(10))
                        },
                        enabled = isOrganizer,
                        readOnly = !isOrganizer,
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(budgetFocusRequester),
                        textStyle = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isOrganizer) TBlack else TSecondaryText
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
                                    text = "Бюджет поездки (₽)",
                                    fontSize = 16.sp,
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
                            color = if (isOrganizer) TBlack else TSecondaryText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            TripFriendsSection(
                friends = availableUsers,
                selectedFriendIds = selectedMemberIds,
                canEditMembers = isOrganizer,
                onToggleFriend = { friendId ->
                    if (selectedMemberIds.contains(friendId)) {
                        selectedMemberIds.remove(friendId)
                    } else {
                        selectedMemberIds.add(friendId)
                    }
                },
                onCopyInviteLinkClick = {
                    val code = trip?.inviteCode.orEmpty()
                    if (code.isNotBlank()) {
                        clipboardManager.setText(AnnotatedString(code))
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Код приглашения $code скопирован")
                        }
                    } else {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Код приглашения пока не сформирован")
                        }
                    }
                },
                onScanQrClick = { showTripQrModal = true }
            )

            Spacer(modifier = Modifier.height(22.dp))

            TripCoverPickerSection(
                coverUrl = trip?.coverUrl,
                localPreviewBytes = coverBytes,
                onPickCoverClick = openCoverPicker,
                enabled = !isUploadingCover
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.96f))
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { showConfirmDangerDialog = true },
                enabled = !isSubmitting && !isDeletingOrLeaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TRed,
                    contentColor = Color.White,
                    disabledContainerColor = TRed.copy(alpha = 0.5f),
                    disabledContentColor = Color.White
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                if (isDeletingOrLeaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = if (isOrganizer) "Удалить поездку" else "Покинуть поездку",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (isOrganizer) {
                Button(
                    onClick = {
                        validationAttempted = true
                        if (!isFormValid) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Заполните все параметры поездки")
                            }
                            return@Button
                        }
                        if (tripId.isNullOrBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Эта поездка локальная и не сохранена в БД")
                            }
                            return@Button
                        }

                        val country = checkNotNull(selectedCountry)
                        val budgetKopecks = parsedBudgetRub * 100L
                        isSubmitting = true
                        coroutineScope.launch {
                            var finalCoverUrl = trip.coverUrl
                            if (coverBytes != null) {
                                val uploadRes = repository.uploadTripCover(tripId, coverBytes)
                                uploadRes.onSuccess { uploadedUrl ->
                                    finalCoverUrl = uploadedUrl
                                }.onFailure { err ->
                                    isSubmitting = false
                                    snackbarHostState.showSnackbar(
                                        err.message?.lineSequence()?.firstOrNull()?.take(120)
                                            ?: "Не удалось загрузить обложку"
                                    )
                                    return@launch
                                }
                            }
                            val result = repository.updateTrip(
                                tripId = tripId,
                                title = title.trim(),
                                countryCode = country.code,
                                startDate = startDate,
                                endDate = endDate,
                                budgetKopecks = budgetKopecks,
                                coverUrl = finalCoverUrl
                            )
                            result.onSuccess { updated ->
                                val desiredSet = selectedMemberIds.toSet()
                                val initialSet = initialMemberIds.toSet()
                                val toAdd = (desiredSet - initialSet).toList()
                                val toRemove = (initialSet - desiredSet).toList()
                                if (toAdd.isNotEmpty()) {
                                    repository.addMembersToTrip(tripId, toAdd)
                                }
                                if (toRemove.isNotEmpty()) {
                                    repository.removeMembersFromTrip(tripId, toRemove)
                                }
                                isSubmitting = false
                                onTripSaved(updated)
                            }.onFailure { err ->
                                isSubmitting = false
                                val msg = err.message.orEmpty()
                                val readable = if ("23503" in msg || "trips_country_code_fkey" in msg) {
                                    "Страна не найдена в базе. Выполните миграцию стран в Supabase."
                                } else {
                                    msg.lineSequence().firstOrNull()?.take(120) ?: "Не удалось сохранить изменения"
                                }
                                snackbarHostState.showSnackbar(readable)
                            }
                        }
                    },
                    enabled = isFormValid && !isSubmitting && !isDeletingOrLeaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(18.dp),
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
                            text = "Сохранить",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter)
        )

        if (showTripQrModal) {
            QrCodeModalOverlay(
                title = trip?.title ?: title.ifBlank { "Поездка" },
                code = trip?.inviteCode,
                isLoading = false,
                onDismiss = { showTripQrModal = false },
                onScanQrClick = {
                    showTripQrModal = false
                    onScanQrClick()
                }
            )
        }
    }
}

@Composable
private fun EditInputContainer(
    enabled: Boolean = true,
    isError: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .alpha(if (enabled) 1f else 0.6f)
            .clip(RoundedCornerShape(18.dp))
            .background(TLightGray)
            .border(
                width = 1.5.dp,
                color = if (isError) TRed else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                enabled = enabled,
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

@Composable
private fun EditPickerContainer(
    enabled: Boolean = true,
    isError: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .alpha(if (enabled) 1f else 0.6f)
            .clip(RoundedCornerShape(18.dp))
            .background(TLightGray)
            .border(
                width = 1.5.dp,
                color = if (isError) TRed else Color.Transparent,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                enabled = enabled,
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
