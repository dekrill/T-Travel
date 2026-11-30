package ru.ttravel.app.ui.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import ttravel.shared.generated.resources.Res
import ttravel.shared.generated.resources.ic_qr_scan
import ttravel.shared.generated.resources.onboarding_travel

@Composable
fun OnboardingScreen(
    userName: String = "Кирилл",
    onInterestingClick: () -> Unit = {},
    onScanQrClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(44.dp))

        Text(
            text = "Добрый день, $userName!",
            fontSize = 30.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF303030),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Image(
            painter = painterResource(Res.drawable.onboarding_travel),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .aspectRatio(1f)
                .sizeIn(maxWidth = 380.dp, maxHeight = 380.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Начни\nпутешествие сегодня",
            fontSize = 30.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF303030),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Присоединяйтесь к Т-Путешествиям и планируйте свой отдых",
            fontSize = 17.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF303030),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.92f)
        )

        Spacer(modifier = Modifier.height(28.dp))

        DotsIndicator(
            totalDots = 3,
            selectedIndex = 0
        )

        Spacer(modifier = Modifier.height(20.dp))

        OnboardingBottomBar(
            onInterestingClick = onInterestingClick,
            onScanQrClick = onScanQrClick
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun DotsIndicator(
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
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        if (isSelected) Color(0xFF303030) else Color(0xFFD9D9D9)
                    )
            )
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    onInterestingClick: () -> Unit,
    onScanQrClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onInterestingClick,
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFDD2D),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Интересно",
                fontSize = 17.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.sp
            )
        }

        Button(
            onClick = onScanQrClick,
            modifier = Modifier.size(width = 64.dp, height = 60.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFFDD2D),
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_qr_scan),
                contentDescription = null,
                tint = Color.Black,
                modifier = Modifier.size(29.dp)
            )
        }
    }
}
