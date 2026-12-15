// Lógica del registro: controla los datos y crea la cuenta.
package com.undef.superahorroturina.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.AuthRepository
import com.undef.superahorroturina.ui.state.RegisterUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChange(value: String) = _uiState.update { it.copy(firstName = value, error = "") }
    fun onLastNameChange(value: String) = _uiState.update { it.copy(lastName = value, error = "") }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, error = "") }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value, error = "") }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = "") }
    fun onConfirmPasswordChange(value: String) = _uiState.update { it.copy(confirmPassword = value, error = "") }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        val formError = validate(state)
        if (formError.isNotEmpty()) {
            _uiState.update { it.copy(error = formError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.register(
                state.firstName.trim(), state.lastName.trim(), state.email.trim(), state.password, state.phone.trim()
            )
            _uiState.update { it.copy(isLoading = false) }

            when (result) {
                is ApiResult.Success -> onSuccess()
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    // Devuelve el primer error del formulario, o vacío si está todo bien.
    private fun validate(state: RegisterUiState): String = when {
        state.firstName.isBlank() || state.lastName.isBlank() -> "Completá tu nombre y apellido"
        !state.email.contains("@") -> "Ingresá un correo válido"
        state.password.length < 6 -> "La contraseña tiene que tener al menos 6 caracteres"
        state.password != state.confirmPassword -> "Las contraseñas no coinciden"
        else -> ""
    }
}
