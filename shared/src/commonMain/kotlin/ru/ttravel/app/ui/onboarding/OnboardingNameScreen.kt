package ru.ttravel.app.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TTextField

/**
 * Самый первый экран приложения: регистрация пользователя по имени перед созданием профиля в БД.
 */
@Composable
fun OnboardingNameScreen(
    name: String,
    onNameChange: (String) -> Unit,
    isLoading: Boolean,
    errorText: String?,
    onContinueClick: () -> Unit
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val canSubmit = name.trim().isNotEmpty() && !isLoading

    val submit: () -> Unit = {
        if (canSubmit) {
            keyboardController?.hide()
            onContinueClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(76.dp))

        Text(
            text = "Как можно\nобращаться к вам?",
            fontSize = 30.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(22.dp))

        TTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = "Введите свое имя",
            isError = errorText != null,
            errorText = errorText,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() })
        )

        Spacer(modifier = Modifier.weight(1f))

        TPrimaryButton(
            text = "Войти",
            onClick = submit,
            enabled = name.trim().isNotEmpty(),
            isLoading = isLoading
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}
