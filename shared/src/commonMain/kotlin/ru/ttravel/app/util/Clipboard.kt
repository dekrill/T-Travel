package ru.ttravel.app.util

import androidx.compose.runtime.Composable

/**
 * Копирование текста в системный буфер обмена (Android/iOS).
 * Возвращает lambda, которую безопасно вызывать из коллбеков Compose.
 */
@Composable
expect fun rememberClipboardWriter(): (String) -> Unit
