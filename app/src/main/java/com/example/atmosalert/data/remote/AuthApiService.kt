package com.example.atmosalert.data.remote

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class AuthHttpException(
    val statusCode: Int,
    override val message: String,
) : IOException(message)

interface AuthApiService {
    suspend fun register(request: AuthCredentialsRequestDto): AuthResponseDto
    suspend fun login(request: AuthCredentialsRequestDto): AuthResponseDto
    suspend fun getCurrentUser(token: String): UserDto
}

class HttpAuthApiService(
    private val baseUrlProvider: () -> String = { AuthApiConfig.resolveBaseUrl() },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val connectTimeoutMs: Int = 15_000,
    private val readTimeoutMs: Int = 15_000,
) : AuthApiService {

    override suspend fun register(request: AuthCredentialsRequestDto): AuthResponseDto =
        withContext(ioDispatcher) {
            val payload = JSONObject()
                .put("email", request.email)
                .put("password", request.password)
                .toString()

            val body = executeRequest(
                path = "api/auth/registro",
                method = "POST",
                jsonBody = payload,
            )
            parseAuthResponse(body)
        }

    override suspend fun login(request: AuthCredentialsRequestDto): AuthResponseDto =
        withContext(ioDispatcher) {
            val payload = JSONObject()
                .put("email", request.email)
                .put("password", request.password)
                .toString()

            val body = executeRequest(
                path = "api/auth/login",
                method = "POST",
                jsonBody = payload,
            )
            parseAuthResponse(body)
        }

    override suspend fun getCurrentUser(token: String): UserDto =
        withContext(ioDispatcher) {
            val body = executeRequest(
                path = "api/auth/yo",
                method = "GET",
                bearerToken = token,
            )
            parseUserResponse(body)
        }

    private fun executeRequest(
        path: String,
        method: String,
        jsonBody: String? = null,
        bearerToken: String? = null,
    ): String {
        val baseUrl = baseUrlProvider().trim().trimEnd('/')
        val fullUrl = AuthApiConfig.buildUrl(endpoint = path, baseUrl = baseUrl)
        val bodyBytes = jsonBody?.toByteArray(Charsets.UTF_8)

        AuthLog.d(
            TAG,
            "HTTP $method $fullUrl (baseUrl=$baseUrl, connectTimeout=${connectTimeoutMs}ms, " +
                "readTimeout=${readTimeoutMs}ms, payloadBytes=${bodyBytes?.size ?: 0}, " +
                "hasToken=${!bearerToken.isNullOrBlank()})",
        )

        val connection = (URL(fullUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = connectTimeoutMs
            readTimeout = readTimeoutMs
            useCaches = false
            setRequestProperty("Accept", "application/json")
            if (!bearerToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $bearerToken")
            }
            if (bodyBytes != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setFixedLengthStreamingMode(bodyBytes.size)
            }
        }

        return try {
            if (bodyBytes != null) {
                connection.outputStream.use { stream ->
                    stream.write(bodyBytes)
                    stream.flush()
                }
            }

            val statusCode = connection.responseCode
            val responseText = readBody(connection, isSuccess = statusCode in 200..299)
            AuthLog.d(TAG, "HTTP $method $fullUrl -> status=$statusCode, bodyLength=${responseText.length}")

            if (statusCode in 200..299) {
                responseText
            } else {
                val errorMessage = extractErrorMessage(responseText)
                    .ifBlank { defaultMessageForStatus(statusCode) }
                AuthLog.e(TAG, "HTTP $method $fullUrl failed with status=$statusCode: $errorMessage")
                throw AuthHttpException(statusCode = statusCode, message = errorMessage)
            }
        } catch (e: AuthHttpException) {
            throw e
        } catch (e: IOException) {
            AuthLog.e(
                TAG,
                "Network/IO failure on $method $fullUrl (${e.javaClass.simpleName}): ${e.message}",
                e,
            )
            throw e
        } catch (e: JSONException) {
            AuthLog.e(TAG, "JSON error on $method $fullUrl: ${e.message}", e)
            throw e
        } catch (e: Exception) {
            AuthLog.e(
                TAG,
                "Unexpected error on $method $fullUrl (${e.javaClass.simpleName}): ${e.message}",
                e,
            )
            throw e
        } finally {
            connection.disconnect()
        }
    }

    private fun readBody(connection: HttpURLConnection, isSuccess: Boolean): String {
        val stream = if (isSuccess) connection.inputStream else (connection.errorStream ?: connection.inputStream)
        return stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
    }

    private fun parseAuthResponse(rawJson: String): AuthResponseDto {
        if (rawJson.isBlank()) return AuthResponseDto()
        return try {
            val root = JSONObject(rawJson)
            val container = root.optJSONObject("data") ?: root

            val token = listOf("token", "access_token", "accessToken", "jwt")
                .firstNotNullOfOrNull { key ->
                    container.optNonBlankString(key) ?: root.optNonBlankString(key)
                }
                .orEmpty()

            val userObj = container.optJSONObject("user")
                ?: container.optJSONObject("usuario")
                ?: root.optJSONObject("user")
                ?: root.optJSONObject("usuario")
                ?: container.takeIf { it.has("email") || it.has("correo") || it.has("id") || it.has("_id") }

            val user = userObj?.toUserDto()
            val message = container.optNonBlankString("message")
                ?: container.optNonBlankString("mensaje")
                ?: root.optNonBlankString("message")
                ?: root.optNonBlankString("mensaje")

            AuthResponseDto(
                token = token,
                user = user,
                message = message,
            )
        } catch (e: JSONException) {
            AuthLog.e(TAG, "Failed to parse auth response JSON: ${e.message}", e)
            throw e
        }
    }

    private fun parseUserResponse(rawJson: String): UserDto {
        if (rawJson.isBlank()) return UserDto()
        return try {
            val root = JSONObject(rawJson)
            val container = root.optJSONObject("user")
                ?: root.optJSONObject("usuario")
                ?: root.optJSONObject("data")?.let { dataObj ->
                    dataObj.optJSONObject("user") ?: dataObj.optJSONObject("usuario") ?: dataObj
                }
                ?: root
            container.toUserDto()
        } catch (e: JSONException) {
            AuthLog.e(TAG, "Failed to parse user response JSON: ${e.message}", e)
            throw e
        }
    }

    private fun JSONObject.toUserDto(): UserDto {
        val id = optNonBlankString("id")
            ?: optNonBlankString("_id")
            ?: optNonBlankString("userId")
            ?: opt("id")?.toString()?.takeUnless { it == "null" }
            ?: ""
        val email = optNonBlankString("email")
            ?: optNonBlankString("correo")
            ?: ""
        val name = optNonBlankString("name")
            ?: optNonBlankString("nombre")
        return UserDto(id = id, email = email, name = name)
    }

    private fun extractErrorMessage(rawJson: String): String {
        if (rawJson.isBlank()) return ""
        return try {
            val json = JSONObject(rawJson)
            val direct = listOf("detail", "message", "mensaje", "error")
                .firstNotNullOfOrNull { json.optNonBlankString(it) }
            if (!direct.isNullOrBlank()) return direct

            val validationMessage = json.optJSONObject("errors")?.let { errorsObj ->
                val keys = errorsObj.keys()
                buildList {
                    while (keys.hasNext()) {
                        val key = keys.next()
                        val arr = errorsObj.optJSONArray(key)
                        if (arr != null && arr.length() > 0) {
                            add(arr.optString(0))
                        } else {
                            errorsObj.optNonBlankString(key)?.let { add(it) }
                        }
                    }
                }.firstOrNull { it.isNotBlank() }
            }
            if (!validationMessage.isNullOrBlank()) return validationMessage

            json.optNonBlankString("title").orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun JSONObject.optNonBlankString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val value = optString(key, "").trim()
        return value.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
    }

    private fun defaultMessageForStatus(statusCode: Int): String = when (statusCode) {
        400 -> "Datos inválidos. Verifica tu correo y contraseña."
        401 -> "Credenciales inválidas o sesión expirada."
        403 -> "No tienes permiso para realizar esta acción."
        409 -> "Este correo ya está registrado."
        422 -> "Revisa el formato del correo y la contraseña."
        in 500..599 -> "Error del servidor ($statusCode). Intenta más tarde."
        else -> "Error de autenticación ($statusCode)."
    }

    private companion object {
        const val TAG = "AuthApiService"
    }
}
