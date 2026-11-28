package ru.ttravel.app.ui.qr

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TIconButtonBox
import ru.ttravel.app.ui.components.TPrimaryButton
import ru.ttravel.app.ui.components.TSecondaryButton
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_flashlight
import ttravel.shared.generated.resources.ic_gallery

/**
 * Экран сканирования QR-кода поездки (Issue #16) в стиле макета из Figma и Т-Банка.
 */
@Composable
fun QrScannerScreen(
    onBackClick: () -> Unit,
    onJoinTripByCode: (String) -> Unit
) {
    var torchEnabled by remember { mutableStateOf(false) }
    var scannedCode by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val openGallery = rememberQrGalleryPicker(
        onQrScanned = { code ->
            statusMessage = null
            scannedCode = code
        },
        onNoQrFound = {
            statusMessage = "QR-код на изображении не найден"
        }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        QrCameraPreview(
            torchEnabled = torchEnabled,
            isScanningPaused = scannedCode != null,
            onQrScanned = { code ->
                if (scannedCode == null) {
                    statusMessage = null
                    scannedCode = code
                }
            },
            overlayContent = { hasCameraPermission, permissionRequested, openSettingsOnClick, onRequestPermissionClick ->
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(top = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Квадрат-прицел виден всегда; если камера запрещена, внутри него кнопка доступа
                        Box(
                            modifier = Modifier.size(230.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ScannerReticle()

                            if (!hasCameraPermission && permissionRequested) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Камера отключена",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TWhite,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    TPrimaryButton(
                                        text = if (openSettingsOnClick) "Настройки" else "Разрешить",
                                        onClick = onRequestPermissionClick,
                                        height = 42.dp,
                                        modifier = Modifier.width(156.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(52.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TIconButtonBox(
                                onClick = openGallery,
                                containerColor = TYellow,
                                contentColor = TBlack,
                                size = 60.dp
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_gallery),
                                    contentDescription = "Выбрать из галереи",
                                    tint = TBlack,
                                    modifier = Modifier.size(29.dp)
                                )
                            }

                            TIconButtonBox(
                                onClick = {
                                    if (hasCameraPermission) {
                                        torchEnabled = !torchEnabled
                                    }
                                },
                                containerColor = if (torchEnabled && hasCameraPermission) TWhite else TYellow,
                                contentColor = TBlack,
                                size = 60.dp,
                                modifier = Modifier.alpha(if (hasCameraPermission) 1f else 0.45f)
                            ) {
                                Icon(
                                    painter = painterResource(Res.drawable.ic_flashlight),
                                    contentDescription = "Фонарик",
                                    tint = TBlack,
                                    modifier = Modifier.size(29.dp)
                                )
                            }
                        }
                    }

                    if (!statusMessage.isNullOrBlank()) {
                        Text(
                            text = statusMessage!!,
                            fontSize = 14.sp,
                            color = TYellow,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 32.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.65f))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        )

        // Верхняя панель с кнопкой «Назад» (всегда поверх)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val midY = size.height / 2f
                    drawLine(
                        color = TWhite,
                        start = Offset(size.width * 0.85f, midY),
                        end = Offset(size.width * 0.15f, midY),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TWhite,
                        start = Offset(size.width * 0.45f, size.height * 0.2f),
                        end = Offset(size.width * 0.15f, midY),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = TWhite,
                        start = Offset(size.width * 0.45f, size.height * 0.8f),
                        end = Offset(size.width * 0.15f, midY),
                        strokeWidth = 2.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        // Шторка результата сканирования
        if (scannedCode != null) {
            ScannedResultSheet(
                code = scannedCode!!,
                onJoinClick = { onJoinTripByCode(scannedCode!!) },
                onScanAgainClick = { scannedCode = null }
            )
        }
    }
}

@Composable
private fun ScannerReticle(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(230.dp)) {
        val strokeWidth = 4.dp.toPx()
        val cornerLen = 34.dp.toPx()
        val radius = 16.dp.toPx()

        val w = size.width
        val h = size.height

        drawPath(
            path = Path().apply {
                moveTo(0f, cornerLen)
                lineTo(0f, radius)
                quadraticTo(0f, 0f, radius, 0f)
                lineTo(cornerLen, 0f)
            },
            color = TWhite,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(w - cornerLen, 0f)
                lineTo(w - radius, 0f)
                quadraticTo(w, 0f, w, radius)
                lineTo(w, cornerLen)
            },
            color = TWhite,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(0f, h - cornerLen)
                lineTo(0f, h - radius)
                quadraticTo(0f, h, radius, h)
                lineTo(cornerLen, h)
            },
            color = TWhite,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = Path().apply {
                moveTo(w - cornerLen, h)
                lineTo(w - radius, h)
                quadraticTo(w, h, w, h - radius)
                lineTo(w, h - cornerLen)
            },
            color = TWhite,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun ScannedResultSheet(
    code: String,
    onJoinClick: () -> Unit,
    onScanAgainClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(TWhite)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(
                text = "QR-код распознан",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TBlack
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Код приглашения: $code",
                fontSize = 15.sp,
                color = TSecondaryText
            )
            Spacer(modifier = Modifier.height(20.dp))
            TPrimaryButton(
                text = "Присоединиться к поездке",
                onClick = onJoinClick
            )
            Spacer(modifier = Modifier.height(10.dp))
            TSecondaryButton(
                text = "Сканировать ещё раз",
                onClick = onScanAgainClick
            )
        }
    }
}
