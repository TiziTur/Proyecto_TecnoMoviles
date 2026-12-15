// Lógica del detalle de una compra.
// La lectura del ticket con IA está aparte, en TicketViewModel.
package com.undef.superahorroturina.ui.screens.purchase

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.ProductRepository
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.ui.state.PurchaseDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PurchaseDetailViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val purchaseId: Int = savedStateHandle["purchaseId"]!! // viene en la ruta

    private val _uiState = MutableStateFlow(PurchaseDetailUiState())
    val uiState: StateFlow<PurchaseDetailUiState> = _uiState.asStateFlow()

    init {
        // Cada vez que la compra cambia en Room, actualiza la pantalla.
        viewModelScope.launch {
            purchaseRepository.getPurchaseFlow(purchaseId).collect { purchase ->
                _uiState.update { it.copy(purchase = purchase) }
            }
        }
    }

    // Trae la compra del servidor. Se llama cada vez que se vuelve a esta pantalla.
    fun loadPurchase() {
        viewModelScope.launch {
            val result = purchaseRepository.refreshPurchase(purchaseId)
            val error = if (result is ApiResult.Error) result.message else ""
            _uiState.update { it.copy(isLoading = false, error = error) }
        }
    }

    fun deletePurchase(onDeleted: () -> Unit) {
        viewModelScope.launch {
            when (val result = purchaseRepository.deletePurchase(purchaseId)) {
                is ApiResult.Success -> onDeleted()
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun deleteProduct(productId: Int) {
        viewModelScope.launch {
            productRepository.deleteProduct(purchaseId, productId)
            loadPurchase() // para actualizar el total
        }
    }
}
