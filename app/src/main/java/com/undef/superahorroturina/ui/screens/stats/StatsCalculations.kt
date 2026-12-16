// Cuentas de las estadísticas. Son funciones simples, sin nada de Android,
// para poder probarlas con tests (ver StatsCalculationsTest).
package com.undef.superahorroturina.ui.screens.stats

import com.undef.superahorroturina.model.PriceChange
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.model.StatSummary
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

// ── Por mes ─────────────────────────────────────────────

private fun purchasesOfMonth(purchases: List<Purchase>, month: YearMonth): List<Purchase> =
    purchases.filter { YearMonth.from(it.date) == month }

fun calcCurrentMonthSpent(purchases: List<Purchase>, today: LocalDate = LocalDate.now()): Double =
    purchasesOfMonth(purchases, YearMonth.from(today)).sumOf { it.total }

fun calcPreviousMonthSpent(purchases: List<Purchase>, today: LocalDate = LocalDate.now()): Double =
    purchasesOfMonth(purchases, YearMonth.from(today).minusMonths(1)).sumOf { it.total }

// Estima cuánto se va a gastar en todo el mes si se sigue gastando igual por día.
fun calcProjectedMonthSpent(currentMonthSpent: Double, today: LocalDate = LocalDate.now()): Double =
    currentMonthSpent / today.dayOfMonth * today.lengthOfMonth()

// Porcentaje de aumento o baja contra el mes anterior. Es null si el mes anterior no hubo gastos.
fun calcMonthOverMonthPct(currentMonthSpent: Double, previousMonthSpent: Double): Double? =
    if (previousMonthSpent == 0.0) null
    else (currentMonthSpent - previousMonthSpent) / previousMonthSpent * 100

// Gasto de los últimos 6 meses, en orden. Los meses sin compras valen 0.
fun calcMonthlyStats(purchases: List<Purchase>, today: LocalDate = LocalDate.now()): List<StatSummary> =
    (5 downTo 0).map { monthsAgo ->
        val month = YearMonth.from(today).minusMonths(monthsAgo.toLong())
        StatSummary(
            label = month.format(DateTimeFormatter.ofPattern("MMM")),
            amount = purchasesOfMonth(purchases, month).sumOf { it.total }
        )
    }

// ── Por día de la semana ────────────────────────────────

// Recibe los nombres de los días, de lunes a domingo, para respetar el idioma de la app.
fun calcWeekdayStats(purchases: List<Purchase>, dayNames: List<String>): List<StatSummary> =
    dayNames.mapIndexed { index, name ->
        val purchasesOfDay = purchases.filter { it.date.dayOfWeek.value == index + 1 } // lunes = 1
        StatSummary(name, purchasesOfDay.sumOf { it.total })
    }

// ── Por supermercado ────────────────────────────────────

// Los 5 supermercados donde más se gastó.
fun calcSupermarketStats(purchases: List<Purchase>): List<StatSummary> =
    purchases
        .groupBy { it.supermarket }
        .map { (name, list) -> StatSummary(name, list.sumOf { it.total }) }
        .sortedByDescending { it.amount }
        .take(5)

// Cuánto se gasta en promedio en cada compra, por supermercado.
fun calcAvgTicketBySupermarket(purchases: List<Purchase>): List<StatSummary> =
    purchases
        .groupBy { it.supermarket }
        .map { (name, list) -> StatSummary(name, list.sumOf { it.total } / list.size) }
        .sortedByDescending { it.amount }
        .take(5)

// ── Por producto ────────────────────────────────────────

// Los 5 productos en los que más se gastó.
fun calcTopProducts(purchases: List<Purchase>): List<StatSummary> =
    purchases
        .flatMap { it.products }
        .groupBy { it.name }
        .map { (name, list) -> StatSummary(name, list.sumOf { it.price * it.quantity }) }
        .sortedByDescending { it.amount }
        .take(5)

// Los 3 productos que más aumentaron entre la primera y la última vez que se compraron.
// No cuenta lo que se vende por peso ("1.27 kg"), porque su precio cambia según cuánto se compró.
fun calcPriceIncreases(purchases: List<Purchase>): List<PriceChange> =
    purchases
        .sortedBy { it.date }
        .flatMap { it.products }
        .filter { !it.description.endsWith(" kg") }
        .groupBy { it.name.trim().lowercase() }
        .map { (_, sameProduct) ->
            val first = sameProduct.first()
            val last = sameProduct.last()
            PriceChange(
                productName = last.name,
                oldPrice = first.price,
                newPrice = last.price,
                pctChange = if (first.price > 0) (last.price - first.price) / first.price * 100 else 0.0
            )
        }
        .filter { it.pctChange > 0 }
        .sortedByDescending { it.pctChange }
        .take(3)

// ── Frecuencia ──────────────────────────────────────────

fun calcPurchaseCountThisMonth(purchases: List<Purchase>, today: LocalDate = LocalDate.now()): Int =
    purchasesOfMonth(purchases, YearMonth.from(today)).size

// Cantidad promedio de productos por compra en el mes.
fun calcAvgItemsPerPurchase(purchases: List<Purchase>, today: LocalDate = LocalDate.now()): Double {
    val thisMonth = purchasesOfMonth(purchases, YearMonth.from(today))
    return if (thisMonth.isEmpty()) 0.0 else thisMonth.sumOf { it.products.size }.toDouble() / thisMonth.size
}
