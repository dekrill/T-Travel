package ru.ttravel.app.ui.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.data.model.UserProfileDto
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.components.TAvatar
import ru.ttravel.app.ui.components.TripRole
import ru.ttravel.app.ui.media.TripCoverBackground
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_gallery
import ttravel.shared.generated.resources.ic_link
import ttravel.shared.generated.resources.ic_qr_scan

const val MAX_TRIP_TITLE_LENGTH = 25

@Composable
fun TripFormStepHeader(
    stepNumber: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = stepNumber,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = description,
            fontSize = 17.sp,
            fontWeight = FontWeight.Normal,
            color = TSecondaryText,
            lineHeight = 21.sp
        )
    }
}

/**
 * Шаг 5: приглашение и удаление друзей в поездке (+ / ×) с иконками ссылки и QR.
 */
@Composable
fun TripFriendsSection(
    friends: List<UserProfileDto>,
    selectedFriendIds: List<String>,
    canEditMembers: Boolean = true,
    onToggleFriend: (String) -> Unit,
    onCopyInviteLinkClick: () -> Unit,
    onScanQrClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TripFormStepHeader(
            stepNumber = "5. Пригласите друзей",
            description = "Соберите компанию в одной группе и распределите роли"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (canEditMembers) 1f else 0.6f),
            shape = RoundedCornerShape(26.dp),
            color = TWhite,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Мои друзья",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack,
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canEditMembers, onClick = onCopyInviteLinkClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_link),
                            contentDescription = "Скопировать ссылку",
                            tint = if (canEditMembers) TBlack else TSecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canEditMembers, onClick = onScanQrClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_qr_scan),
                            contentDescription = "QR-код",
                            tint = if (canEditMembers) TBlack else TSecondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (friends.isEmpty()) {
                    Text(
                        text = "Пока нет друзей. Добавьте их по ссылке или QR-коду.",
                        fontSize = 14.sp,
                        color = TSecondaryText
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        friends.forEach { friend ->
                            val isAdded = friend.id in selectedFriendIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .then(
                                        if (canEditMembers) {
                                            Modifier.clickable { onToggleFriend(friend.id) }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TAvatar(
                                    name = friend.name,
                                    role = TripRole.MEMBER,
                                    hat = hatFromCode(friend.activeHatCode),
                                    avatarPreset = friend.avatarPreset,
                                    size = 44.dp
                                )

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = friend.name,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TBlack
                                    )
                                    Text(
                                        text = if (isAdded) "В поездке" else "Можно пригласить",
                                        fontSize = 13.sp,
                                        color = TSecondaryText
                                    )
                                }

                                if (canEditMembers) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .clickable { onToggleFriend(friend.id) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isAdded) "✕" else "+",
                                            fontSize = if (isAdded) 17.sp else 23.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = TSecondaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Шаг 6: заглушка пространства под карты (модуль карт подключает Ева).
 */
@Composable
fun TripCardPlaceholderSection(
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        TripFormStepHeader(
            stepNumber = "6. Выберите карту для оплаты",
            description = "Оплачивайте покупки одной картой, а приложение само поделит счёт между участниками"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (enabled) 1f else 0.6f),
            shape = RoundedCornerShape(24.dp),
            color = TWhite,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Карта",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TBlack
                    )
                    Text(
                        text = "✎",
                        fontSize = 16.sp,
                        color = TSecondaryText
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = TLightGray
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = "Здесь будет выбор карты для поездки",
                            fontSize = 14.sp,
                            color = Color(0xFF8E8E93)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Выбор обложки поездки из галереи.
 */
@Composable
fun TripCoverPickerSection(
    coverUrl: String?,
    localPreviewBytes: ByteArray?,
    onPickCoverClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val hasCover = !coverUrl.isNullOrBlank() || localPreviewBytes != null

    Column(modifier = modifier.fillMaxWidth()) {
        TripFormStepHeader(
            stepNumber = "Обложка поездки",
            description = "Выберите фото из галереи — его увидят все участники"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .alpha(if (enabled) 1f else 0.6f)
                .clip(RoundedCornerShape(22.dp))
                .clickable(enabled = enabled, onClick = onPickCoverClick),
            shape = RoundedCornerShape(22.dp),
            color = TLightGray
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (hasCover) {
                    TripCoverBackground(
                        coverUrl = coverUrl,
                        localPreviewBytes = localPreviewBytes,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ic_gallery),
                        contentDescription = "Выбрать фото",
                        tint = when {
                            hasCover -> Color.White
                            enabled -> TBlack
                            else -> TSecondaryText
                        },
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (hasCover) "Нажмите, чтобы сменить фото" else "Выбрать фото из галереи",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = when {
                            hasCover -> Color.White
                            enabled -> TBlack
                            else -> TSecondaryText
                        }
                    )
                }
            }
        }
    }
}

internal fun hatFromCode(code: String?): CountryHat = when (code) {
    "hat_thailand" -> CountryHat.THAILAND
    "hat_japan" -> CountryHat.JAPAN
    "hat_china" -> CountryHat.CHINA
    "hat_vietnam" -> CountryHat.VIETNAM
    else -> CountryHat.NONE
}
