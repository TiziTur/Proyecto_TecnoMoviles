// Compras: pide los datos al servidor y los guarda en Room.
// Las pantallas siempre leen de Room, por eso también funcionan sin conexión.
package com.undef.superahorroturina.data.repository

import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.db.ProductDao
import com.undef.superahorroturina.data.local.db.PurchaseDao
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.PurchaseRequest
import com.undef.superahorroturina.data.toDomain
import com.undef.superahorroturina.data.toEntity
import com.undef.superahorroturina.model.Purchase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PurchaseRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionDataStore,
    private val purchaseDao: PurchaseDao,
    private val productDao: ProductDao,
    private val ticketRepository: TicketRepository
) {
    // Todas las compras guardadas en Room, cada una con sus productos.
    fun getPurchasesFlow(): Flow<List<Purchase>> =
        combine(purchaseDao.getAll(), productDao.getAll()) { purchases, products ->
            purchases.map { purchase ->
                purchase.toDomain(products.filter { it.purchaseId == purchase.id })
            }
        }

    // Una sola compra. Es null si no existe.
    fun getPurchaseFlow(id: Int): Flow<Purchase?> =
        getPurchasesFlow().map { purchases -> purchases.find { it.id == id } }

    // Trae todas las compras del servidor y actualiza Room.
    suspend fun refreshPurchases(): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.getPurchases(token)
        if (response.isSuccessful) {
            val dtos = response.body()!!
            purchaseDao.upsertAll(dtos.map { it.toEntity() })
            purchaseDao.deleteNotIn(dtos.map { it.id })
            productDao.replaceAll(dtos.flatMap { it.products }.map { it.toEntity() })
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudieron cargar las compras (error ${response.code()})")
        }
    }

    // Trae una compra del servidor y la actualiza en Room.
    suspend fun refreshPurchase(id: Int): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.getPurchase(token, id)
        if (response.isSuccessful) {
            val dto = response.body()!!
            purchaseDao.upsert(dto.toEntity())
            productDao.replaceForPurchase(id, dto.products.map { it.toEntity() })
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo cargar la compra (error ${response.code()})")
        }
    }

    // Crea una compra y devuelve su id.
    suspend fun createPurchase(supermarket: String, date: LocalDate, time: LocalTime): ApiResult<Int> = apiCall {
        val token = session.bearerToken.first()
        val request = PurchaseRequest(date.toString(), time.toString(), supermarket)
        val response = api.createPurchase(token, request)
        if (response.isSuccessful) {
            val dto = response.body()!!
            purchaseDao.upsert(dto.toEntity())
            ApiResult.Success(dto.id)
        } else {
            ApiResult.Error("No se pudo crear la compra (error ${response.code()})")
        }
    }

    // Modifica una compra y devuelve su id.
    suspend fun updatePurchase(
        id: Int, supermarket: String, date: LocalDate, time: LocalTime
    ): ApiResult<Int> = apiCall {
        val token = session.bearerToken.first()
        val request = PurchaseRequest(date.toString(), time.toString(), supermarket)
        val response = api.updatePurchase(token, id, request)
        if (response.isSuccessful) {
            purchaseDao.upsert(response.body()!!.toEntity())
            ApiResult.Success(id)
        } else {
            ApiResult.Error("No se pudo modificar la compra (error ${response.code()})")
        }
    }

    suspend fun deletePurchase(id: Int): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.deletePurchase(token, id)
        if (response.isSuccessful) {
            purchaseDao.delete(id)
            ticketRepository.deletePhotoFiles(id)
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo eliminar la compra (error ${response.code()})")
        }
    }
}
