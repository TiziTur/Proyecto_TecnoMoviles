// Lógica del inicio de sesión, con contraseña o con huella.
package com.undef.superahorroturina.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.local.BiometricCryptoManager
import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.AuthRepository
import com.undef.superahorroturina.ui.state.LoginUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sessionDataStore: SessionDataStore,
    private val biometricCryptoManager: BiometricCryptoManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val userName = sessionDataStore.session.first().firstName
            val isEnabled = biometricCryptoManager.isBiometricEnabled()
            _uiState.update { it.copy(userName = userName, isBiometricEnabled = isEnabled) }
        }
    }

    // ── Con contraseña ──────────────────────────────────

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, hasEmailError = false, error = "") }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, error = "") }
    }

    // canUseBiometric = el celular tiene huella o PIN configurado.
    fun login(canUseBiometric: Boolean, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.email.contains("@")) {
            _uiState.update { it.copy(hasEmailError = true) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.login(state.email.trim(), state.password)
            _uiState.update { it.copy(isLoading = false) }

            when (result) {
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
                is ApiResult.Success ->
                    if (canUseBiometric) {
                        // Antes de entrar, pregunta si quiere activar la huella.
                        _uiState.update { it.copy(offerBiometric = true) }
                    } else {
                        onSuccess()
                    }
            }
        }
    }

    // ── Con huella ──────────────────────────────────────

    // Activar la huella: primero se pide el cipher y, cuando la huella lo autoriza, se guarda el token.
    fun getEncryptCipher(): Cipher = biometricCryptoManager.getEncryptCipher()

    fun enableBiometric(cipher: Cipher, onDone: () -> Unit) {
        viewModelScope.launch {
            val token = sessionDataStore.session.first().token
            biometricCryptoManager.saveEncryptedToken(cipher, token)
            onDone()
        }
    }

    // Entrar con la huella. Si no se puede usar, la desactiva y pide la contraseña.
    fun startBiometricLogin(onReady: (Cipher) -> Unit) {
        viewModelScope.launch {
            val cipher = biometricCryptoManager.getDecryptCipher()
            if (cipher != null) {
                onReady(cipher)
            } else {
                biometricCryptoManager.disableBiometricLogin()
                _uiState.update {
                    it.copy(isBiometricEnabled = false, error = "Cambió la huella del celular. Entrá con tu contraseña.")
                }
            }
        }
    }

    fun finishBiometricLogin(cipher: Cipher, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val token = biometricCryptoManager.decryptToken(cipher)
            if (token != null) {
                sessionDataStore.restoreToken(token)
                onSuccess()
            }
        }
    }
}
