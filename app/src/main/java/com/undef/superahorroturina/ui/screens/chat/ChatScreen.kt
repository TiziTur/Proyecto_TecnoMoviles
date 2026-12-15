// Pantalla de chat: el usuario pregunta sobre sus compras y la IA responde.
package com.undef.superahorroturina.ui.screens.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.EmptyContent
import com.undef.superahorroturina.ui.components.KlarityScreen
import com.undef.superahorroturina.ui.state.ChatUiMessage

@Composable
fun ChatScreen(onBack: () -> Unit, viewModel: ChatViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()

    // Cuando llega un mensaje nuevo, baja hasta el final.
    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) listState.animateScrollToItem(uiState.messages.lastIndex)
    }

    KlarityScreen(title = stringResource(R.string.home_ai_assistant), onBack = onBack) {
        Column(Modifier.fillMaxSize().imePadding()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.messages.isEmpty()) {
                    item { SuggestedQuestions(onClick = { viewModel.sendMessage(it) }) }
                }
                items(uiState.messages) { message -> ChatBubble(message) }
                if (uiState.isSending) {
                    item { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) }
                }
            }
            MessageInput(
                text = uiState.inputText,
                onTextChange = { viewModel.onInputChange(it) },
                onSend = { viewModel.sendMessage(uiState.inputText) },
                enabled = !uiState.isSending
            )
        }
    }
}

// Saludo y preguntas de ejemplo. Se ven solo cuando el chat está vacío.
@Composable
private fun SuggestedQuestions(onClick: (String) -> Unit) {
    Column {
        EmptyContent(Icons.Default.AutoAwesome, stringResource(R.string.chat_welcome))
        stringArrayResource(R.array.chat_suggestions).forEach { question ->
            SuggestionChip(
                onClick = { onClick(question) },
                label = { Text(question) },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

// Globo de un mensaje: los del usuario a la derecha y los de la IA a la izquierda.
@Composable
private fun ChatBubble(message: ChatUiMessage) {
    val colors = MaterialTheme.colorScheme
    val corner = if (message.isUser) RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
        else RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Text(
            message.text,
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(if (message.isUser) colors.primary else colors.surface, corner)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (message.isUser) colors.onPrimary else colors.onSurface
        )
    }
}

// Campo para escribir y botón de enviar.
@Composable
private fun MessageInput(text: String, onTextChange: (String) -> Unit, onSend: () -> Unit, enabled: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            placeholder = { Text(stringResource(R.string.chat_placeholder)) },
            modifier = Modifier.weight(1f),
            shape = MaterialTheme.shapes.extraLarge,
            maxLines = 4
        )
        FilledIconButton(onClick = onSend, enabled = enabled && text.isNotBlank(), modifier = Modifier.size(52.dp)) {
            Icon(Icons.AutoMirrored.Filled.Send, stringResource(R.string.action_send))
        }
    }
}
