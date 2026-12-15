// Lógica del historial: buscar, filtrar, ordenar, eliminar y exportar compras.
package com.undef.superahorroturina.ui.screens.history

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.local.HistorySort
import com.undef.superahorroturina.data.local.SettingsDataStore
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.ui.state.HistoryUiState
import com.undef.superahorroturina.ui.state.PurchaseFilters
import com.undef.superahorroturina.util.buildPurchasesCsv
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

@OptIn(FlowPreview::class) // lo pide debounce()
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val settingsDataStore: SettingsDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    // Lo que el usuario escribe en el buscador y los filtros que elige.
    val searchQuery = MutableStateFlow("")
    val filters = MutableStateFlow(PurchaseFilters())

    init {
        viewModelScope.launch {
            // combine: si cambia cualquiera de los cuatro, se vuelve a armar la lista.
            // debounce: espera a que el usuario deje de escribir antes de buscar.
            combine(
                purchaseRepository.getPurchasesFlow(),
                searchQuery.debounce(300),
                filters,
                settingsDataStore.historySort
            ) { purchases, query, filters, sort ->
                val result = sortPurchases(filterPurchases(purchases, query, filters), sort)
                val supermarkets = purchases.map { it.supermarket }.distinct().sorted()
                _uiState.update { it.copy(purchases = result, supermarkets = supermarkets) }
            }.collect()
        }
    }

    // Trae las compras del servidor. Se llama cada vez que se vuelve a esta pantalla.
    fun loadPurchases() {
        viewModelScope.launch {
            purchaseRepository.refreshPurchases()
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    // Igual que el anterior, pero cuando el usuario desliza hacia abajo.
    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            purchaseRepository.refreshPurchases()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun deletePurchase(purchaseId: Int) {
        viewModelScope.launch {
            val result = purchaseRepository.deletePurchase(purchaseId)
            if (result is ApiResult.Error) _uiState.update { it.copy(error = result.message) }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = "") }
    }

    // Crea el archivo CSV con todas las compras y devuelve su Uri para compartirlo.
    fun exportToCsv(onReady: (Uri) -> Unit) {
        viewModelScope.launch {
            val purchases = purchaseRepository.getPurchasesFlow().first()
            val file = File(context.filesDir, "exports/compras.csv")
            withContext(Dispatchers.IO) { // escribir archivos no va en el hilo principal
                file.parentFile?.mkdirs()
                file.writeText(buildPurchasesCsv(purchases))
            }
            onReady(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file))
        }
    }
}

// ── Filtros y orden ─────────────────────────────────────
// Están fuera de la clase para poder probarlos con tests.

// Deja solo las compras que cumplen con la búsqueda y con todos los filtros.
fun filterPurchases(purchases: List<Purchase>, query: String, filters: PurchaseFilters): List<Purchase> {
    val min = filters.minAmount.toDoubleOrNull()
    val max = filters.maxAmount.toDoubleOrNull()

    return purchases.filter { purchase ->
        val matchesQuery = purchase.supermarket.contains(query, ignoreCase = true) ||
            purchase.products.any { it.name.contains(query, ignoreCase = true) }
        val matchesSupermarket = filters.supermarket.isEmpty() || purchase.supermarket == filters.supermarket
        val matchesFrom = filters.dateFrom == null || purchase.date >= filters.dateFrom
        val matchesTo = filters.dateTo == null || purchase.date <= filters.dateTo
        val matchesMin = min == null || purchase.total >= min
        val matchesMax = max == null || purchase.total <= max

        matchesQuery && matchesSupermarket && matchesFrom && matchesTo && matchesMin && matchesMax
    }
}

// Las compras ya vienen de Room de la más nueva a la más vieja.
fun sortPurchases(purchases: List<Purchase>, sort: HistorySort): List<Purchase> = when (sort) {
    HistorySort.NEWEST -> purchases
    HistorySort.OLDEST -> purchases.reversed()
    HistorySort.HIGHEST -> purchases.sortedByDescending { it.total }
}
