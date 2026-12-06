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

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirm: String = "",
    val accepted: Boolean = false,
    val showErrors: Boolean = false,
    val isLoading: Boolean = false,
    @param:StringRes val authError: Int? = null,
    val registered: Boolean = false
) {
    @get:StringRes val nameError: Int? get() = if (showErrors && name.isBlank()) R.string.error_required else null
    @get:StringRes val emailError: Int? get() =
        if (showErrors && !isValidEmail(email)) R.string.error_invalid_email else null
    private val passwordHasLettersAndDigits: Boolean get() =
        password.any { it.isLetter() } && password.any { it.isDigit() }
    @get:StringRes val passwordError: Int? get() = when {
        !showErrors -> null
        password.length < 8 -> R.string.error_password_min_length
        !passwordHasLettersAndDigits -> R.string.error_password_letters_digits
        else -> null
    }
    @get:StringRes val confirmError: Int? get() =
        if (showErrors && confirm != password) R.string.error_passwords_mismatch else null
    val termsError: Boolean get() = showErrors && !accepted
    val isValid: Boolean get() =
        name.isNotBlank() && isValidEmail(email) && password.length >= 8 && passwordHasLettersAndDigits && confirm == password && accepted
}

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, authError = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value) }
    fun onConfirmChange(value: String) = _uiState.update { it.copy(confirm = value) }
    fun onAcceptedChange(value: Boolean) = _uiState.update { it.copy(accepted = value) }

    fun onRegisterClick() {
        val state = _uiState.value
        if (state.isLoading) return
        if (!state.isValid) {
            _uiState.update { it.copy(showErrors = true) }
            return
        }
        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            when (val result = authRepository.register(state.name, state.email, state.password)) {
                AuthResult.Success -> _uiState.update { it.copy(isLoading = false, registered = true) }
                is AuthResult.Error -> _uiState.update { it.copy(isLoading = false, authError = result.message) }
            }
        }
    }
}
