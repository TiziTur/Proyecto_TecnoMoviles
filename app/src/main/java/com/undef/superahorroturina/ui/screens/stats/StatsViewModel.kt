// Lógica de las estadísticas: toma las compras de Room y hace todas las cuentas.
package com.undef.superahorroturina.ui.screens.stats

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.local.SettingsDataStore
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.ui.state.StatsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val purchaseRepository: PurchaseRepository,
    private val settingsDataStore: SettingsDataStore,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch { purchaseRepository.refreshPurchases() }
        viewModelScope.launch {
            // Si cambian las compras o el presupuesto, se recalcula todo.
            combine(
                purchaseRepository.getPurchasesFlow(),
                settingsDataStore.monthlyLimit
            ) { purchases, limit -> calculateStats(purchases, limit) }
                .collect { _uiState.value = it }
        }
    }

    private fun calculateStats(purchases: List<Purchase>, monthlyLimit: Double): StatsUiState {
        val total = purchases.sumOf { it.total }
        val currentMonth = calcCurrentMonthSpent(purchases)
        val previousMonth = calcPreviousMonthSpent(purchases)

        return StatsUiState(
            isLoading = false,
            totalAllTime = total,
            avgPurchase = if (purchases.isEmpty()) 0.0 else total / purchases.size,
            monthlyStats = calcMonthlyStats(purchases),
            currentMonthSpent = currentMonth,
            monthOverMonthPct = calcMonthOverMonthPct(currentMonth, previousMonth),
            monthlyLimit = monthlyLimit,
            projectedMonthSpent = calcProjectedMonthSpent(currentMonth),
            weekdayStats = calcWeekdayStats(purchases, context.resources.getStringArray(R.array.weekdays).toList()),
            supermarketStats = calcSupermarketStats(purchases),
            avgTicketBySupermarket = calcAvgTicketBySupermarket(purchases),
            topProducts = calcTopProducts(purchases),
            priceIncreases = calcPriceIncreases(purchases),
            purchaseCountThisMonth = calcPurchaseCountThisMonth(purchases),
            avgItemsPerPurchase = calcAvgItemsPerPurchase(purchases)
        )
    }
}
