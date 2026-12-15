// Tests del formato de montos, fechas, textos y del archivo CSV.
package com.undef.superahorroturina.util

import com.undef.superahorroturina.model.Product
import com.undef.superahorroturina.model.Purchase
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class FormattersTest {

    @Test
    fun `los montos se muestran con el formato argentino`() {
        assertEquals("$ 1.500,50", 1500.5.toMoney())
        assertEquals("$ 1.500", 1500.0.toMoney()) // sin centavos si es redondo
        assertEquals("$ 206.135,25", 206135.25.toMoney())
    }

    @Test
    fun `en los campos de texto el precio va sin decimales de mas`() {
        assertEquals("1500", 1500.0.toInputText())
        assertEquals("1500.5", 1500.5.toInputText())
    }

    @Test
    fun `los montos cortos usan k y M`() {
        assertEquals("$500", 500.0.toShortMoney())
        assertEquals("$15k", 15000.0.toShortMoney())
        assertEquals("$1,2M", 1_200_000.0.toShortMoney())
    }

    @Test
    fun `las fechas se muestran como dia, mes y anio`() {
        assertEquals("18/12/2026", LocalDate.of(2026, 12, 18).toText())
    }

    @Test
    fun `toTitleCase deja en mayuscula solo la primera letra de cada palabra`() {
        assertEquals("Carrefour Express", "CARREFOUR EXPRESS".toTitleCase())
    }

    @Test
    fun `el CSV tiene una linea por producto y respeta las comas del nombre`() {
        val product = Product(id = 1, code = "779", name = "Galletitas, surtidas", description = "", price = 900.0, quantity = 2)
        val purchase = Purchase(1, LocalDate.of(2026, 12, 18), LocalTime.NOON, "Coto", 1800.0, listOf(product))

        val lines = buildPurchasesCsv(listOf(purchase)).lines()

        assertEquals(2, lines.size) // título + 1 producto
        assertEquals("\"2026-12-18\",\"12:00\",\"Coto\",\"1800.0\",\"779\",\"Galletitas, surtidas\",\"900.0\",\"2\"", lines[1])
    }
}
