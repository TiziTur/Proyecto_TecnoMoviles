// Lógica del perfil: muestra los datos del usuario y guarda los cambios.
package com.undef.superahorroturina.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.AuthRepository
import com.undef.superahorroturina.ui.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    // Los datos ya están guardados en el celular desde el inicio de sesión.
    private fun loadProfile() {
        viewModelScope.launch {
            val session = authRepository.getSessionFlow().first()
            _uiState.value = ProfileUiState(
                firstName = session.firstName,
                lastName = session.lastName,
                email = session.email,
                phone = session.phone
            )
        }
    }

    fun onFirstNameChange(value: String) = _uiState.update { it.copy(firstName = value) }
    fun onLastNameChange(value: String) = _uiState.update { it.copy(lastName = value) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

    fun startEditing() = _uiState.update { it.copy(isEditing = true) }

    // Descarta los cambios y vuelve a los datos guardados.
    fun cancelEditing() = loadProfile()

    fun save() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = "") }
            val result = authRepository.updateProfile(state.firstName, state.lastName, state.email, state.phone)
            when (result) {
                is ApiResult.Success -> _uiState.update { it.copy(isSaving = false, isEditing = false) }
                is ApiResult.Error -> _uiState.update { it.copy(isSaving = false, error = result.message) }
            }
        }
    }
}
