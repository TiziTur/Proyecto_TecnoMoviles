package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.model.PriceChange
import com.undef.superahorroturina.model.StatSummary

// Datos que muestra la pantalla de estadísticas, separados por pestaña.
data class StatsUiState(
    val isLoading: Boolean = true,

    // General
    val totalAllTime: Double = 0.0,
    val avgPurchase: Double = 0.0,
    val monthlyStats: List<StatSummary> = emptyList(),
    val currentMonthSpent: Double = 0.0,
    val monthOverMonthPct: Double? = null, // null = no hay datos del mes anterior

    // Presupuesto
    val monthlyLimit: Double = 0.0,
    val projectedMonthSpent: Double = 0.0,
    val weekdayStats: List<StatSummary> = emptyList(),

    // Supermercados
    val supermarketStats: List<StatSummary> = emptyList(),
    val avgTicketBySupermarket: List<StatSummary> = emptyList(),

    // Productos
    val topProducts: List<StatSummary> = emptyList(),
    val priceIncreases: List<PriceChange> = emptyList(),
    val purchaseCountThisMonth: Int = 0,
    val avgItemsPerPurchase: Double = 0.0
)
