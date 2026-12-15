// Tickets: guarda las fotos en el celular y las manda a leer con IA.
package com.undef.superahorroturina.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Precision
import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.TicketPhotoStorage
import com.undef.superahorroturina.data.local.db.TicketPhotoDao
import com.undef.superahorroturina.data.local.db.TicketPhotoEntity
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.MatchSeedItemDto
import com.undef.superahorroturina.data.network.dto.MatchSeedRequest
import com.undef.superahorroturina.data.network.dto.ScanTicketRequest
import com.undef.superahorroturina.data.network.dto.ScannedProductDto
import com.undef.superahorroturina.data.network.dto.ScanTicketResponse
import com.undef.superahorroturina.data.network.dto.SeedMatchResultDto
import com.undef.superahorroturina.data.network.dto.TicketImageDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TicketRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val api: ApiService,
    private val session: SessionDataStore,
    private val ticketPhotoDao: TicketPhotoDao
) {
    // ── Fotos ───────────────────────────────────────────

    fun getPhotos(purchaseId: Int): Flow<List<TicketPhotoEntity>> =
        ticketPhotoDao.getByPurchaseId(purchaseId)

    // Achica cada foto, la guarda como archivo y anota su ruta en Room.
    suspend fun savePhotos(purchaseId: Int, uris: List<Uri>) = withContext(Dispatchers.IO) {
        val photos = uris.mapIndexed { index, uri ->
            TicketPhotoEntity(
                purchaseId = purchaseId,
                filePath = TicketPhotoStorage.savePhoto(context.filesDir, purchaseId, readPhoto(uri)),
                displayOrder = index,
                capturedAt = System.currentTimeMillis()
            )
        }
        ticketPhotoDao.insertAll(photos)
    }

    suspend fun deletePhoto(photo: TicketPhotoEntity) {
        File(photo.filePath).delete()
        ticketPhotoDao.delete(photo.id)
    }

    // Se usa al eliminar una compra (las filas de Room se borran solas).
    fun deletePhotoFiles(purchaseId: Int) {
        TicketPhotoStorage.deletePurchasePhotos(context.filesDir, purchaseId)
    }

    // Abre una foto, la endereza y la achica para que no pese tanto al enviarla.
    private suspend fun readPhoto(uri: Uri): ByteArray {
        val request = ImageRequest.Builder(context)
            .data(uri)
            .size(MAX_PHOTO_SIZE)
            .precision(Precision.INEXACT) // no agranda las fotos chicas
            .allowHardware(false)         // permite guardar la imagen como archivo
            .build()
        val image = context.imageLoader.execute(request).drawable ?: error("No se pudo abrir la foto")

        val output = ByteArrayOutputStream()
        image.toBitmap().compress(Bitmap.CompressFormat.JPEG, 85, output)
        return output.toByteArray()
    }

    // ── Lectura con IA ──────────────────────────────────

    // Manda todas las fotos del ticket al servidor y devuelve los productos que encontró.
    suspend fun scanTicket(purchaseId: Int): ApiResult<ScanTicketResponse> = apiCall {
        val token = session.bearerToken.first()
        val response = api.scanTicket(token, purchaseId, ScanTicketRequest(loadImages(purchaseId)))
        val ticket = response.body()
        when {
            !response.isSuccessful || ticket == null ->
                ApiResult.Error("No se pudo leer el ticket. Probá de nuevo en unos segundos.")
            ticket.products.isEmpty() ->
                ApiResult.Error("No se encontró ningún producto. Probá con una foto más nítida.")
            else -> ApiResult.Success(ticket)
        }
    }

    // Convierte las fotos guardadas a Base64, que es como viajan dentro de un JSON.
    private suspend fun loadImages(purchaseId: Int): List<TicketImageDto> = withContext(Dispatchers.IO) {
        getPhotos(purchaseId).first().map { photo ->
            TicketImageDto(Base64.encodeToString(File(photo.filePath).readBytes(), Base64.NO_WRAP))
        }
    }

    // ── Vínculo con el catálogo de precios ──────────────

    // Busca cada producto en el catálogo. Si falla devuelve una lista vacía:
    // los productos se pueden guardar igual, sin vincular.
    suspend fun matchWithCatalog(products: List<ScannedProductDto>): List<SeedMatchResultDto> {
        val result = apiCall {
            val token = session.bearerToken.first()
            val items = products.map { MatchSeedItemDto(it.name, it.code) }
            val response = api.matchSeedProducts(token, MatchSeedRequest(items))
            ApiResult.Success(response.body()?.matches ?: emptyList())
        }
        return if (result is ApiResult.Success) result.data else emptyList()
    }

    // Búsqueda manual en el catálogo.
    suspend fun searchCatalog(query: String): List<String> {
        val result = apiCall {
            val token = session.bearerToken.first()
            val response = api.searchSeedProducts(token, query)
            ApiResult.Success(response.body()?.map { it.productName } ?: emptyList())
        }
        return if (result is ApiResult.Success) result.data else emptyList()
    }

    private companion object {
        const val MAX_PHOTO_SIZE = 3000 // píxeles del lado más largo
    }
}
