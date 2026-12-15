// Productos de una compra: agregar, editar y eliminar.
// Después de cada cambio en el servidor se actualiza Room.
package com.undef.superahorroturina.data.repository

import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.db.ProductDao
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.ProductRequest
import com.undef.superahorroturina.data.toDomain
import com.undef.superahorroturina.data.toEntity
import com.undef.superahorroturina.model.Product
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionDataStore,
    private val productDao: ProductDao
) {
    suspend fun getProduct(id: Int): Product? = productDao.getById(id)?.toDomain()

    suspend fun createProduct(purchaseId: Int, product: ProductRequest): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.createProduct(token, purchaseId, product)
        if (response.isSuccessful) {
            productDao.upsert(response.body()!!.toEntity())
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo agregar el producto (error ${response.code()})")
        }
    }

    suspend fun updateProduct(purchaseId: Int, productId: Int, product: ProductRequest): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.updateProduct(token, purchaseId, productId, product)
        if (response.isSuccessful) {
            productDao.upsert(response.body()!!.toEntity())
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo modificar el producto (error ${response.code()})")
        }
    }

    suspend fun deleteProduct(purchaseId: Int, productId: Int): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.deleteProduct(token, purchaseId, productId)
        if (response.isSuccessful) {
            productDao.delete(productId)
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo eliminar el producto (error ${response.code()})")
        }
    }
}
