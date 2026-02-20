package com.example.vempinkai.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vempinkai.data.repositories.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState (
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val success: String? = null,
    val email: String = "",
)

class AuthViewModel(private val authRepository: AuthRepository = AuthRepository()) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        val isLoggedIn = authRepository.isLoggedIn()
        _uiState.value = _uiState.value.copy(
            isLoggedIn = isLoggedIn,
            email = authRepository.currentUser?.email ?: ""
        )
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            authRepository.login(email, password)
                .onSuccess { user ->
                    if (!authRepository.isEmailVerified()) {
                        authRepository.logout()
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Please verify your email",
                            success = null, // Clear previous successes
                        )
                        return@onSuccess
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        email = user.email ?: ""
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Login Failed",
                        success = null, // Clear previous successes
                    )
                }
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            authRepository.signUp(email, password)
                .onSuccess { user ->
                    authRepository.logout() // Required to verify then manual login!
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        success = "Sign Up successfully, please verify your email before Login.",
                        error = null,  // Clear previous errors
                    )
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "SignUp Failed",
                        success = null, // Clear previous successes
                    )
                }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState() // Reset state
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, success = null)
    }
}