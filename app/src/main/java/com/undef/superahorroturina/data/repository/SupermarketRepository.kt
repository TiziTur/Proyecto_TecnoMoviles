// Lista de supermercados para elegir al crear una compra.
package com.undef.superahorroturina.data.repository

import com.undef.superahorroturina.data.local.db.SupermarketDao
import com.undef.superahorroturina.data.local.db.SupermarketEntity
import com.undef.superahorroturina.data.network.ApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupermarketRepository @Inject constructor(
    private val api: ApiService,
    private val supermarketDao: SupermarketDao
) {
    // Si todavía no hay nada guardado, muestra la lista básica.
    fun getSupermarketsFlow(): Flow<List<String>> =
        supermarketDao.getAll().map { saved ->
            saved.map { it.name }.ifEmpty { defaultSupermarkets }
        }

    suspend fun refreshSupermarkets(): ApiResult<Unit> = apiCall {
        val response = api.getSupermarkets()
        if (response.isSuccessful) {
            supermarketDao.replaceAll(response.body()!!.map { SupermarketEntity(it.name) })
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudieron cargar los supermercados")
        }
    }

    private companion object {
        val defaultSupermarkets = listOf("Carrefour", "Changomas", "Coto", "Dia", "Disco", "Jumbo", "Vea", "Otro")
    }
}
