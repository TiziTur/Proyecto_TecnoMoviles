// Tests de los filtros y el orden del historial.
package com.undef.superahorroturina.ui.screens.history

import com.undef.superahorroturina.data.local.HistorySort
import com.undef.superahorroturina.model.Product
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.ui.state.PurchaseFilters
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class HistoryFiltersTest {

    private val milk = Product(id = 1, code = "", name = "Leche entera", description = "", price = 1500.0)

    // De la más nueva a la más vieja, como las devuelve Room.
    private val purchases = listOf(
        Purchase(3, LocalDate.of(2026, 6, 20), LocalTime.NOON, "Coto", 300.0),
        Purchase(2, LocalDate.of(2026, 6, 10), LocalTime.NOON, "Disco", 900.0, listOf(milk)),
        Purchase(1, LocalDate.of(2026, 5, 5), LocalTime.NOON, "Coto", 100.0)
    )

    private fun filterIds(query: String = "", filters: PurchaseFilters = PurchaseFilters()) =
        filterPurchases(purchases, query, filters).map { it.id }

    @Test
    fun `sin filtros devuelve todas`() {
        assertEquals(listOf(3, 2, 1), filterIds())
    }

    @Test
    fun `busca por supermercado sin importar las mayusculas`() {
        assertEquals(listOf(3, 1), filterIds(query = "coto"))
    }

    @Test
    fun `busca tambien por nombre de producto`() {
        assertEquals(listOf(2), filterIds(query = "leche"))
    }

    @Test
    fun `filtra por rango de fechas incluyendo los extremos`() {
        val june = PurchaseFilters(dateFrom = LocalDate.of(2026, 6, 10), dateTo = LocalDate.of(2026, 6, 20))
        assertEquals(listOf(3, 2), filterIds(filters = june))
    }

    @Test
    fun `combina supermercado y monto`() {
        assertEquals(listOf(3), filterIds(filters = PurchaseFilters(supermarket = "Coto", minAmount = "200")))
    }

    @Test
    fun `ordena por fecha y por monto`() {
        assertEquals(listOf(3, 2, 1), sortPurchases(purchases, HistorySort.NEWEST).map { it.id })
        assertEquals(listOf(1, 2, 3), sortPurchases(purchases, HistorySort.OLDEST).map { it.id })
        assertEquals(listOf(2, 3, 1), sortPurchases(purchases, HistorySort.HIGHEST).map { it.id })
    }
}
