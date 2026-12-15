// Lógica de la comparativa de precios: filtra y trae los productos de a páginas.
package com.undef.superahorroturina.ui.screens.prices

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.PriceComparisonRepository
import com.undef.superahorroturina.model.PriceFilters
import com.undef.superahorroturina.ui.state.PriceComparisonUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class) // lo pide debounce()
@HiltViewModel
class PriceComparisonViewModel @Inject constructor(
    private val repository: PriceComparisonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PriceComparisonUiState())
    val uiState: StateFlow<PriceComparisonUiState> = _uiState.asStateFlow()

    private val _filters = MutableStateFlow(PriceFilters())
    val filters: StateFlow<PriceFilters> = _filters.asStateFlow()

    private var offset = 0 // desde qué producto empieza la última página pedida

    init {
        viewModelScope.launch {
            // Primero muestra lo último que se guardó en Room.
            val saved = repository.getSavedComparisons()
            _uiState.update { it.copy(products = saved) }

            // Cada vez que cambian los filtros, espera un momento y pide la primera página.
            // collectLatest: si los filtros cambian de nuevo, descarta el pedido anterior.
            filters.debounce(400).collectLatest { loadFirstPage() }
        }
    }

    fun onFiltersChange(filters: PriceFilters) {
        _filters.value = filters
    }

    fun retry() {
        viewModelScope.launch { loadFirstPage() }
    }

    private suspend fun loadFirstPage() {
        offset = 0
        _uiState.update { it.copy(isLoading = true, error = "") }
        when (val result = repository.getComparisons(filters.value, offset)) {
            is ApiResult.Success -> {
                val page = result.data
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        products = page.comparisons,
                        // Con una categoría elegida el servidor no manda el conteo: se deja el anterior.
                        categoryCounts = page.categoryCounts.ifEmpty { it.categoryCounts },
                        brands = page.brands.ifEmpty { it.brands },
                        total = page.total,
                        hasMore = page.hasMore,
                        source = page.source
                    )
                }
            }
            is ApiResult.Error -> _uiState.update { it.copy(isLoading = false, error = result.message) }
        }
    }

    // Agrega la página siguiente. Se llama al llegar al final de la lista.
    fun loadMore() {
        val state = _uiState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            offset += PAGE_SIZE
            val result = repository.getComparisons(filters.value, offset)
            _uiState.update {
                if (result is ApiResult.Success) {
                    it.copy(
                        isLoadingMore = false,
                        products = it.products + result.data.comparisons,
                        hasMore = result.data.hasMore
                    )
                } else {
                    it.copy(isLoadingMore = false, hasMore = false)
                }
            }
        }
    }

    private companion object {
        const val PAGE_SIZE = 50 // productos por página, igual que en el servidor
    }
}
