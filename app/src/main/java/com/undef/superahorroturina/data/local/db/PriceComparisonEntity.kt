// Tabla con la última comparativa de precios, para poder verla sin conexión.
package com.undef.superahorroturina.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "price_comparisons")
data class PriceComparisonEntity(
    @PrimaryKey val productName: String,
    val brand: String,
    val category: String,
    val pricesJson: String, // lista de precios en formato JSON, porque Room no guarda listas
    val cheapestAt: String,
    val cheapestPrice: Double,
    val maxSavings: Double,
    val savingsPct: Int
)
