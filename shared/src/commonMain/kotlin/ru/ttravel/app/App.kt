package ru.ttravel.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.components.UiKitShowcaseScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen

private enum class DemoDestination {
    ONBOARDING,
    UI_KIT,
    QR_SCANNER
}

@Composable
fun App() {
    var currentScreen by remember { mutableStateOf(DemoDestination.ONBOARDING) }

    TTravelTheme {
        when (currentScreen) {
            DemoDestination.ONBOARDING -> OnboardingScreen(
                userName = "Кирилл",
                onInterestingClick = { currentScreen = DemoDestination.UI_KIT },
                onScanQrClick = { currentScreen = DemoDestination.QR_SCANNER }
            )

            DemoDestination.UI_KIT -> UiKitShowcaseScreen(
                onBackClick = { currentScreen = DemoDestination.ONBOARDING }
            )

            DemoDestination.QR_SCANNER -> QrScannerScreen(
                onBackClick = { currentScreen = DemoDestination.ONBOARDING },
                onJoinTripByCode = { _ -> currentScreen = DemoDestination.ONBOARDING }
            )
        }
    }
}
