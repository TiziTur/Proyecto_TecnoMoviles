// Lógica del chat: guarda los mensajes y le manda las preguntas a la IA.
package com.undef.superahorroturina.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.undef.superahorroturina.data.network.dto.ChatMessage
import com.undef.superahorroturina.data.repository.ApiResult
import com.undef.superahorroturina.data.repository.ChatRepository
import com.undef.superahorroturina.ui.state.ChatUiMessage
import com.undef.superahorroturina.ui.state.ChatUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChange(text: String) = _uiState.update { it.copy(inputText = text) }

    fun sendMessage(text: String) {
        if (text.isBlank() || _uiState.value.isSending) return

        // Los mensajes anteriores, para que la IA recuerde la conversación.
        val history = _uiState.value.messages.map { message ->
            ChatMessage(role = if (message.isUser) "user" else "model", text = message.text)
        }

        _uiState.update {
            it.copy(messages = it.messages + ChatUiMessage(text, isUser = true), inputText = "", isSending = true)
        }

        viewModelScope.launch {
            val reply = when (val result = chatRepository.sendMessage(text, history)) {
                is ApiResult.Success -> result.data
                is ApiResult.Error -> result.message
            }
            _uiState.update {
                it.copy(messages = it.messages + ChatUiMessage(reply, isUser = false), isSending = false)
            }
        }
    }
}
