# Estado del Proyecto — Atmos Alert

Documento resumen sobre lo que **ya está implementado** en el repositorio y lo que **falta o conviene completar** para llevar la aplicación a una versión funcional completa.

---

## 1. ¿Qué lleva el proyecto actualmente?

### 1.1 Configuración base y stack técnico
- **Aplicación Android nativa** (`com.example.atmosalert`) configurada en [`app/build.gradle.kts`](app/build.gradle.kts) y [`gradle/libs.versions.toml`](gradle/libs.versions.toml):
  - **Lenguaje y compilación:** Kotlin `2.2.10`, AGP `9.5.3`, Java 11, `minSdk = 29`, `compileSdk = 37`, `targetSdk = 37`.
  - **UI:** Jetpack Compose (BOM `2026.02.01`) + Material 3, con `enableEdgeToEdge()` en [`MainActivity.kt`](app/src/main/java/com/example/atmosalert/MainActivity.kt) y `windowSoftInputMode="adjustResize"` en [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml).
  - **Red local habilitada:** permiso `INTERNET` y [`network_security_config.xml`](app/src/main/res/xml/network_security_config.xml) permitiendo tráfico HTTP sin cifrar (`cleartext`) exclusivamente hacia `10.0.2.2`, `localhost` y `127.0.0.1` para desarrollo.
  - **Recursos e ícono:** ícono de lanzamiento configurado en `mipmap-*` y `ic_launcher-playstore.png`.

### 1.2 Sistema de diseño y componentes UI
- **Tema y paleta (`ui/theme/`):**
  - [`Color.kt`](app/src/main/java/com/example/atmosalert/ui/theme/Color.kt): tonos azul petróleo (`AtmosTealPrimary`, `AtmosTealDark`, `AtmosTealDeepest`), acento ámbar (`AtmosAccentAmber`) y neutros claros (`PureWhite`, `SurfaceLight`, `SurfaceMuted`, `TextDark`, `OutlineSubtle`).
  - [`Theme.kt`](app/src/main/java/com/example/atmosalert/ui/theme/Theme.kt) y [`Type.kt`](app/src/main/java/com/example/atmosalert/ui/theme/Type.kt): esquemas claro/oscuro (`AtmosAlertTheme`) y escala tipográfica (`AtmosTypography`).
- **Componentes reutilizables (`ui/components/`):**
  - [`AtmosBackground.kt`](app/src/main/java/com/example/atmosalert/ui/components/AtmosBackground.kt): modificador `atmosGlowBackground()` con degradado vertical y halos radiales difuminados.
  - [`OnboardingIllustrations.kt`](app/src/main/java/com/example/atmosalert/ui/components/OnboardingIllustrations.kt): ilustraciones vectoriales dibujadas en `Canvas` para las 3 escenas (`FORECAST`, `ALERTS`, `PLANNER`).
  - [`OnboardingComponents.kt`](app/src/main/java/com/example/atmosalert/ui/components/OnboardingComponents.kt): barra superior de marca (`AtmosTopBrandBar`), indicador de páginas (`OnboardingPagerIndicator`) y acciones inferiores (`OnboardingBottomActions`).

### 1.3 Flujo de Onboarding
- [`OnboardingScreen.kt`](app/src/main/java/com/example/atmosalert/ui/screens/onboarding/OnboardingScreen.kt) y [`OnboardingUiState.kt`](app/src/main/java/com/example/atmosalert/ui/screens/onboarding/OnboardingUiState.kt):
  - Carrusel horizontal (`HorizontalPager`) de 3 pantallas en español (*Pronóstico claro al instante*, *Alertas en tiempo real*, *Planifica tus actividades*).
  - Botón superior *"Saltar"*, indicadores de página, botón *"Siguiente →"* / *"Comenzar →"* y enlace directo a iniciar sesión en la última página.

### 1.4 Navegación (`navigation/`)
- [`AppNavGraph.kt`](app/src/main/java/com/example/atmosalert/navigation/AppNavGraph.kt):
  - Define las rutas `AppRoute.Onboarding`, `AppRoute.Login`, `AppRoute.SignUp` y `AppRoute.Session`.
  - Instancia `AuthViewModel` mediante `AuthViewModel.factory(context)` y observa `uiState`.
  - Muestra un indicador de carga mientras valida si existe una sesión guardada (`isCheckingSession`).
  - Redirige automáticamente a `AppRoute.Session` cuando `isAuthenticated` pasa a `true`, y regresa a `AppRoute.Login` al cerrar sesión o expirar.

### 1.5 Módulo completo de Autenticación
- **Pantallas (`ui/screens/auth/`):**
  - [`LoginScreen.kt`](app/src/main/java/com/example/atmosalert/ui/screens/auth/LoginScreen.kt): correo, contraseña con toggle de visibilidad, checkbox *"Recordarme"*, enlace *"¿Olvidaste tu contraseña?"*, banner de error, indicador de carga, botón volver y enlace a registro.
  - [`SignUpScreen.kt`](app/src/main/java/com/example/atmosalert/ui/screens/auth/SignUpScreen.kt): correo, contraseña, confirmación de contraseña, toggles de visibilidad, aceptación de términos y políticas de privacidad, enlaces *"Saltar"* e *"Iniciar sesión"*, banner de error y estado de carga.
  - [`AuthSessionScreen.kt`](app/src/main/java/com/example/atmosalert/ui/screens/auth/AuthSessionScreen.kt): pantalla provisional post-login que muestra `email`, `name` e `id` del usuario, permite verificar la sesión contra `/api/auth/yo` y cerrar sesión.
- **Estado y validaciones (`AuthViewModel.kt`):**
  - [`AuthViewModel.kt`](app/src/main/java/com/example/atmosalert/ui/screens/auth/AuthViewModel.kt): validación local de correo (`Patterns.EMAIL_ADDRESS`), contraseña mínima de 8 caracteres en registro, coincidencia de contraseñas y aceptación de términos; manejo reactivo de `AuthUiState` (`restoreSession`, `login`, `register`, `refreshCurrentUser`, `logout`, `clearError`).
- **Cliente HTTP y configuración de red (`data/remote/`):**
  - [`AuthApiConfig.kt`](app/src/main/java/com/example/atmosalert/data/remote/AuthApiConfig.kt): resuelve automáticamente `http://10.0.2.2:5080` en emulador Android y `http://localhost:5080` en dispositivo físico (con `customBaseUrl` sobrescribible) y expone logging de diagnóstico (`AuthLog`).
  - [`AuthApiService.kt`](app/src/main/java/com/example/atmosalert/data/remote/AuthApiService.kt) y [`AuthDtos.kt`](app/src/main/java/com/example/atmosalert/data/remote/AuthDtos.kt): implementación `HttpAuthApiService` con `HttpURLConnection` (timeouts de 15 s) para:
    - `POST api/auth/registro`
    - `POST api/auth/login`
    - `GET api/auth/yo` (Bearer JWT)
  - Parsing flexible de JSON (soporta envoltorios `data`, `user`/`usuario`, claves `token`/`access_token`/`accessToken`/`jwt` y mensajes de error en `detail`/`message`/`mensaje`/`error`/`errors`).
- **Repositorio y modelos (`data/repository/` y `data/model/`):**
  - [`AuthRepository.kt`](app/src/main/java/com/example/atmosalert/data/repository/AuthRepository.kt) y [`AuthModels.kt`](app/src/main/java/com/example/atmosalert/data/model/AuthModels.kt): resultados tipados (`AuthResult.Success` y `AuthResult.Error`: `InvalidCredentials`, `SessionExpired`, `NetworkError`, `ServerError`).
  - Si `register()` no recibe token en la respuesta, intenta `login()` automáticamente; si no recibe datos del usuario, consulta `getCurrentUser()`.
  - Si `getCurrentUser()` responde HTTP `401`, limpia el token guardado.
  - Traduce errores de red (`ConnectException`, `SocketTimeoutException`, `UnknownHostException`) en mensajes con la URL destino y la causa.
- **Almacenamiento seguro de JWT (`data/auth/`):**
  - [`TokenStorage.kt`](app/src/main/java/com/example/atmosalert/data/auth/TokenStorage.kt): `SecureTokenStorage` cifra el JWT con **AES-256-GCM** usando una clave en **Android Keystore** (`atmos_alert_jwt_key`) y guarda el cifrado + IV en `SharedPreferences`. Si `persist = false` (*Recordarme* desmarcado), mantiene el token únicamente en memoria. Incluye `InMemoryTokenStorage` para pruebas.

### 1.6 Base inicial (stubs) de Clima
- [`WeatherForecast.kt`](app/src/main/java/com/example/atmosalert/data/model/WeatherForecast.kt), [`WeatherDto.kt`](app/src/main/java/com/example/atmosalert/data/remote/WeatherDto.kt), [`WeatherApiService.kt`](app/src/main/java/com/example/atmosalert/data/remote/WeatherApiService.kt) y [`WeatherRepository.kt`](app/src/main/java/com/example/atmosalert/data/repository/WeatherRepository.kt):
  - Estructuras base para el dominio meteorológico (`locationName`, `temperatureCelsius`, `condition`, `humidityPercent`, `windSpeedKmh`), aún sin implementación HTTP ni conexión a UI.

### 1.7 Pruebas existentes
- [`AuthRepositoryTest.kt`](app/src/test/java/com/example/atmosalert/data/repository/AuthRepositoryTest.kt): 7 pruebas unitarias JVM con `FakeAuthApiService` e `InMemoryTokenStorage` cubriendo normalización de URLs, login, error 401, fallback de registro a login, expiración de sesión y errores de red/timeout.
- [`ExampleUnitTest.kt`](app/src/test/java/com/example/atmosalert/ExampleUnitTest.kt) y [`ExampleInstrumentedTest.kt`](app/src/androidTest/java/com/example/atmosalert/ExampleInstrumentedTest.kt): plantillas iniciales de Android.

---

## 2. ¿Qué le falta al proyecto?

### 2.1 Funcionalidades principales de negocio (aún sin implementar)
1. **Pantalla principal / Dashboard de clima:**
   - Sustituir o evolucionar [`AuthSessionScreen.kt`](app/src/main/java/com/example/atmosalert/ui/screens/auth/AuthSessionScreen.kt) hacia el Home real de Atmos Alert (clima actual, pronóstico por hora, pronóstico extendido por días, sensación térmica, UV, precipitación, etc.).
2. **Integración real de la API del clima:**
   - Implementar [`WeatherApiService.kt`](app/src/main/java/com/example/atmosalert/data/remote/WeatherApiService.kt) contra el backend propio o proveedor meteorológico (OpenWeather, WeatherAPI, etc.) y ampliar `WeatherDto` / `WeatherForecast` para pronósticos por hora/día y alertas.
3. **Alertas meteorológicas en tiempo real y notificaciones:**
   - Pantalla y gestión de alertas (lluvia, tormentas, umbrales personalizados).
   - Permiso `POST_NOTIFICATIONS` (Android 13+), creación de canales de notificación y mecanismo de recepción/consulta (Firebase Cloud Messaging o `WorkManager` periódico).
4. **Ubicaciones guardadas y geolocalización:**
   - Permisos `ACCESS_COARSE_LOCATION` / `ACCESS_FINE_LOCATION` para detectar la ubicación actual.
   - Búsqueda de ciudades, guardado de lugares favoritos (local o sincronizado con el backend) y selector de ubicación.
5. **Planificador de actividades:**
   - Prometido en la tercera pantalla del onboarding (*"Planifica tus actividades"*), pero aún sin diseño de dominio, reglas de recomendación climática ni pantallas.

### 2.2 Cabos sueltos detectados en el flujo actual
1. **Botones/enlaces de UI sin acción conectada en [`AppNavGraph.kt`](app/src/main/java/com/example/atmosalert/navigation/AppNavGraph.kt):**
   - `onForgotPasswordClick` en `LoginScreen` no tiene implementación ni pantalla/flujo de recuperación de contraseña.
   - `onSkipClick` en `SignUpScreen` no está conectado (no hay todavía una pantalla principal accesible como invitado sin cuenta).
   - `onTermsClick` en `SignUpScreen` no abre ningún diálogo o pantalla con los términos y política de privacidad.
2. **Persistencia de "Onboarding visto" y navegación Back:**
   - Actualmente `AppNavGraph` arranca siempre en `AppRoute.Onboarding` cuando no hay sesión guardada; falta guardar en preferencias si el usuario ya completó o saltó el onboarding para ir directo a `Login` o al Home.
   - Al navegar con `currentRoute`, no hay `BackHandler` para manejar el botón/gesto *Atrás* de Android entre `SignUp` -> `Login` -> `Onboarding`.
3. **Manejo del fallo de red al restaurar sesión:**
   - Si el usuario tiene un token guardado pero al abrir la app no hay conexión con el servidor, `AuthViewModel.restoreSession()` deja `isAuthenticated = false` y asigna `errorMessage`; como `AppNavGraph` inicia en `Onboarding`, ese error no se muestra inmediatamente en Onboarding sino recién al entrar a `Login`. Conviene ofrecer reintento o un flujo offline/caché.

### 2.3 Arquitectura, red y configuración para producción
1. **Configuración de URL por entorno (`debug` vs `release`):**
   - [`AuthApiConfig.kt`](app/src/main/java/com/example/atmosalert/data/remote/AuthApiConfig.kt) apunta por defecto a puerto local `5080` (`10.0.2.2` o `localhost`). En un dispositivo físico sin `adb reverse tcp:5080 tcp:5080`, `localhost` apunta al propio teléfono. Conviene parametrizar `BASE_URL` vía `BuildConfig` / `buildTypes` o `productFlavors`, y usar HTTPS en producción.
2. **Gestión de sesión avanzada:**
   - En `AuthRepository.register()` la persistencia del token está fija en `persist = true`.
   - No existe todavía soporte para `refresh_token` ni renovación silenciosa de JWT.
3. **Dependencias y estructura escalable:**
   - [`README.md`](README.md) menciona `Navigation Compose`, pero la librería `androidx.navigation:navigation-compose` aún no está agregada en [`gradle/libs.versions.toml`](gradle/libs.versions.toml); cuando crezcan las pantallas (Home, Detalle, Alertas, Lugares, Ajustes) convendrá adoptarla junto con una barra de navegación inferior (`NavigationBar`).
   - Falta persistencia local (`DataStore` para preferencias/onboarding/unidades y `Room` si se requiere caché offline de pronósticos y lugares).
   - Sin inyección de dependencias (Hilt/Koin o un `AppContainer` centralizado) más allá de `AuthViewModel.factory`.
   - Textos de la interfaz están escritos directamente en los composables en lugar de centralizarse en [`strings.xml`](app/src/main/res/values/strings.xml) (importante si se desea multilenguaje o mejor mantenimiento).

### 2.4 Pruebas, calidad e higiene del repositorio
- **Pruebas faltantes:**
  - Tests unitarios para `AuthViewModel`, `HttpAuthApiService` (parsing JSON y manejo de errores HTTP), `SecureTokenStorage` y `WeatherRepository`.
  - Tests de UI en Compose (`ui-test-junit4`) para Onboarding, Login, SignUp y Session.
- **Documentación y control de versiones:**
  - [`README.md`](README.md) está desactualizado (no refleja el flujo de registro, sesión, `AuthViewModel` ni `TokenStorage`) y tiene su último bloque de código abierto sin cerrar en la línea 39.
  - Conviene definir si `.idea/deploymentTargetSelector.xml` debe seguir versionado en Git o ignorarse en `.gitignore` para evitar cambios ruidosos por dispositivo local.
