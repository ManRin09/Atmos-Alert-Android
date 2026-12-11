package com.example.atmosalert.data.model

data class AuthUser(
    val id: String,
    val email: String,
    val name: String? = null,
)

data class AuthSession(
    val token: String,
    val user: AuthUser? = null,
)

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>

    sealed interface Error : AuthResult<Nothing> {
        val message: String

        data class InvalidCredentials(override val message: String) : Error
        data class SessionExpired(override val message: String) : Error
        data class NetworkError(override val message: String) : Error
        data class ServerError(
            val statusCode: Int,
            override val message: String,
        ) : Error
    }
}
