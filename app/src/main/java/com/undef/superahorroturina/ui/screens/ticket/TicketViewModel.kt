// Lógica del ticket de una compra: guardar fotos, leerlas con IA y cargar los productos.
//
// Pasos: Idle -> Scanning (la IA lee) -> Confirm (el usuario revisa) -> Inserting (se guarda) -> Idle
package com.undef.superahorroturina.ui.screens.ticket

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.local.db.TicketPhotoEntity
import com.undef.superahorroturina.data.network.dto.ProductRequest
import com.undef.superahorroturina.data.network.dto.ScanTicketResponse
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.ProductRepository
import com.undef.superahorroturina.data.repository.PurchaseRepository
import com.undef.superahorroturina.data.repository.TicketRepository
import com.undef.superahorroturina.ui.state.ScannedProductUi
import com.undef.superahorroturina.ui.state.TicketScanState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class TicketViewModel @Inject constructor(
    private val ticketRepository: TicketRepository,
    private val productRepository: ProductRepository,
    private val purchaseRepository: PurchaseRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val purchaseId: Int = savedStateHandle["purchaseId"]!! // viene en la ruta

    private val _scanState = MutableStateFlow<TicketScanState>(TicketScanState.Idle)
    val scanState: StateFlow<TicketScanState> = _scanState.asStateFlow()

    private var scanJob: Job? = null // lectura en curso, para poder cancelarla

    // ── Fotos ───────────────────────────────────────────

    val photos: Flow<List<TicketPhotoEntity>> = ticketRepository.getPhotos(purchaseId)

    fun savePhotos(uris: List<Uri>) {
        viewModelScope.launch {
            try {
                ticketRepository.savePhotos(purchaseId, uris)
            } catch (e: Exception) {
                _scanState.value = TicketScanState.Error("No se pudo guardar la foto")
            }
        }
    }

    fun deletePhoto(photo: TicketPhotoEntity) {
        viewModelScope.launch { ticketRepository.deletePhoto(photo) }
    }

    // ── Paso 1: la IA lee el ticket ─────────────────────

    fun scanTicket() {
        scanJob = viewModelScope.launch {
            _scanState.value = TicketScanState.Scanning
            _scanState.value = when (val result = ticketRepository.scanTicket(purchaseId)) {
                is ApiResult.Success -> prepareConfirmation(result.data)
                is ApiResult.Error -> TicketScanState.Error(result.message)
            }
        }
    }

    // Cancela la lectura (o descarta lo leído) y vuelve al detalle de la compra.
    fun cancelScan() {
        scanJob?.cancel()
        _scanState.value = TicketScanState.Idle
    }

    // Busca cada producto en el catálogo de precios y arma la lista para revisar.
    private suspend fun prepareConfirmation(ticket: ScanTicketResponse): TicketScanState {
        val matches = ticketRepository.matchWithCatalog(ticket.products.map { it.name })
        val items = ticket.products.mapIndexed { index, product ->
            val match = matches.getOrNull(index)
            ScannedProductUi(
                name = product.name,
                price = product.price,
                quantity = product.quantity,
                code = product.code,
                description = product.description,
                category = product.category,
                seedMatch = match?.seedMatch,
                seedCandidates = match?.candidates ?: emptyList()
            )
        }
        return TicketScanState.Confirm(ticket, items)
    }

    // ── Paso 2: el usuario revisa y corrige ─────────────

    fun updateItem(index: Int, item: ScannedProductUi) {
        val state = _scanState.value as? TicketScanState.Confirm ?: return
        _scanState.value = state.copy(items = state.items.mapIndexed { i, old -> if (i == index) item else old })
    }

    fun removeItem(index: Int) {
        val state = _scanState.value as? TicketScanState.Confirm ?: return
        _scanState.value = state.copy(items = state.items.filterIndexed { i, _ -> i != index })
    }

    // Elige si la compra toma el supermercado y la fecha del ticket.
    fun setUpdatePurchase(enabled: Boolean) {
        val state = _scanState.value as? TicketScanState.Confirm ?: return
        _scanState.value = state.copy(updatePurchase = enabled)
    }

    suspend fun searchCatalog(query: String): List<String> = ticketRepository.searchCatalog(query)

    // ── Paso 3: se guardan los productos ────────────────

    fun saveItems() {
        val state = _scanState.value as? TicketScanState.Confirm ?: return
        viewModelScope.launch {
            var failed = 0
            state.items.forEachIndexed { index, item ->
                _scanState.value = TicketScanState.Inserting(saved = index, total = state.items.size)
                val result = productRepository.createProduct(purchaseId, item.toRequest())
                if (result is ApiResult.Error) failed++
            }
            if (state.updatePurchase) updatePurchaseFromTicket(state.ticket)
            purchaseRepository.refreshPurchase(purchaseId) // trae el total nuevo

            _scanState.value = if (failed == 0) TicketScanState.Idle
                else TicketScanState.Error("No se pudieron guardar $failed productos. Cargalos a mano.")
        }
    }

    private fun ScannedProductUi.toRequest() =
        ProductRequest(code, name, description, price, quantity, category, seedMatch)

    // Le pone a la compra el supermercado, la fecha y la hora del ticket (solo si se pudieron leer).
    private suspend fun updatePurchaseFromTicket(ticket: ScanTicketResponse) {
        val supermarket = ticket.supermarket ?: return
        val date = parseOrNull { LocalDate.parse(ticket.date) } ?: return
        val time = parseOrNull { LocalTime.parse(ticket.time) } ?: LocalTime.NOON
        purchaseRepository.updatePurchase(purchaseId, supermarket, date, time)
    }

    // La IA puede devolver una fecha mal escrita: en ese caso se ignora.
    private fun <T> parseOrNull(parse: () -> T): T? = try { parse() } catch (e: Exception) { null }
}
