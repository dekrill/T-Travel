package ru.ttravel.app.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

/**
 * Платформенный перехватчик системного жеста/кнопки «Назад».
 */
@Composable
expect fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit
)

/**
 * Обрабатывает системный жест «Назад»: при открытой клавиатуре сначала скрывает её
 * (не уходя с текущего экрана), а при закрытой — вызывает [onNavigateBack].
 */
@Composable
fun KeyboardAwareBackHandler(
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit
) {
    val density = LocalDensity.current
    val isKeyboardOpen by rememberUpdatedState(WindowInsets.ime.getBottom(density) > 0)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val currentCanGoBack by rememberUpdatedState(canNavigateBack)
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)

    PlatformBackHandler(enabled = isKeyboardOpen || currentCanGoBack) {
        if (isKeyboardOpen) {
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
        } else if (currentCanGoBack) {
            focusManager.clearFocus(force = true)
            currentOnNavigateBack()
        }
    }
}
