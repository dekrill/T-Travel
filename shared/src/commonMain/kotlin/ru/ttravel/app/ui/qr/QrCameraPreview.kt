package ru.ttravel.app.ui.qr

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Платформенный предпросмотр камеры с распознаванием QR-кодов в реальном времени.
 * В [overlayContent] передаётся состояние разрешения камеры и действие для его запроса.
 */
@Composable
expect fun QrCameraPreview(
    torchEnabled: Boolean,
    isScanningPaused: Boolean,
    onQrScanned: (String) -> Unit,
    modifier: Modifier = Modifier,
    overlayContent: @Composable (
        hasCameraPermission: Boolean,
        permissionRequested: Boolean,
        openSettingsOnClick: Boolean,
        onRequestPermissionClick: () -> Unit
    ) -> Unit = { _, _, _, _ -> }
)

/**
 * Возвращает коллбэк для выбора изображения из галереи и поиска QR-кода на нём.
 */
@Composable
expect fun rememberQrGalleryPicker(
    onQrScanned: (String) -> Unit,
    onNoQrFound: () -> Unit
): () -> Unit
