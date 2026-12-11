package com.example.atmosalert.data.repository

import com.example.atmosalert.data.auth.TokenStorage
import com.example.atmosalert.data.model.AuthResult
import com.example.atmosalert.data.model.AuthSession
import com.example.atmosalert.data.model.AuthUser
import com.example.atmosalert.data.remote.AuthApiConfig
import com.example.atmosalert.data.remote.AuthApiService
import com.example.atmosalert.data.remote.AuthCredentialsRequestDto
import com.example.atmosalert.data.remote.AuthHttpException
import com.example.atmosalert.data.remote.AuthLog
import com.example.atmosalert.data.remote.UserDto
import org.json.JSONException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AuthRepository(
    private val apiService: AuthApiService,
    private val tokenStorage: TokenStorage,
    private val baseUrlProvider: () -> String = { AuthApiConfig.resolveBaseUrl() },
) {
    suspend fun register(
        email: String,
        password: String,
    ): AuthResult<AuthSession> {
        val cleanEmail = email.trim()
        val targetBaseUrl = safeBaseUrl()
        AuthLog.d(TAG, "register() -> baseUrl=$targetBaseUrl")
        return try {
            val request = AuthCredentialsRequestDto(email = cleanEmail, password = password)
            val response = apiService.register(request)
            val token = response.token.ifBlank {
                apiService.login(request).token
            }
            if (token.isBlank()) {
                AuthLog.e(TAG, "register() failed: server returned empty token")
                return AuthResult.Error.ServerError(
                    statusCode = 500,
                    message = "El servidor no devolvió un token de sesión.",
                )
            }

            tokenStorage.saveToken(token = token, persist = true)
            val user = response.user?.toDomain() ?: fetchUserSafely(token, fallbackEmail = cleanEmail)
            AuthResult.Success(AuthSession(token = token, user = user))
        } catch (e: AuthHttpException) {
            AuthLog.e(TAG, "register() HTTP ${e.statusCode}: ${e.message}", e)
            mapAuthException(e, isSessionCheck = false)
        } catch (e: IOException) {
            AuthLog.e(TAG, "register() network error (${e.javaClass.simpleName}): ${e.message}", e)
            mapNetworkException(e, targetBaseUrl)
        } catch (e: JSONException) {
            AuthLog.e(TAG, "register() JSON serialization/parsing error: ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = "Error al procesar la respuesta del servidor: ${e.localizedMessage ?: "JSON inválido"}",
            )
        } catch (e: Exception) {
            AuthLog.e(TAG, "register() unexpected error (${e.javaClass.simpleName}): ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = e.localizedMessage ?: "Error inesperado al registrar la cuenta.",
            )
        }
    }

    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean = true,
    ): AuthResult<AuthSession> {
        val cleanEmail = email.trim()
        val targetBaseUrl = safeBaseUrl()
        AuthLog.d(TAG, "login() -> baseUrl=$targetBaseUrl")
        return try {
            val request = AuthCredentialsRequestDto(email = cleanEmail, password = password)
            val response = apiService.login(request)
            val token = response.token
            if (token.isBlank()) {
                AuthLog.e(TAG, "login() failed: server returned empty JWT token")
                return AuthResult.Error.ServerError(
                    statusCode = 500,
                    message = "El servidor no devolvió un token JWT válido.",
                )
            }

            tokenStorage.saveToken(token = token, persist = rememberMe)
            val user = response.user?.toDomain() ?: fetchUserSafely(token, fallbackEmail = cleanEmail)
            AuthResult.Success(AuthSession(token = token, user = user))
        } catch (e: AuthHttpException) {
            AuthLog.e(TAG, "login() HTTP ${e.statusCode}: ${e.message}", e)
            mapAuthException(e, isSessionCheck = false)
        } catch (e: IOException) {
            AuthLog.e(TAG, "login() network error (${e.javaClass.simpleName}): ${e.message}", e)
            mapNetworkException(e, targetBaseUrl)
        } catch (e: JSONException) {
            AuthLog.e(TAG, "login() JSON serialization/parsing error: ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = "Error al procesar la respuesta del servidor: ${e.localizedMessage ?: "JSON inválido"}",
            )
        } catch (e: Exception) {
            AuthLog.e(TAG, "login() unexpected error (${e.javaClass.simpleName}): ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = e.localizedMessage ?: "Error inesperado al iniciar sesión.",
            )
        }
    }

    suspend fun getCurrentUser(): AuthResult<AuthUser> {
        val token = tokenStorage.getToken()
        if (token.isNullOrBlank()) {
            return AuthResult.Error.SessionExpired("No hay una sesión activa.")
        }

        val targetBaseUrl = safeBaseUrl()
        AuthLog.d(TAG, "getCurrentUser() -> baseUrl=$targetBaseUrl")
        return try {
            val user = apiService.getCurrentUser(token).toDomain()
            AuthResult.Success(user)
        } catch (e: AuthHttpException) {
            AuthLog.e(TAG, "getCurrentUser() HTTP ${e.statusCode}: ${e.message}", e)
            if (e.statusCode == 401) {
                tokenStorage.clearToken()
            }
            mapAuthException(e, isSessionCheck = true)
        } catch (e: IOException) {
            AuthLog.e(TAG, "getCurrentUser() network error (${e.javaClass.simpleName}): ${e.message}", e)
            mapNetworkException(e, targetBaseUrl)
        } catch (e: JSONException) {
            AuthLog.e(TAG, "getCurrentUser() JSON parsing error: ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = "Error al leer los datos del usuario: ${e.localizedMessage ?: "JSON inválido"}",
            )
        } catch (e: Exception) {
            AuthLog.e(TAG, "getCurrentUser() unexpected error (${e.javaClass.simpleName}): ${e.message}", e)
            AuthResult.Error.ServerError(
                statusCode = 500,
                message = e.localizedMessage ?: "No se pudo obtener el perfil del usuario.",
            )
        }
    }

    fun hasSavedToken(): Boolean = !tokenStorage.getToken().isNullOrBlank()

    fun logout() {
        tokenStorage.clearToken()
    }

    private fun safeBaseUrl(): String = try {
        baseUrlProvider().trim().trimEnd('/')
    } catch (_: Throwable) {
        AuthApiConfig.EMULATOR_BASE_URL
    }

    private suspend fun fetchUserSafely(
        token: String,
        fallbackEmail: String,
    ): AuthUser = try {
        apiService.getCurrentUser(token).toDomain().let { user ->
            if (user.email.isBlank()) user.copy(email = fallbackEmail) else user
        }
    } catch (e: Exception) {
        AuthLog.e(TAG, "fetchUserSafely() fallback to email due to ${e.javaClass.simpleName}: ${e.message}", e)
        AuthUser(id = "", email = fallbackEmail)
    }

    private fun mapNetworkException(
        exception: IOException,
        targetBaseUrl: String,
    ): AuthResult.Error.NetworkError {
        val causeDetail = exception.localizedMessage?.takeIf { it.isNotBlank() }
            ?: exception.javaClass.simpleName
        val userMessage = when (exception) {
            is SocketTimeoutException ->
                "Tiempo de espera agotado al conectar con $targetBaseUrl ($causeDetail)."
            is ConnectException ->
                "No se pudo conectar con $targetBaseUrl ($causeDetail). Verifica que el backend esté activo."
            is UnknownHostException ->
                "No se pudo resolver el host de $targetBaseUrl ($causeDetail)."
            else ->
                "Error de red al conectar con $targetBaseUrl (${exception.javaClass.simpleName}: $causeDetail)."
        }
        return AuthResult.Error.NetworkError(userMessage)
    }

    private fun mapAuthException(
        exception: AuthHttpException,
        isSessionCheck: Boolean,
    ): AuthResult.Error = when (exception.statusCode) {
        401 -> if (isSessionCheck) {
            AuthResult.Error.SessionExpired("Tu sesión ha expirado. Inicia sesión nuevamente.")
        } else {
            AuthResult.Error.InvalidCredentials(
                exception.message.ifBlank { "Correo o contraseña incorrectos." },
            )
        }
        400, 422 -> AuthResult.Error.InvalidCredentials(exception.message)
        else -> AuthResult.Error.ServerError(
            statusCode = exception.statusCode,
            message = exception.message,
        )
    }

    private fun UserDto.toDomain(): AuthUser = AuthUser(
        id = id,
        email = email,
        name = name,
    )

    private companion object {
        const val TAG = "AuthRepository"
    }
}
