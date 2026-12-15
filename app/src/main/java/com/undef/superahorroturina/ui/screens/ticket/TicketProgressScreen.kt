// Pantalla de espera: se ve mientras la IA lee el ticket y mientras se guardan los productos.
package com.undef.superahorroturina.ui.screens.ticket

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.KlarityScreen
import com.undef.superahorroturina.ui.components.ProgressBar
import com.undef.superahorroturina.ui.state.TicketScanState
import com.undef.superahorroturina.ui.theme.KlarityGradient

@Composable
fun TicketProgressScreen(state: TicketScanState, onCancel: () -> Unit) {
    KlarityScreen(title = stringResource(R.string.purchase_ticket)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {
            ScanAnimation()

            if (state is TicketScanState.Inserting) {
                Text(
                    stringResource(R.string.ticket_saving, state.saved + 1, state.total),
                    style = MaterialTheme.typography.titleMedium
                )
                ProgressBar(state.saved.toFloat() / state.total, MaterialTheme.colorScheme.primary)
            } else {
                Text(stringResource(R.string.ticket_scanning), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.ticket_scanning_hint),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(onClick = onCancel) { Text(stringResource(R.string.action_cancel)) }
            }
        }
    }
}

// Dibujo de un ticket con una línea que sube y baja, como un escáner.
@Composable
private fun ScanAnimation() {
    val transition = rememberInfiniteTransition(label = "escaner")
    val position by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "linea"
    )

    Box(Modifier.size(140.dp)) {
        Icon(
            Icons.AutoMirrored.Filled.ReceiptLong,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().padding(16.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        )
        Box(
            Modifier
                .offset(y = 136.dp * position)
                .fillMaxWidth()
                .height(4.dp)
                .background(KlarityGradient)
        )
    }
}
