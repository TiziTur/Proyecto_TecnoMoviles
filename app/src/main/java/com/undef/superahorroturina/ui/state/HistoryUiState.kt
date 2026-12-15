package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.model.Purchase
import java.time.LocalDate

// Datos que muestra la pantalla de historial.
data class HistoryUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val purchases: List<Purchase> = emptyList(),    // compras que cumplen los filtros
    val supermarkets: List<String> = emptyList(),   // opciones para filtrar
    val error: String = ""
)

// Filtros del historial. Vacío o null = sin filtrar.
data class PurchaseFilters(
    val supermarket: String = "",
    val dateFrom: LocalDate? = null,
    val dateTo: LocalDate? = null,
    val minAmount: String = "",
    val maxAmount: String = ""
)
