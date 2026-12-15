// Funciones de extensión para mostrar montos, fechas y textos siempre igual en toda la app.
package com.undef.superahorroturina.util

import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val argentina = Locale.forLanguageTag("es-AR")
private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

// 1500.5 -> "$ 1.500,5"
fun Double.toMoney(): String {
    val format = NumberFormat.getNumberInstance(argentina)
    format.maximumFractionDigits = 2
    return "$ ${format.format(this)}"
}

// Versión corta para los gráficos: 15000.0 -> "$15k"
fun Double.toShortMoney(): String = when {
    this >= 1_000_000 -> "$%.1fM".format(argentina, this / 1_000_000)
    this >= 1_000 -> "$${(this / 1_000).toInt()}k"
    else -> "$${this.toInt()}"
}

// 18/12/2026
fun LocalDate.toText(): String = format(dateFormat)

// 14:25
fun LocalTime.toText(): String = format(timeFormat)

// "CARREFOUR EXPRESS" -> "Carrefour Express"
fun String.toTitleCase(): String =
    lowercase().split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
