// Lógica de la pantalla de inicio.
package com.undef.superahorroturina.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.local.SettingsDataStore
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.AuthRepository
import com.undef.superahorroturina.data.repository.PriceComparisonRepository
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.ui.screens.stats.calcCurrentMonthSpent
import com.undef.superahorroturina.ui.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val priceComparisonRepository: PriceComparisonRepository,
    private val authRepository: AuthRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observePurchases()
        observeBudget()
        loadUserName()
        loadCheapestSupermarket()
    }

    // Cada vez que cambian las compras en Room, actualiza la pantalla.
    private fun observePurchases() {
        viewModelScope.launch {
            purchaseRepository.getPurchasesFlow().collect { purchases ->
                _uiState.update {
                    it.copy(
                        totalThisMonth = calcCurrentMonthSpent(purchases),
                        recentPurchases = purchases.take(5),
                        purchaseCount = purchases.size,
                        supermarketCount = purchases.map { purchase -> purchase.supermarket }.distinct().size
                    )
                }
            }
        }
    }

    private fun observeBudget() {
        viewModelScope.launch {
            settingsDataStore.monthlyLimit.collect { limit ->
                _uiState.update { it.copy(monthlyLimit = limit) }
            }
        }
    }

    private fun loadUserName() {
        viewModelScope.launch {
            val session = authRepository.getSessionFlow().first()
            _uiState.update { it.copy(userName = session.firstName) }
        }
    }

    private fun loadCheapestSupermarket() {
        viewModelScope.launch {
            val result = priceComparisonRepository.getCheapestSummary()
            val headline = if (result is ApiResult.Success) result.data else ""
            _uiState.update { it.copy(cheapestHeadline = headline) }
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

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}
