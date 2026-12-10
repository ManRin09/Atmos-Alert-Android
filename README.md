# 🌦️ Atmos Alert

Aplicación móvil nativa para Android enfocada en pronósticos meteorológicos claros, alertas tempranas en tiempo real y planificación de actividades según el clima.

---

## ✨ Características principales

- **Onboarding interactivo:** carrusel introductorio con indicadores de estado e ilustraciones personalizadas.
- **Identidad visual oscura:** paleta en tonos azul petróleo (`#0B4F63` / `#073746`) con acentos en ámbar (`#FBBF24`) construida sobre Material 3.
- **Arquitectura modular:** separación clara entre capa de presentación (`ui`), navegación (`navigation`) y capa de datos (`data`).
- **Consumo de datos desacoplado:** estructura preparada para integrar servicios meteorológicos externos mediante repositorio.

---

## 🛠️ Stack tecnológico

- **Lenguaje:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navegación:** Navigation Compose (`AppNavGraph`)
- **Compilación:** Gradle (Kotlin DSL)

---

## 📂 Estructura del proyecto

```text
com.example.atmosalert
├── data
│   ├── model          # Modelos de dominio / UI (ej. WeatherForecast)
│   ├── remote         # Servicios HTTP y modelos de respuesta de API
│   └── repository     # Repositorios para gestión y mapeo de datos
├── navigation         # Grafo de navegación (AppNavGraph)
└── ui
    ├── components     # Componentes reutilizables (fondos, indicadores, ilustraciones)
    ├── screens
    │   ├── auth       # Pantalla de inicio de sesión (LoginScreen)
    │   └── onboarding # Flujo de bienvenida y estado (OnboardingScreen, OnboardingUiState)
    └── theme          # Sistema de diseño global (Color, Type, Theme)
