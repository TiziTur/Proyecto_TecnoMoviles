// Lógica del formulario de producto. Sirve para agregar uno nuevo y para editar uno existente.
package com.undef.superahorroturina.ui.screens.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.network.dto.ProductRequest
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.ProductRepository
import com.undef.superahorroturina.ui.state.ProductFormUiState
import com.undef.superahorroturina.util.toInputText
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductFormViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val purchaseId: Int = savedStateHandle["purchaseId"]!! // viene en la ruta

    // Viene en la ruta solo cuando se edita. Si es null, es un producto nuevo.
    private val productId: Int? = savedStateHandle["productId"]
    val isEditing = productId != null

    private val _uiState = MutableStateFlow(ProductFormUiState())
    val uiState: StateFlow<ProductFormUiState> = _uiState.asStateFlow()

    init {
        if (productId != null) loadProduct(productId)
    }

    // Completa el formulario con los datos del producto a editar.
    private fun loadProduct(id: Int) {
        viewModelScope.launch {
            val product = productRepository.getProduct(id) ?: return@launch
            _uiState.value = ProductFormUiState(
                code = product.code,
                name = product.name,
                description = product.description,
                price = product.price.toInputText(),
                quantity = product.quantity.toString()
            )
        }
    }

    fun onCodeChange(value: String) = _uiState.update { it.copy(code = value) }
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, hasNameError = false) }
    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }
    fun onQuantityChange(value: String) = _uiState.update { it.copy(quantity = value.filter { c -> c.isDigit() }) }

    // Acepta la coma como decimal: "1500,50" se guarda como "1500.50".
    fun onPriceChange(value: String) =
        _uiState.update { it.copy(price = value.replace(",", "."), hasPriceError = false) }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value
        val price = state.price.toDoubleOrNull() ?: 0.0
        if (state.name.isBlank() || price <= 0) {
            _uiState.update { it.copy(hasNameError = state.name.isBlank(), hasPriceError = price <= 0) }
            return
        }

        val product = ProductRequest(
            code = state.code,
            name = state.name.trim(),
            description = state.description,
            price = price,
            quantity = state.quantity.toIntOrNull() ?: 1
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = "") }
            val result = if (productId == null) {
                productRepository.createProduct(purchaseId, product)
            } else {
                productRepository.updateProduct(purchaseId, productId, product)
            }
            _uiState.update { it.copy(isSaving = false) }

            when (result) {
                is ApiResult.Success -> onSaved()
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }
}
