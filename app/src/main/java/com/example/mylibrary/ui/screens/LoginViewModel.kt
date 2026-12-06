package com.example.mylibrary.ui.screens

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mylibrary.R
import com.example.mylibrary.data.repository.AuthRepository
import com.example.mylibrary.data.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val showErrors: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val authError: Int? = null,
    val loggedIn: Boolean = false
) {
    @get:StringRes val emailError: Int? get() = when {
        !showErrors -> null
        email.isBlank() -> R.string.error_required
        !isValidEmail(email) -> R.string.error_invalid_email
        else -> null
    }
    @get:StringRes val passwordError: Int? get() = if (showErrors && password.isBlank()) R.string.error_required else null
}

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, authError = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, authError = null) }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!isValidEmail(state.email) || state.password.isBlank()) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            when (val result = authRepository.login(state.email, state.password)) {
                AuthResult.Success -> _uiState.update { it.copy(isLoading = false, loggedIn = true) }
                is AuthResult.Error -> _uiState.update { it.copy(isLoading = false, authError = result.message) }
            }
        }
    }
}
