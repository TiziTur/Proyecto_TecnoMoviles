package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.data.network.dto.PurchaseComparisonResponse

// Datos que muestra la comparación de una compra en otros supermercados.
data class PurchaseComparisonUiState(
    val isLoading: Boolean = true,
    val comparison: PurchaseComparisonResponse? = null,
    val error: String = ""
)
