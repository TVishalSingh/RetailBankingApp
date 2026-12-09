package com.my.retailbankingapp.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.my.retailbankingapp.data.auth.AuthRepository
import com.my.retailbankingapp.data.session.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, usernameError = null, generalError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, generalError = null) }
    }

    fun login() {
        val current = _uiState.value
        val usernameError = if (current.username.isBlank()) "Username is required" else null
        val passwordError = if (current.password.isBlank()) "Password is required" else null

        if (usernameError != null || passwordError != null) {
            _uiState.update {
                it.copy(usernameError = usernameError, passwordError = passwordError)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null) }

        val result = authRepository.login(current.username.trim(), current.password)
        result.fold(
            onSuccess = {
                sessionManager.setLoggedIn(current.username.trim())
                _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = error.message ?: "Login failed. Please try again.",
                    )
                }
            },
        )
    }

    fun consumeLoginSuccess() {
        _uiState.update { it.copy(isLoginSuccessful = false) }
    }

    companion object {
        fun factory(
            authRepository: AuthRepository,
            sessionManager: SessionManager,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(authRepository, sessionManager) as T
            }
        }
    }
}
