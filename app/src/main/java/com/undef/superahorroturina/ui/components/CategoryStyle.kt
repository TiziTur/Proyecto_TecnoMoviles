// Ícono y color de cada categoría de producto.
package com.undef.superahorroturina.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryStyle(val icon: ImageVector, val color: Color)

// El orden de esta lista es el orden de los botones en la comparativa de precios.
val categoryStyles = mapOf(
    "Bebida" to CategoryStyle(Icons.Default.LocalDrink, Color(0xFF0EA5E9)),
    "Lácteo" to CategoryStyle(Icons.Default.Icecream, Color(0xFFF59E0B)),
    "Carne" to CategoryStyle(Icons.Default.LunchDining, Color(0xFFEF4444)),
    "Carne y Fiambre" to CategoryStyle(Icons.Default.LunchDining, Color(0xFFEF4444)),
    "Panadería" to CategoryStyle(Icons.Default.BakeryDining, Color(0xFFB45309)),
    "Almacén" to CategoryStyle(Icons.Default.ShoppingBasket, Color(0xFF65A30D)),
    "Cereales" to CategoryStyle(Icons.Default.BreakfastDining, Color(0xFFF97316)),
    "Aceite" to CategoryStyle(Icons.Default.WaterDrop, Color(0xFFD97706)),
    "Condimento" to CategoryStyle(Icons.Default.Restaurant, Color(0xFFCA8A04)),
    "Enlatado" to CategoryStyle(Icons.Default.Inventory, Color(0xFF78716C)),
    "Congelado" to CategoryStyle(Icons.Default.AcUnit, Color(0xFF38BDF8)),
    "Golosinas" to CategoryStyle(Icons.Default.Cookie, Color(0xFFEC4899)),
    "Snack" to CategoryStyle(Icons.Default.Fastfood, Color(0xFFFF6B35)),
    "Limpieza" to CategoryStyle(Icons.Default.CleaningServices, Color(0xFF6366F1)),
    "Papel" to CategoryStyle(Icons.Default.Inventory2, Color(0xFF8B5CF6)),
    "Perfumería" to CategoryStyle(Icons.Default.Spa, Color(0xFFDB2777)),
    "Bebé" to CategoryStyle(Icons.Default.ChildCare, Color(0xFF06B6D4)),
    "Mascotas" to CategoryStyle(Icons.Default.Pets, Color(0xFF10B981)),
    "Alimento" to CategoryStyle(Icons.Default.LocalGroceryStore, Color(0xFF64748B))
)

private val defaultStyle = CategoryStyle(Icons.Default.LocalGroceryStore, Color(0xFF64748B))

fun styleOf(category: String): CategoryStyle = categoryStyles[category] ?: defaultStyle
