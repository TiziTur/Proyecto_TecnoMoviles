// Arma el texto del archivo CSV con todas las compras (se abre con Excel).
package com.undef.superahorroturina.util

import com.undef.superahorroturina.model.Purchase

fun buildPurchasesCsv(purchases: List<Purchase>): String {
    val lines = mutableListOf("Fecha,Hora,Supermercado,Total,Código,Producto,Precio,Cantidad")

    for (purchase in purchases) {
        val purchaseData = listOf(purchase.date, purchase.time, purchase.supermarket, purchase.total)
        if (purchase.products.isEmpty()) {
            lines.add(toCsvLine(purchaseData + listOf("", "", "", "")))
        }
        for (product in purchase.products) {
            val productData = listOf(product.code, product.name, product.price, product.quantity)
            lines.add(toCsvLine(purchaseData + productData))
        }
    }
    return lines.joinToString("\n")
}

// Cada valor va entre comillas, por si el texto tiene una coma.
private fun toCsvLine(values: List<Any>): String =
    values.joinToString(",") { value -> "\"${value.toString().replace("\"", "\"\"")}\"" }
