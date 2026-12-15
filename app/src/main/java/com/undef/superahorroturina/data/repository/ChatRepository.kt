// Chat: manda la pregunta del usuario al asistente con IA.
package com.undef.superahorroturina.data.repository

import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.ChatMessage
import com.undef.superahorroturina.data.network.dto.ChatRequest
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionDataStore
) {
    // history son los mensajes anteriores, para que el asistente recuerde la conversación.
    suspend fun sendMessage(message: String, history: List<ChatMessage>): ApiResult<String> = apiCall {
        val token = session.bearerToken.first()
        val response = api.chat(token, ChatRequest(message, history))
        if (response.isSuccessful) {
            ApiResult.Success(response.body()!!.reply)
        } else {
            ApiResult.Error("El asistente no está disponible en este momento.")
        }
    }
}
