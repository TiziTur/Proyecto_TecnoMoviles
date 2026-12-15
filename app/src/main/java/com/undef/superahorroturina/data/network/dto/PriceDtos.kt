// Datos que se reciben en las comparativas de precios.
package com.undef.superahorroturina.data.network.dto

// ── Comparativa general ─────────────────────────────────

data class PriceEntryDto(
    val supermarket: String,
    val price: Double,
    val isUserData: Boolean // true si es un precio que pagó el usuario
)

data class PriceComparisonItemDto(
    val productName: String,
    val brand: String,
    val category: String,
    val prices: List<PriceEntryDto>, // del más barato al más caro
    val cheapestAt: String,
    val cheapestPrice: Double,
    val maxSavings: Double,
    val savingsPct: Int
)

data class PriceComparisonResponse(
    val comparisons: List<PriceComparisonItemDto>,
    val categoryCounts: Map<String, Int>,
    val brands: List<String>,
    val total: Int,
    val hasMore: Boolean,
    val source: String // de dónde salen los precios y de qué fecha son
)

// ── Supermercado más barato en general ──────────────────

data class CheapestSummaryResponse(
    val isEmpty: Boolean,
    val headline: String?
)

// ── Comparación de una compra completa ──────────────────

data class PurchaseProductMatchDto(
    val ticketName: String,
    val matchedName: String, // vacío si ese supermercado no tiene el producto
    val sepaPrice: Double,
    val ticketPrice: Double,
    val category: String
)

data class PurchaseSupermarketComparisonDto(
    val supermarket: String,
    val total: Double,
    val matchedCount: Int,
    val savings: Double,
    val savingsPct: Int,
    val products: List<PurchaseProductMatchDto>
)

data class PurchaseComparisonResponse(
    val userTotal: Double,
    val supermarket: String,
    val pricesDate: String, // de qué día son los precios de los otros supermercados
    val comparisons: List<PurchaseSupermarketComparisonDto>,
    val unmatchedProducts: List<String>
)
