// Lógica de la configuración: lee y guarda las preferencias en DataStore.
package com.undef.superahorroturina.ui.screens.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.local.BiometricCryptoManager
import com.undef.superahorroturina.data.local.HistorySort
import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.SettingsDataStore
import com.undef.superahorroturina.ui.state.SettingsUiState
import com.undef.superahorroturina.workers.PriceAlertWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.crypto.Cipher
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val sessionDataStore: SessionDataStore,
    private val biometricCryptoManager: BiometricCryptoManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _uiState.value = SettingsUiState(
                darkMode = settingsDataStore.isDarkMode.first(),
                priceAlerts = settingsDataStore.priceAlertsEnabled.first(),
                biometricEnabled = biometricCryptoManager.isBiometricEnabled(),
                monthlyLimit = settingsDataStore.monthlyLimit.first().toInt().toString(),
                historySort = settingsDataStore.historySort.first()
            )
        }
    }

    fun onDarkModeChange(enabled: Boolean) {
        _uiState.update { it.copy(darkMode = enabled) }
        viewModelScope.launch { settingsDataStore.setDarkMode(enabled) }
    }

    // Prende o apaga la tarea diaria que busca productos más baratos.
    fun onPriceAlertsChange(enabled: Boolean) {
        _uiState.update { it.copy(priceAlerts = enabled) }
        viewModelScope.launch { settingsDataStore.setPriceAlertsEnabled(enabled) }
        if (enabled) PriceAlertWorker.start(context) else PriceAlertWorker.stop(context)
    }

    fun onMonthlyLimitChange(value: String) {
        val digits = value.filter { it.isDigit() }
        _uiState.update { it.copy(monthlyLimit = digits) }
        viewModelScope.launch { settingsDataStore.setMonthlyLimit(digits.toDoubleOrNull() ?: 0.0) }
    }

    fun onHistorySortChange(sort: HistorySort) {
        _uiState.update { it.copy(historySort = sort) }
        viewModelScope.launch { settingsDataStore.setHistorySort(sort) }
    }

    // ── Huella ──────────────────────────────────────────

    fun getEncryptCipher(): Cipher = biometricCryptoManager.getEncryptCipher()

    // Se llama cuando la huella ya autorizó el cipher.
    fun enableBiometric(cipher: Cipher) {
        viewModelScope.launch {
            val token = sessionDataStore.session.first().token
            biometricCryptoManager.saveEncryptedToken(cipher, token)
            _uiState.update { it.copy(biometricEnabled = true) }
        }
    }

    fun disableBiometric() {
        viewModelScope.launch {
            biometricCryptoManager.disableBiometricLogin()
            _uiState.update { it.copy(biometricEnabled = false) }
        }
    }
}
