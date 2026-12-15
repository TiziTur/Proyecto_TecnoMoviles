// Todas las rutas del servidor. Retrofit convierte cada función en un pedido HTTP.
package com.undef.superahorroturina.data.network

import com.undef.superahorroturina.data.network.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Inicio de sesión ──
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    // ── Usuario ──
    @PUT("users/me")
    suspend fun updateMe(
        @Header("Authorization") token: String,
        @Body body: UpdateUserRequest
    ): Response<UserDto>

    // ── Supermercados ──
    @GET("supermarkets")
    suspend fun getSupermarkets(): Response<List<SupermarketDto>>

    // ── Compras ──
    @GET("purchases")
    suspend fun getPurchases(
        @Header("Authorization") token: String
    ): Response<List<PurchaseDto>>

    @GET("purchases/{id}")
    suspend fun getPurchase(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<PurchaseDto>

    @POST("purchases")
    suspend fun createPurchase(
        @Header("Authorization") token: String,
        @Body body: PurchaseRequest
    ): Response<PurchaseDto>

    @PUT("purchases/{id}")
    suspend fun updatePurchase(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: PurchaseRequest
    ): Response<PurchaseDto>

    @DELETE("purchases/{id}")
    suspend fun deletePurchase(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>

    // ── Productos ──
    @POST("purchases/{purchaseId}/products")
    suspend fun createProduct(
        @Header("Authorization") token: String,
        @Path("purchaseId") purchaseId: Int,
        @Body body: ProductRequest
    ): Response<ProductDto>

    @PUT("purchases/{purchaseId}/products/{productId}")
    suspend fun updateProduct(
        @Header("Authorization") token: String,
        @Path("purchaseId") purchaseId: Int,
        @Path("productId") productId: Int,
        @Body body: ProductRequest
    ): Response<ProductDto>

    @DELETE("purchases/{purchaseId}/products/{productId}")
    suspend fun deleteProduct(
        @Header("Authorization") token: String,
        @Path("purchaseId") purchaseId: Int,
        @Path("productId") productId: Int
    ): Response<Unit>

    // ── Lectura de ticket con IA ──
    @POST("purchases/{purchaseId}/scan-ticket")
    suspend fun scanTicket(
        @Header("Authorization") token: String,
        @Path("purchaseId") purchaseId: Int,
        @Body body: ScanTicketRequest
    ): Response<ScanTicketResponse>

    // ── Chat con IA ──
    @POST("chat")
    suspend fun chat(
        @Header("Authorization") token: String,
        @Body body: ChatRequest
    ): Response<ChatResponse>

    // ── Comparativa de precios ──
    @GET("prices/compare")
    suspend fun getPriceComparisons(
        @Header("Authorization") token: String,
        @Query("query")    query: String? = null,
        @Query("category") category: String? = null,
        @Query("brand")    brand: String? = null,
        @Query("minPrice") minPrice: Int? = null,
        @Query("maxPrice") maxPrice: Int? = null,
        @Query("sort")     sort: String? = null,
        @Query("offset")   offset: Int? = null
    ): Response<PriceComparisonResponse>

    @GET("prices/cheapest-summary")
    suspend fun getCheapestSummary(
        @Header("Authorization") token: String
    ): Response<CheapestSummaryResponse>

    // ── Comparar una compra en otros supermercados ──
    @GET("purchases/{purchaseId}/compare")
    suspend fun comparePurchase(
        @Header("Authorization") token: String,
        @Path("purchaseId") purchaseId: Int
    ): Response<PurchaseComparisonResponse>

    // ── Vincular productos con el catálogo ──
    @POST("products/match-seed")
    suspend fun matchSeedProducts(
        @Header("Authorization") token: String,
        @Body body: MatchSeedRequest
    ): Response<MatchSeedResponse>

    @GET("products/seed-search")
    suspend fun searchSeedProducts(
        @Header("Authorization") token: String,
        @Query("query") query: String
    ): Response<List<SeedSearchResultDto>>
}
