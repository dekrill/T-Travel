package ru.ttravel.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.components.UiKitShowcaseScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen

@Composable
fun App() {
    var showUiKit by remember { mutableStateOf(false) }

    TTravelTheme {
        if (showUiKit) {
            UiKitShowcaseScreen(
                onBackClick = { showUiKit = false }
            )
        } else {
            OnboardingScreen(
                userName = "Кирилл",
                onInterestingClick = { showUiKit = true },
                onScanQrClick = {}
            )
        }
    }
}
