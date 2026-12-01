package ru.ttravel.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TSecondaryText
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.onboarding.AvatarPreset

/**
 * Роли участников в поездке: Организатор и Участник.
 */
enum class TripRole(val title: String, val badgeColor: Color) {
    ORGANIZER("Организатор", TYellow),
    MEMBER("Участник", TLightGray)
}

/**
 * Шляпы стран, которые открываются за поездки и надеваются на аватар.
 */
enum class CountryHat(val countryName: String, val icon: String) {
    NONE("", ""),
    THAILAND("Таиланд", "👒"),
    JAPAN("Япония", "⛩️"),
    CHINA("Китай", "🏮"),
    VIETNAM("Вьетнам", "🔺"),
    FRANCE("Франция", "🥐"),
    MEXICO("Мексика", "🌮"),
    ENGLAND("Англия", "🎩"),
    USA("США", "🧢"),
    RUSSIA("Россия", "❄️"),
    EGYPT("Египет", "🏺")
}

/**
 * Аватар участника поездки с 3D-пресетом, поддержкой шляпы страны, выделения и подписи роли.
 */
@Composable
fun TAvatar(
    name: String,
    modifier: Modifier = Modifier,
    role: TripRole = TripRole.MEMBER,
    customRoleTitle: String? = null,
    hat: CountryHat = CountryHat.NONE,
    avatarPreset: String? = null,
    size: Dp = 52.dp,
    isSelected: Boolean = false,
    showNameAndRole: Boolean = false,
    borderColorOverride: Color? = null,
    backgroundColorOverride: Color? = null,
    onClick: (() -> Unit)? = null
) {
    val preset = if (avatarPreset.equals("female", ignoreCase = true)) {
        AvatarPreset.FEMALE
    } else {
        AvatarPreset.MALE
    }
    val bgColor = backgroundColorOverride ?: TLightGray
    val borderColor = when {
        isSelected -> TYellow
        borderColorOverride != null -> borderColorOverride
        else -> Color.Transparent
    }

    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(bgColor)
                    .border(width = 2.dp, color = borderColor, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(preset.drawableRes),
                    contentDescription = name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (hat != CountryHat.NONE) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                        .size(size * 0.42f)
                        .clip(CircleShape)
                        .background(TWhite)
                        .border(1.dp, TLightGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hat.icon,
                        fontSize = (size.value * 0.22f).sp
                    )
                }
            }
        }

        if (showNameAndRole) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = name,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 76.dp)
            )
            Text(
                text = customRoleTitle ?: role.title,
                fontSize = 11.sp,
                color = TSecondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 76.dp)
            )
        }
    }
}

/**
 * Компактный бейдж роли участника («Организатор» / «Участник»).
 */
@Composable
fun TRoleBadge(
    role: TripRole,
    modifier: Modifier = Modifier,
    customTitle: String? = null
) {
    val label = customTitle ?: role.title

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(role.badgeColor)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = TBlack,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
