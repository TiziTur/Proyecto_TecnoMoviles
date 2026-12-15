// Datos que se envían y reciben en la lectura de tickets y en el chat.
package com.undef.superahorroturina.data.network.dto

// ── Lectura de ticket ───────────────────────────────────

data class TicketImageDto(
    val imageBase64: String
)

data class ScanTicketRequest(
    val images: List<TicketImageDto>
)

data class ScannedProductDto(
    val name: String,
    val price: Double,
    val quantity: Int,
    val code: String,
    val description: String,
    val category: String
)

data class ScanTicketResponse(
    val supermarket: String?,
    val date: String?,
    val time: String?,
    val total: Double, // total impreso en el ticket (0 si no se ve)
    val products: List<ScannedProductDto>
)

// ── Vínculo con el catálogo de precios ──────────────────

data class MatchSeedItemDto(
    val name: String,
    val code: String // código de barras
)

data class MatchSeedRequest(
    val products: List<MatchSeedItemDto>
)

data class SeedMatchResultDto(
    val seedMatch: String?,      // producto del catálogo, si se encontró uno seguro
    val candidates: List<String> // opciones parecidas para elegir
)

data class MatchSeedResponse(
    val matches: List<SeedMatchResultDto>
)

data class SeedSearchResultDto(
    val productName: String,
    val brand: String
)

// ── Chat ────────────────────────────────────────────────

data class ChatMessage(
    val role: String, // "user" o "model"
    val text: String
)

data class ChatRequest(
    val message: String,
    val history: List<ChatMessage>
)

data class ChatResponse(
    val reply: String
)
