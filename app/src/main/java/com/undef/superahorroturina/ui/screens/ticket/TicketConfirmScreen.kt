// Pantalla para revisar lo que leyó la IA antes de guardarlo.
// Compara la suma de los productos con el total impreso en el ticket para detectar errores.
package com.undef.superahorroturina.ui.screens.ticket

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.state.ScannedProductUi
import com.undef.superahorroturina.ui.state.TicketScanState
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.ui.theme.Orange
import com.undef.superahorroturina.util.toMoney
import kotlin.math.abs

@Composable
fun TicketConfirmScreen(state: TicketScanState.Confirm, viewModel: TicketViewModel) {
    // Posición del producto que se está editando o vinculando. null = ninguno.
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var linkIndex by remember { mutableStateOf<Int?>(null) }

    KlarityScreen(
        title = stringResource(R.string.ticket_confirm_title),
        onBack = { viewModel.cancelScan() },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                    KlarityButton(
                        text = stringResource(R.string.ticket_confirm_save, state.items.size),
                        onClick = { viewModel.saveItems() },
                        enabled = state.items.isNotEmpty()
                    )
                }
            }
        }
    ) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TotalCheckCard(
                    sum = state.items.sumOf { it.price * it.quantity },
                    ticketTotal = state.ticket.total
                )
            }
            if (state.ticket.supermarket != null && state.ticket.date != null) {
                item { UpdatePurchaseRow(state, onChange = { viewModel.setUpdatePurchase(it) }) }
            }
            itemsIndexed(state.items) { index, item ->
                ScannedProductCard(
                    item = item,
                    onEdit = { editIndex = index },
                    onDelete = { viewModel.removeItem(index) },
                    onLinkClick = { linkIndex = index }
                )
            }
        }
    }

    editIndex?.let { index ->
        EditProductDialog(
            item = state.items[index],
            onSave = { item ->
                viewModel.updateItem(index, item)
                editIndex = null
            },
            onDismiss = { editIndex = null }
        )
    }

    linkIndex?.let { index ->
        val item = state.items[index]
        CatalogSheet(
            candidates = item.seedCandidates,
            onSearch = { viewModel.searchCatalog(it) },
            onSelect = { name ->
                viewModel.updateItem(index, item.copy(seedMatch = name))
                linkIndex = null
            },
            onDismiss = { linkIndex = null }
        )
    }
}

// Verde si la suma coincide con el total del ticket, naranja si no.
@Composable
private fun TotalCheckCard(sum: Double, ticketTotal: Double) {
    val matches = abs(sum - ticketTotal) < 1 // tolera centavos de redondeo
    val color = if (matches) Green else Orange

    KlarityCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBox(if (matches) Icons.Default.CheckCircle else Icons.Default.Warning, color)
            Column {
                Text(sum.toMoney(), style = MaterialTheme.typography.titleLarge)
                Text(
                    when {
                        ticketTotal == 0.0 -> stringResource(R.string.ticket_total_unknown)
                        matches -> stringResource(R.string.ticket_total_ok)
                        else -> stringResource(R.string.ticket_total_mismatch, ticketTotal.toMoney())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = color
                )
            }
        }
    }
}

// Casilla para usar el supermercado y la fecha del ticket en la compra.
@Composable
private fun UpdatePurchaseRow(state: TicketScanState.Confirm, onChange: (Boolean) -> Unit) {
    val date = state.ticket.date.orEmpty().split("-").reversed().joinToString("/") // 2026-06-05 -> 05/06/2026

    Row(
        modifier = Modifier.fillMaxWidth().toggleable(value = state.updatePurchase, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Checkbox(checked = state.updatePurchase, onCheckedChange = null)
        Text(
            stringResource(R.string.ticket_use_data, state.ticket.supermarket.orEmpty(), date),
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// Un producto leído, con sus botones para corregir, quitar y vincular con el catálogo.
@Composable
private fun ScannedProductCard(
    item: ScannedProductUi,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onLinkClick: () -> Unit
) {
    val style = styleOf(item.category)

    KlarityCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(style.icon, style.color)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                Text(
                    "${item.quantity} × ${item.price.toMoney()}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, stringResource(R.string.action_edit)) }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onLinkClick),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val color = if (item.seedMatch != null) Green else MaterialTheme.colorScheme.onSurfaceVariant
            Icon(
                if (item.seedMatch != null) Icons.Default.Link else Icons.Default.Search,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Text(
                item.seedMatch ?: stringResource(R.string.catalog_no_match),
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
