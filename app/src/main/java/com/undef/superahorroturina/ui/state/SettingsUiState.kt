package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.data.local.HistorySort

// Datos que muestra la pantalla de configuración.
data class SettingsUiState(
    val darkMode: Boolean = false,
    val priceAlerts: Boolean = false,
    val biometricEnabled: Boolean = false,
    val monthlyLimit: String = "",
    val historySort: HistorySort = HistorySort.NEWEST
)
