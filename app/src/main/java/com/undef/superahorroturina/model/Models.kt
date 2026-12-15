// Modelos de la app: los datos con los que trabajan las pantallas.
package com.undef.superahorroturina.model

import java.time.LocalDate
import java.time.LocalTime

// Una compra con sus productos.
data class Purchase(
    val id: Int,
    val date: LocalDate,
    val time: LocalTime,
    val supermarket: String,
    val total: Double,
    val products: List<Product> = emptyList()
)

// Un producto de una compra. El precio es por unidad.
data class Product(
    val id: Int,
    val code: String,
    val name: String,
    val description: String,
    val price: Double,
    val quantity: Int = 1,
    val category: String = ""
)

// Un dato para los gráficos: un nombre y un monto.
data class StatSummary(
    val label: String,
    val amount: Double
)

// Un producto que aumentó entre la primera y la última vez que se compró.
data class PriceChange(
    val productName: String,
    val oldPrice: Double,
    val newPrice: Double,
    val pctChange: Double
)

// Filtros de la comparativa de precios. Vacío = sin filtrar.
data class PriceFilters(
    val query: String = "",
    val category: String = "",
    val brand: String = "",
    val minPrice: String = "",
    val maxPrice: String = "",
    val sort: String = "" // "price_asc", "price_desc" o vacío
)
