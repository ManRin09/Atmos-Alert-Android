package com.example.atmosalert.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.atmosalert.ui.screens.auth.LoginScreen
import com.example.atmosalert.ui.screens.onboarding.OnboardingScreen

enum class AppRoute {
    Onboarding,
    Login,
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    startDestination: AppRoute = AppRoute.Onboarding,
) {
    var currentRoute by rememberSaveable { mutableStateOf(startDestination) }

    when (currentRoute) {
        AppRoute.Onboarding -> OnboardingScreen(
            onSkip = { currentRoute = AppRoute.Login },
            onFinish = { currentRoute = AppRoute.Login },
            modifier = modifier,
        )
        AppRoute.Login -> LoginScreen(
            modifier = modifier,
            onBackClick = { currentRoute = AppRoute.Onboarding },
        )
    }
}
