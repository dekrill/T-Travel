package ru.ttravel.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ru.ttravel.app.theme.TTravelTheme
import ru.ttravel.app.ui.components.CountryHat
import ru.ttravel.app.ui.home.FriendItem
import ru.ttravel.app.ui.home.HomeScreen
import ru.ttravel.app.ui.onboarding.AvatarPreset
import ru.ttravel.app.ui.onboarding.OnboardingAvatarScreen
import ru.ttravel.app.ui.onboarding.OnboardingGuideScreen
import ru.ttravel.app.ui.onboarding.OnboardingScreen
import ru.ttravel.app.ui.qr.QrScannerScreen

private enum class AppRoute {
    ONBOARDING_WELCOME,
    ONBOARDING_AVATAR,
    ONBOARDING_GUIDE,
    HOME,
    QR_SCANNER
}

@Composable
fun App() {
    var currentRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var previousRoute by remember { mutableStateOf(AppRoute.ONBOARDING_WELCOME) }
    var selectedAvatar by remember { mutableStateOf(AvatarPreset.MALE) }
    val friends = remember { mutableStateListOf<FriendItem>() }

    TTravelTheme {
        when (currentRoute) {
            AppRoute.ONBOARDING_WELCOME -> OnboardingScreen(
                userName = "Кирилл",
                onInterestingClick = { currentRoute = AppRoute.ONBOARDING_AVATAR },
                onScanQrClick = {
                    previousRoute = AppRoute.ONBOARDING_WELCOME
                    currentRoute = AppRoute.QR_SCANNER
                }
            )

            AppRoute.ONBOARDING_AVATAR -> OnboardingAvatarScreen(
                selectedAvatar = selectedAvatar,
                onSelectAvatar = { selectedAvatar = it },
                onBackClick = { currentRoute = AppRoute.ONBOARDING_WELCOME },
                onNextClick = { currentRoute = AppRoute.ONBOARDING_GUIDE }
            )

            AppRoute.ONBOARDING_GUIDE -> OnboardingGuideScreen(
                onBackClick = { currentRoute = AppRoute.ONBOARDING_AVATAR },
                onFinishClick = { currentRoute = AppRoute.HOME }
            )

            AppRoute.HOME -> HomeScreen(
                userName = "Кирилл",
                avatarPreset = selectedAvatar,
                friends = friends,
                onScanQrClick = {
                    previousRoute = AppRoute.HOME
                    currentRoute = AppRoute.QR_SCANNER
                }
            )

            AppRoute.QR_SCANNER -> QrScannerScreen(
                onBackClick = { currentRoute = previousRoute },
                onJoinTripByCode = { code ->
                    val friendName = code.take(18)
                    if (friends.none { it.name == friendName }) {
                        friends.add(
                            FriendItem(
                                name = friendName,
                                subtitle = "Добавлен в друзья по QR",
                                hat = CountryHat.VIETNAM
                            )
                        )
                    }
                    currentRoute = AppRoute.HOME
                }
            )
        }
    }
}
