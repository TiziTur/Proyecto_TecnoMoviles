package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.data.network.dto.PriceComparisonItemDto

// Datos que muestra la comparativa de precios.
data class PriceComparisonUiState(
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false, // cargando la página siguiente
    val products: List<PriceComparisonItemDto> = emptyList(),
    val categoryCounts: Map<String, Int> = emptyMap(),
    val brands: List<String> = emptyList(),
    val total: Int = 0,
    val hasMore: Boolean = false,
    val source: String = "",
    val error: String = ""
)
