package ru.ttravel.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TYellow = Color(0xFFFEDD2C)         // Фирменный жёлтый (акцент кнопок, плашек)
val TBlack = Color(0xFF1C1C1E)          // Основной текст, заголовки, иконки
val TDarkGray = Color(0xFF2C2C2E)       // Второстепенный тёмный
val TLightGray = Color(0xFFF2F3F5)      // Светло-серый фон карточек и полей
val TSecondaryText = Color(0xFF8E8E93)  // Подписи, подсказки, второстепенный текст
val TWhite = Color(0xFFFFFFFF)          // Основной фон экрана
val TGreen = Color(0xFF34C759)          // Позитивный баланс, статус «успешно»

private val LightColorScheme = lightColorScheme(
    primary = TYellow,
    onPrimary = TBlack,
    background = TWhite,
    onBackground = TBlack,
    surface = TWhite,
    onSurface = TBlack,
    surfaceVariant = TLightGray,
    onSurfaceVariant = TSecondaryText
)

@Composable
fun TTravelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
