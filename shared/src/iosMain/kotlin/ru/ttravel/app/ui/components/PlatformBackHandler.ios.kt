package ru.ttravel.app.ui.components

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(
    enabled: Boolean,
    onBack: () -> Unit
) {
    // На iOS системной кнопки «Назад» нет; навигация назад выполняется свайпом от края/кнопками интерфейса.
}
