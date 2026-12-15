package com.undef.superahorroturina.ui.state

import com.undef.superahorroturina.data.network.dto.ScanTicketResponse
import com.undef.superahorroturina.model.Purchase

// Datos que muestra el detalle de una compra.
data class PurchaseDetailUiState(
    val isLoading: Boolean = true,
    val purchase: Purchase? = null,
    val error: String = ""
)

// Pasos de la lectura del ticket con IA.
sealed class TicketScanState {
    object Idle : TicketScanState()     // sin empezar
    object Scanning : TicketScanState() // la IA está leyendo
    data class Confirm(                 // el usuario revisa lo que leyó la IA
        val ticket: ScanTicketResponse,
        val items: List<ScannedProductUi>,
        val updatePurchase: Boolean = true // usar el supermercado y la fecha del ticket
    ) : TicketScanState()
    data class Inserting(val saved: Int, val total: Int) : TicketScanState() // guardando productos
    data class Error(val message: String) : TicketScanState()
}

// Un producto leído del ticket, que se puede corregir antes de guardar.
data class ScannedProductUi(
    val name: String,
    val price: Double,
    val quantity: Int,
    val code: String,
    val description: String,
    val category: String,
    val seedMatch: String?,          // producto del catálogo al que está vinculado
    val seedCandidates: List<String> // productos parecidos para elegir
)
