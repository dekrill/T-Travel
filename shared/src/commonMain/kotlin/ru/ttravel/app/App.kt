package ru.ttravel.app

import androidx.compose.runtime.Composable
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.onboarding.OnboardingScreen

@Composable
fun App() {
    TTravelTheme {
        OnboardingScreen(
            userName = "Кирилл",
            onInterestingClick = {},
            onScanQrClick = {}
        )
    }
}
