package com.example.atmosalert.ui.screens.onboarding

enum class OnboardingIllustration {
    FORECAST,
    ALERTS,
    PLANNER
}

data class OnboardingPage(
    val title: String,
    val subtitle: String,
    val illustration: OnboardingIllustration,
    val showSkip: Boolean,
    val primaryButtonText: String,
    val showLoginPrompt: Boolean = false
)

data class OnboardingUiState(
    val pages: List<OnboardingPage> = defaultOnboardingPages
)

val defaultOnboardingPages = listOf(
    OnboardingPage(
        title = "Pronóstico claro al instante.",
        subtitle = "Consulta el clima exacto de tu zona hora por hora sin complicaciones.",
        illustration = OnboardingIllustration.FORECAST,
        showSkip = true,
        primaryButtonText = "Siguiente →"
    ),
    OnboardingPage(
        title = "Alertas en tiempo real.",
        subtitle = "Recibe avisos tempranos de lluvia o tormenta antes de salir de casa.",
        illustration = OnboardingIllustration.ALERTS,
        showSkip = true,
        primaryButtonText = "Siguiente →"
    ),
    OnboardingPage(
        title = "Planifica tus actividades.",
        subtitle = "Guarda tus lugares favoritos y descubre el mejor día para tus planes.",
        illustration = OnboardingIllustration.PLANNER,
        showSkip = false,
        primaryButtonText = "Comenzar →",
        showLoginPrompt = true
    )
)