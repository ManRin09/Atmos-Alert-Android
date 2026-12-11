package com.example.atmosalert.ui.screens.auth

import android.content.Context
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.atmosalert.data.auth.SecureTokenStorage
import com.example.atmosalert.data.model.AuthResult
import com.example.atmosalert.data.model.AuthUser
import com.example.atmosalert.data.remote.AuthLog
import com.example.atmosalert.data.remote.HttpAuthApiService
import com.example.atmosalert.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isCheckingSession: Boolean = false,
    val isAuthenticated: Boolean = false,
    val currentUser: AuthUser? = null,
    val errorMessage: String? = null,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuthUiState(isCheckingSession = authRepository.hasSavedToken()),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        if (authRepository.hasSavedToken()) {
            restoreSession()
        }
    }

    fun restoreSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingSession = true, errorMessage = null) }
            when (val result = authRepository.getCurrentUser()) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        isAuthenticated = true,
                        currentUser = result.data,
                        errorMessage = null,
                    )
                }

                is AuthResult.Error.SessionExpired -> _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        isAuthenticated = false,
                        currentUser = null,
                        errorMessage = result.message,
                    )
                }

                is AuthResult.Error -> _uiState.update {
                    it.copy(
                        isCheckingSession = false,
                        isAuthenticated = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }

    fun login(
        email: String,
        password: String,
        rememberMe: Boolean,
    ) {
        val cleanEmail = email.trim()
        val validationError = validateLoginInput(cleanEmail, password)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            AuthLog.d(TAG, "login() started for email=$cleanEmail")
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.login(cleanEmail, password, rememberMe)) {
                is AuthResult.Success -> {
                    AuthLog.d(TAG, "login() succeeded for user=${result.data.user?.email}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = result.data.user,
                            errorMessage = null,
                        )
                    }
                }

                is AuthResult.Error -> {
                    AuthLog.e(TAG, "login() failed (${result.javaClass.simpleName}): ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun register(
        email: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
    ) {
        val cleanEmail = email.trim()
        val validationError = validateRegisterInput(
            email = cleanEmail,
            password = password,
            confirmPassword = confirmPassword,
            acceptedTerms = acceptedTerms,
        )
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        viewModelScope.launch {
            AuthLog.d(TAG, "register() started for email=$cleanEmail")
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.register(cleanEmail, password)) {
                is AuthResult.Success -> {
                    AuthLog.d(TAG, "register() succeeded for user=${result.data.user?.email}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            currentUser = result.data.user,
                            errorMessage = null,
                        )
                    }
                }

                is AuthResult.Error -> {
                    AuthLog.e(TAG, "register() failed (${result.javaClass.simpleName}): ${result.message}")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = false,
                            errorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun refreshCurrentUser() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.getCurrentUser()) {
                is AuthResult.Success -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        currentUser = result.data,
                        errorMessage = null,
                    )
                }

                is AuthResult.Error.SessionExpired -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        isAuthenticated = false,
                        currentUser = null,
                        errorMessage = result.message,
                    )
                }

                is AuthResult.Error -> _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.message,
                    )
                }
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.update {
            AuthUiState(isAuthenticated = false)
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun validateLoginInput(email: String, password: String): String? = when {
        email.isBlank() -> "Ingresa tu correo electrónico."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Ingresa un correo electrónico válido."
        password.isBlank() -> "Ingresa tu contraseña."
        else -> null
    }

    private fun validateRegisterInput(
        email: String,
        password: String,
        confirmPassword: String,
        acceptedTerms: Boolean,
    ): String? = when {
        email.isBlank() -> "Ingresa tu correo electrónico."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Ingresa un correo electrónico válido."
        password.length < 8 -> "La contraseña debe tener al menos 8 caracteres."
        password != confirmPassword -> "Las contraseñas no coinciden."
        !acceptedTerms -> "Debes aceptar los términos y políticas de privacidad."
        else -> null
    }

    companion object {
        private const val TAG = "AuthViewModel"

        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repository = AuthRepository(
                        apiService = HttpAuthApiService(),
                        tokenStorage = SecureTokenStorage(appContext),
                    )
                    return AuthViewModel(repository) as T
                }
            }
        }
    }
}
