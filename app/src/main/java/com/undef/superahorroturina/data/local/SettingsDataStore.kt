// Guarda las preferencias de la pantalla de Configuración.
package com.undef.superahorroturina.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore by preferencesDataStore(name = "theme")

// Formas de ordenar el historial de compras.
enum class HistorySort { NEWEST, OLDEST, HIGHEST }

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val MONTHLY_LIMIT = floatPreferencesKey("monthly_limit")
        val PRICE_ALERTS = booleanPreferencesKey("price_alerts_enabled")
        val HISTORY_SORT = stringPreferencesKey("history_sort")
    }

    private val settings = context.settingsDataStore.data

    val isDarkMode: Flow<Boolean> = settings.map { it[Keys.DARK_MODE] ?: false }
    val monthlyLimit: Flow<Double> = settings.map { (it[Keys.MONTHLY_LIMIT] ?: 50_000f).toDouble() }
    val priceAlertsEnabled: Flow<Boolean> = settings.map { it[Keys.PRICE_ALERTS] ?: false }
    val historySort: Flow<HistorySort> = settings.map {
        HistorySort.valueOf(it[Keys.HISTORY_SORT] ?: HistorySort.NEWEST.name)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setMonthlyLimit(limit: Double) {
        context.settingsDataStore.edit { it[Keys.MONTHLY_LIMIT] = limit.toFloat() }
    }

    suspend fun setPriceAlertsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.PRICE_ALERTS] = enabled }
    }

    suspend fun setHistorySort(sort: HistorySort) {
        context.settingsDataStore.edit { it[Keys.HISTORY_SORT] = sort.name }
    }
}
