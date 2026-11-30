package ru.ttravel.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.onest_bold
import ttravel.shared.generated.resources.onest_medium
import ttravel.shared.generated.resources.onest_regular
import ttravel.shared.generated.resources.onest_semibold

val TYellow = Color(0xFFFEDD2C)         // Фирменный жёлтый (акцент кнопок, плашек)
val TYellowPressed = Color(0xFFF5CE1C)  // Жёлтый при нажатии
val TBlack = Color(0xFF1C1C1E)          // Основной текст, заголовки, иконки
val TDarkGray = Color(0xFF303030)       // Второстепенный тёмный
val TLightGray = Color(0xFFF2F3F5)      // Светло-серый фон карточек и полей
val TSurfaceBg = Color(0xFFF6F7F8)      // Мягкий фон экранов с карточками
val TBorderGray = Color(0xFFE5E7EB)     // Тонкие разделители и границы
val TSecondaryText = Color(0xFF8E8E93)  // Подписи, подсказки, второстепенный текст
val TWhite = Color(0xFFFFFFFF)          // Основной фон экрана / карточек
val TGreen = Color(0xFF34C759)          // Позитивный баланс, статус «успешно»
val TGreenSoft = Color(0xFFE8F8EE)      // Мягкая подложка позитивного статуса
val TRed = Color(0xFFF5222D)            // Спорный расход, ошибка, долг
val TRedSoft = Color(0xFFFFF1F0)        // Мягкая подложка спорного расхода
val TBlueAccent = Color(0xFFA2C6F9)     // Пастельный голубой акцент (из Figma)
val TCyanAccent = Color(0xFFB0E1E5)     // Пастельный бирюзовый акцент (из Figma)
val TPurpleAccent = Color(0xFFB5B1EF)   // Пастельный фиолетовый акцент (бейджи ролей)
val TPurple = Color(0xFFA44FFE)         // Фирменный фиолетовый из Figma (стрелки, иконки, тосты)

@Composable
fun rememberOnestFontFamily(): FontFamily = FontFamily(
    Font(Res.font.onest_regular, FontWeight.Normal),
    Font(Res.font.onest_medium, FontWeight.Medium),
    Font(Res.font.onest_semibold, FontWeight.SemiBold),
    Font(Res.font.onest_bold, FontWeight.Bold)
)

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
    val onest = rememberOnestFontFamily()
    val base = Typography()
    val typography = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = onest),
        displayMedium = base.displayMedium.copy(fontFamily = onest),
        displaySmall = base.displaySmall.copy(fontFamily = onest),
        headlineLarge = base.headlineLarge.copy(fontFamily = onest),
        headlineMedium = base.headlineMedium.copy(fontFamily = onest),
        headlineSmall = base.headlineSmall.copy(fontFamily = onest),
        titleLarge = base.titleLarge.copy(fontFamily = onest),
        titleMedium = base.titleMedium.copy(fontFamily = onest),
        titleSmall = base.titleSmall.copy(fontFamily = onest),
        bodyLarge = base.bodyLarge.copy(fontFamily = onest),
        bodyMedium = base.bodyMedium.copy(fontFamily = onest),
        bodySmall = base.bodySmall.copy(fontFamily = onest),
        labelLarge = base.labelLarge.copy(fontFamily = onest),
        labelMedium = base.labelMedium.copy(fontFamily = onest),
        labelSmall = base.labelSmall.copy(fontFamily = onest)
    )

    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = typography,
        content = content
    )
}
