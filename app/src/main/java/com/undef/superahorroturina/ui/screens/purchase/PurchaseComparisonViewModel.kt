// Lógica de la comparación de una compra en otros supermercados.
package com.undef.superahorroturina.ui.screens.purchase

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.PriceComparisonRepository
import com.undef.superahorroturina.ui.state.PurchaseComparisonUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PurchaseComparisonViewModel @Inject constructor(
    private val repository: PriceComparisonRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val purchaseId: Int = savedStateHandle["purchaseId"]!! // viene en la ruta

    private val _uiState = MutableStateFlow(PurchaseComparisonUiState())
    val uiState: StateFlow<PurchaseComparisonUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = PurchaseComparisonUiState(isLoading = true)
            _uiState.value = when (val result = repository.comparePurchase(purchaseId)) {
                is ApiResult.Success -> PurchaseComparisonUiState(isLoading = false, comparison = result.data)
                is ApiResult.Error -> PurchaseComparisonUiState(isLoading = false, error = result.message)
            }
        }
    }
}
