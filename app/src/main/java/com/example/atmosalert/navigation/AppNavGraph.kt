package com.example.atmosalert.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.example.atmosalert.ui.components.atmosGlowBackground
import com.example.atmosalert.ui.screens.auth.AuthSessionScreen
import com.example.atmosalert.ui.screens.auth.AuthViewModel
import com.example.atmosalert.ui.screens.auth.LoginScreen
import com.example.atmosalert.ui.screens.auth.SignUpScreen
import com.example.atmosalert.ui.screens.onboarding.OnboardingScreen
import com.example.atmosalert.ui.theme.PureWhite

enum class AppRoute {
    Onboarding,
    Login,
    SignUp,
    Session,
}

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    startDestination: AppRoute = AppRoute.Onboarding,
) {
    val context = LocalContext.current
    val authViewModel = remember(context) {
        val owner = context as ViewModelStoreOwner
        ViewModelProvider(owner, AuthViewModel.factory(context))[AuthViewModel::class.java]
    }
    val authState by authViewModel.uiState.collectAsState()
    var currentRoute by rememberSaveable { mutableStateOf(startDestination) }

    LaunchedEffect(authState.isAuthenticated, authState.isCheckingSession) {
        if (authState.isCheckingSession) return@LaunchedEffect
        if (authState.isAuthenticated) {
            currentRoute = AppRoute.Session
        } else if (currentRoute == AppRoute.Session) {
            currentRoute = AppRoute.Login
        }
    }

    if (authState.isCheckingSession) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .atmosGlowBackground(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = PureWhite)
        }
        return
    }

    when (currentRoute) {
        AppRoute.Onboarding -> OnboardingScreen(
            onSkip = { currentRoute = AppRoute.Login },
            onFinish = { currentRoute = AppRoute.Login },
            modifier = modifier,
        )

        AppRoute.Login -> LoginScreen(
            modifier = modifier,
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage,
            onLoginClick = { email, password, rememberMe ->
                authViewModel.login(email = email, password = password, rememberMe = rememberMe)
            },
            onBackClick = {
                authViewModel.clearError()
                currentRoute = AppRoute.Onboarding
            },
            onCreateAccountClick = {
                authViewModel.clearError()
                currentRoute = AppRoute.SignUp
            },
            onClearError = authViewModel::clearError,
        )

        AppRoute.SignUp -> SignUpScreen(
            modifier = modifier,
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage,
            onRegisterClick = { email, password, confirmPassword, acceptedTerms ->
                authViewModel.register(
                    email = email,
                    password = password,
                    confirmPassword = confirmPassword,
                    acceptedTerms = acceptedTerms,
                )
            },
            onBackClick = {
                authViewModel.clearError()
                currentRoute = AppRoute.Login
            },
            onLoginClick = {
                authViewModel.clearError()
                currentRoute = AppRoute.Login
            },
            onClearError = authViewModel::clearError,
        )

        AppRoute.Session -> AuthSessionScreen(
            user = authState.currentUser,
            isLoading = authState.isLoading,
            errorMessage = authState.errorMessage,
            onRefreshSessionClick = authViewModel::refreshCurrentUser,
            onLogoutClick = {
                authViewModel.logout()
                currentRoute = AppRoute.Login
            },
            modifier = modifier,
        )
    }
}
