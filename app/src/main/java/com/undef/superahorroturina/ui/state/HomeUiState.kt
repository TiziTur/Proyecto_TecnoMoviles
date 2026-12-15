package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.model.Purchase

// Datos que muestra la pantalla de inicio.
data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val userName: String = "",
    val totalThisMonth: Double = 0.0,
    val monthlyLimit: Double = 0.0,
    val recentPurchases: List<Purchase> = emptyList(),
    val purchaseCount: Int = 0,
    val supermarketCount: Int = 0,
    val cheapestHeadline: String? = null // dónde conviene comprar; null = todavía cargando
)
