package ru.ttravel.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import ru.ttravel.app.theme.TBlack
import ru.ttravel.app.theme.TDarkGray
import ru.ttravel.app.theme.TLightGray
import ru.ttravel.app.theme.TWhite
import ru.ttravel.app.theme.TYellow
import ru.ttravel.app.ui.components.TBackTopBar
import ru.ttravel.app.ui.components.TPrimaryButton
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.avatar_female
import ttravel.shared.generated.resources.avatar_male

enum class AvatarPreset(val label: String, val drawableRes: DrawableResource) {
    MALE("Мужской", Res.drawable.avatar_male),
    FEMALE("Женский", Res.drawable.avatar_female)
}

/**
 * 2-й экран онбординга «Покажите кто вы» (iPhone 14 & 15 Pro - 3).
 */
@Composable
fun OnboardingAvatarScreen(
    selectedAvatar: AvatarPreset,
    onSelectAvatar: (AvatarPreset) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TWhite)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TBackTopBar(onBackClick = onBackClick)

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Покажите кто вы",
            fontSize = 30.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
            color = TBlack,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Путешествуйте по миру и открывайте новые украшения для своего аватара.",
            fontSize = 17.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
            letterSpacing = 0.sp,
            color = TDarkGray,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "Выберите своего аватара",
            fontSize = 20.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = TBlack,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AvatarPreset.entries.forEach { preset ->
                val isSelected = preset == selectedAvatar
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1.15f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(TLightGray)
                        .border(
                            width = if (isSelected) 2.5.dp else 0.dp,
                            color = if (isSelected) TYellow else Color.Transparent,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { onSelectAvatar(preset) },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(preset.drawableRes),
                        contentDescription = preset.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(96.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        OnboardingDots(totalDots = 3, selectedIndex = 1)

        Spacer(modifier = Modifier.height(20.dp))

        TPrimaryButton(
            text = "Далее",
            onClick = onNextClick,
            height = 58.dp
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
internal fun OnboardingDots(
    totalDots: Int,
    selectedIndex: Int
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalDots) { index ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) TDarkGray else Color(0xFFD9D9D9))
            )
        }
    }
}
