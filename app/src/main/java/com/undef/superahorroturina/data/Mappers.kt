// Convierte los datos entre las tres capas:
//   Dto    -> lo que llega del servidor
//   Entity -> lo que se guarda en Room
//   Modelo -> lo que usan las pantallas (ver model/Models.kt)
package com.undef.superahorroturina.data

import com.undef.superahorroturina.data.local.db.ProductEntity
import com.undef.superahorroturina.data.local.db.PurchaseEntity
import com.undef.superahorroturina.data.network.dto.ProductDto
import com.undef.superahorroturina.data.network.dto.PurchaseDto
import com.undef.superahorroturina.model.Product
import com.undef.superahorroturina.model.Purchase
import java.time.LocalDate
import java.time.LocalTime

// ── Compras ─────────────────────────────────────────────

fun PurchaseDto.toEntity() = PurchaseEntity(
    id = id,
    purchaseDate = purchaseDate,
    purchaseTime = purchaseTime,
    supermarket = supermarket,
    total = total,
    productCount = productCount
)

fun PurchaseEntity.toDomain(products: List<ProductEntity>) = Purchase(
    id = id,
    date = LocalDate.parse(purchaseDate),
    time = LocalTime.parse(purchaseTime),
    supermarket = supermarket,
    total = total,
    products = products.map { it.toDomain() }
)

// ── Productos ───────────────────────────────────────────

fun ProductDto.toEntity() = ProductEntity(
    id = id,
    purchaseId = purchaseId,
    code = code,
    name = name,
    description = description,
    price = price,
    quantity = quantity,
    category = category,
    seedProductName = seedProductName
)

fun ProductEntity.toDomain() = Product(
    id = id,
    code = code,
    name = name,
    description = description,
    price = price,
    quantity = quantity,
    category = category
)
