// Datos que se envían y reciben de compras, productos y supermercados.
// @SerializedName indica cómo se llama el campo en el JSON del servidor.
package com.undef.superahorroturina.data.network.dto

import com.google.gson.annotations.SerializedName

// ── Compras ─────────────────────────────────────────────

data class PurchaseDto(
    val id: Int,
    @SerializedName("purchase_date") val purchaseDate: String, // "2026-12-18"
    @SerializedName("purchase_time") val purchaseTime: String, // "14:25"
    val supermarket: String,
    val total: Double,
    @SerializedName("product_count") val productCount: Int,
    val products: List<ProductDto>
)

// Se usa tanto para crear como para editar una compra.
data class PurchaseRequest(
    @SerializedName("purchase_date") val purchaseDate: String,
    @SerializedName("purchase_time") val purchaseTime: String,
    val supermarket: String
)

// ── Productos ───────────────────────────────────────────

data class ProductDto(
    val id: Int,
    @SerializedName("purchase_id") val purchaseId: Int,
    val code: String,
    val name: String,
    val description: String,
    val price: Double,
    val quantity: Int,
    val category: String,
    @SerializedName("seed_product_name") val seedProductName: String?
)

// Se usa tanto para crear como para editar un producto.
// Lo que va en null no se modifica en el servidor.
data class ProductRequest(
    val code: String,
    val name: String,
    val description: String,
    val price: Double,
    val quantity: Int,
    val category: String? = null,
    @SerializedName("seed_product_name") val seedProductName: String? = null
)

// ── Supermercados ───────────────────────────────────────

data class SupermarketDto(
    val id: Int,
    val name: String
)
