package com.example.atmosalert.data.repository

import com.example.atmosalert.data.auth.InMemoryTokenStorage
import com.example.atmosalert.data.model.AuthResult
import com.example.atmosalert.data.remote.AuthApiConfig
import com.example.atmosalert.data.remote.AuthApiService
import com.example.atmosalert.data.remote.AuthCredentialsRequestDto
import com.example.atmosalert.data.remote.AuthHttpException
import com.example.atmosalert.data.remote.AuthResponseDto
import com.example.atmosalert.data.remote.UserDto
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException

class AuthRepositoryTest {

    @Test
    fun buildUrlNormalizesSlashesWithoutDoubleSlash() {
        assertEquals(
            "http://10.0.2.2:5080/api/auth/login",
            AuthApiConfig.buildUrl("/api/auth/login", "http://10.0.2.2:5080/"),
        )
        assertEquals(
            "http://10.0.2.2:5080/api/auth/registro",
            AuthApiConfig.buildUrl("api/auth/registro", "http://10.0.2.2:5080"),
        )
    }

    @Test
    fun loginSuccessPersistsTokenAndReturnsUser() = runBlocking {
        val storage = InMemoryTokenStorage()
        val api = FakeAuthApiService(
            loginHandler = { req ->
                AuthResponseDto(
                    token = "jwt-123",
                    user = UserDto(id = "u1", email = req.email, name = "Atmos User"),
                )
            },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.login("user@example.com", "secret123", rememberMe = true)

        assertTrue(result is AuthResult.Success)
        val session = (result as AuthResult.Success).data
        assertEquals("jwt-123", session.token)
        assertEquals("user@example.com", session.user?.email)
        assertEquals("jwt-123", storage.getToken())
    }

    @Test
    fun login401ReturnsInvalidCredentials() = runBlocking {
        val storage = InMemoryTokenStorage()
        val api = FakeAuthApiService(
            loginHandler = { throw AuthHttpException(401, "Credenciales inválidas") },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.login("user@example.com", "wrong")

        assertTrue(result is AuthResult.Error.InvalidCredentials)
        assertNull(storage.getToken())
    }

    @Test
    fun registerFallsBackToLoginWhenRegisterOmitsToken() = runBlocking {
        val storage = InMemoryTokenStorage()
        val api = FakeAuthApiService(
            registerHandler = { AuthResponseDto(token = "", message = "Creado") },
            loginHandler = { AuthResponseDto(token = "jwt-new") },
            currentUserHandler = { token ->
                assertEquals("jwt-new", token)
                UserDto(id = "u2", email = "nuevo@example.com")
            },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.register("nuevo@example.com", "secret123")

        assertTrue(result is AuthResult.Success)
        val session = (result as AuthResult.Success).data
        assertEquals("jwt-new", session.token)
        assertEquals("u2", session.user?.id)
        assertEquals("jwt-new", storage.getToken())
    }

    @Test
    fun getCurrentUser401ClearsTokenAndReturnsSessionExpired() = runBlocking {
        val storage = InMemoryTokenStorage().apply { saveToken("expired-jwt") }
        val api = FakeAuthApiService(
            currentUserHandler = { throw AuthHttpException(401, "Unauthorized") },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.getCurrentUser()

        assertTrue(result is AuthResult.Error.SessionExpired)
        assertFalse(repo.hasSavedToken())
        assertNull(storage.getToken())
    }

    @Test
    fun loginIOExceptionReturnsNetworkErrorWithBaseUrlAndCause() = runBlocking {
        val storage = InMemoryTokenStorage()
        val api = FakeAuthApiService(
            loginHandler = { throw ConnectException("Connection refused") },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.login("user@example.com", "secret123")

        assertTrue(result is AuthResult.Error.NetworkError)
        val message = (result as AuthResult.Error.NetworkError).message
        assertTrue(message.contains("http://10.0.2.2:5080"))
        assertTrue(message.contains("Connection refused"))
    }

    @Test
    fun loginTimeoutReturnsNetworkErrorWithTimeoutDetail() = runBlocking {
        val storage = InMemoryTokenStorage()
        val api = FakeAuthApiService(
            loginHandler = { throw SocketTimeoutException("connect timed out") },
        )
        val repo = AuthRepository(api, storage) { "http://10.0.2.2:5080" }

        val result = repo.login("user@example.com", "secret123")

        assertTrue(result is AuthResult.Error.NetworkError)
        val message = (result as AuthResult.Error.NetworkError).message
        assertTrue(message.contains("Tiempo de espera agotado"))
        assertTrue(message.contains("http://10.0.2.2:5080"))
    }

    private class FakeAuthApiService(
        private val registerHandler: suspend (AuthCredentialsRequestDto) -> AuthResponseDto = {
            AuthResponseDto()
        },
        private val loginHandler: suspend (AuthCredentialsRequestDto) -> AuthResponseDto = {
            AuthResponseDto()
        },
        private val currentUserHandler: suspend (String) -> UserDto = { UserDto() },
    ) : AuthApiService {
        override suspend fun register(request: AuthCredentialsRequestDto): AuthResponseDto =
            registerHandler(request)

        override suspend fun login(request: AuthCredentialsRequestDto): AuthResponseDto =
            loginHandler(request)

        override suspend fun getCurrentUser(token: String): UserDto =
            currentUserHandler(token)
    }
}
