// Lógica del formulario de compra. Sirve para crear una compra nueva y para editar una existente.
package com.undef.superahorroturina.ui.screens.purchase

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.data.repository.SupermarketRepository
import com.undef.superahorroturina.ui.state.NewPurchaseUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class NewPurchaseViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val supermarketRepository: SupermarketRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Viene en la ruta solo cuando se edita. Si es null, es una compra nueva.
    private val purchaseId: Int? = savedStateHandle["purchaseId"]
    val isEditing = purchaseId != null

    private val _uiState = MutableStateFlow(NewPurchaseUiState())
    val uiState: StateFlow<NewPurchaseUiState> = _uiState.asStateFlow()

    init {
        loadSupermarkets()
        if (purchaseId != null) loadPurchase(purchaseId)
    }

    // Muestra los supermercados guardados en Room y, mientras tanto, pide la lista al servidor.
    private fun loadSupermarkets() {
        viewModelScope.launch {
            supermarketRepository.getSupermarketsFlow().collect { names ->
                _uiState.update { it.copy(supermarkets = names) }
            }
        }
        viewModelScope.launch { supermarketRepository.refreshSupermarkets() }
    }

    // Completa el formulario con los datos de la compra a editar.
    private fun loadPurchase(id: Int) {
        viewModelScope.launch {
            val purchase = purchaseRepository.getPurchaseFlow(id).first() ?: return@launch
            _uiState.update {
                it.copy(supermarket = purchase.supermarket, date = purchase.date, time = purchase.time)
            }
        }
    }

    fun onSupermarketChange(value: String) = _uiState.update { it.copy(supermarket = value) }
    fun onDateChange(value: LocalDate) = _uiState.update { it.copy(date = value) }
    fun onTimeChange(value: LocalTime) = _uiState.update { it.copy(time = value) }

    // Guarda la compra. onSaved recibe el id, para poder abrir su detalle.
    fun save(onSaved: (Int) -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = "") }

            val result = if (purchaseId == null) {
                purchaseRepository.createPurchase(state.supermarket, state.date, state.time)
            } else {
                purchaseRepository.updatePurchase(purchaseId, state.supermarket, state.date, state.time)
            }

            _uiState.update { it.copy(isSaving = false) }
            when (result) {
                is ApiResult.Success -> onSaved(result.data)
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }
}
