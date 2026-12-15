// Comparativas de precios entre supermercados.
package com.undef.superahorroturina.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.db.PriceComparisonDao
import com.undef.superahorroturina.data.local.db.PriceComparisonEntity
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.PriceComparisonItemDto
import com.undef.superahorroturina.data.network.dto.PriceComparisonResponse
import com.undef.superahorroturina.data.network.dto.PriceEntryDto
import com.undef.superahorroturina.data.network.dto.PurchaseComparisonResponse
import com.undef.superahorroturina.model.PriceFilters
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PriceComparisonRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionDataStore,
    private val dao: PriceComparisonDao
) {
    private val gson = Gson()

    // Última comparativa guardada, para mostrar algo mientras carga o sin conexión.
    suspend fun getSavedComparisons(): List<PriceComparisonItemDto> = dao.getAll().map { it.toDto() }

    // Pide una página de productos al servidor. offset = desde qué producto empezar.
    suspend fun getComparisons(filters: PriceFilters, offset: Int): ApiResult<PriceComparisonResponse> = apiCall {
        val token = session.bearerToken.first()
        val response = api.getPriceComparisons(
            token = token,
            query = filters.query,
            category = filters.category,
            brand = filters.brand,
            minPrice = filters.minPrice.toIntOrNull(),
            maxPrice = filters.maxPrice.toIntOrNull(),
            sort = filters.sort,
            offset = offset
        )
        if (response.isSuccessful) {
            val body = response.body()!!
            // Solo se guarda la primera página sin filtros.
            if (filters == PriceFilters() && offset == 0) {
                dao.replaceAll(body.comparisons.map { it.toEntity() })
            }
            ApiResult.Success(body)
        } else {
            ApiResult.Error("No se pudieron cargar los precios (error ${response.code()})")
        }
    }

    // Frase que dice qué supermercado conviene en general.
    suspend fun getCheapestSummary(): ApiResult<String> = apiCall {
        val token = session.bearerToken.first()
        val headline = api.getCheapestSummary(token).body()?.headline
        if (headline != null) ApiResult.Success(headline) else ApiResult.Error("Sin datos")
    }

    // Cuánto habría costado una compra en cada supermercado.
    suspend fun comparePurchase(purchaseId: Int): ApiResult<PurchaseComparisonResponse> = apiCall {
        val token = session.bearerToken.first()
        val response = api.comparePurchase(token, purchaseId)
        if (response.isSuccessful) {
            ApiResult.Success(response.body()!!)
        } else {
            ApiResult.Error("No se pudo comparar la compra (error ${response.code()})")
        }
    }

    // ── Conversión entre el servidor y Room ─────────────

    private fun PriceComparisonItemDto.toEntity() = PriceComparisonEntity(
        productName = productName,
        brand = brand,
        category = category,
        pricesJson = gson.toJson(prices),
        cheapestAt = cheapestAt,
        cheapestPrice = cheapestPrice,
        maxSavings = maxSavings,
        savingsPct = savingsPct
    )

    private fun PriceComparisonEntity.toDto() = PriceComparisonItemDto(
        productName = productName,
        brand = brand,
        category = category,
        prices = gson.fromJson(pricesJson, object : TypeToken<List<PriceEntryDto>>() {}.type),
        cheapestAt = cheapestAt,
        cheapestPrice = cheapestPrice,
        maxSavings = maxSavings,
        savingsPct = savingsPct
    )
}
