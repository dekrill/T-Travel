package ru.ttravel.app.ui.qr

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
actual fun QrCameraPreview(
    torchEnabled: Boolean,
    isScanningPaused: Boolean,
    onQrScanned: (String) -> Unit,
    modifier: Modifier,
    overlayContent: @Composable (
        hasCameraPermission: Boolean,
        permissionRequested: Boolean,
        openSettingsOnClick: Boolean,
        onRequestPermissionClick: () -> Unit
    ) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        overlayContent(false, true, false, {})
    }
}

@Composable
actual fun rememberQrGalleryPicker(
    onQrScanned: (String) -> Unit,
    onNoQrFound: () -> Unit
): () -> Unit = { onNoQrFound() }
