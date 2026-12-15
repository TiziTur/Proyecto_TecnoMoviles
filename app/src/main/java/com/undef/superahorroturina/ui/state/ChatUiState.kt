package com.undef.superahorroturina.ui.state

// Datos que muestra el chat.
data class ChatUiState(
    val messages: List<ChatUiMessage> = emptyList(),
    val inputText: String = "",
    val isSending: Boolean = false
)

data class ChatUiMessage(
    val text: String,
    val isUser: Boolean // true = lo escribió el usuario, false = lo escribió la IA
)
