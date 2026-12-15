// Carteles de la pantalla de revisión: corregir un producto y vincularlo con el catálogo.
package com.undef.superahorroturina.ui.screens.ticket

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.KlarityTextField
import com.undef.superahorroturina.ui.state.ScannedProductUi
import com.undef.superahorroturina.util.toInputText
import kotlinx.coroutines.delay

// Corrige el nombre, la cantidad o el precio cuando la IA leyó mal.
@Composable
fun EditProductDialog(item: ScannedProductUi, onSave: (ScannedProductUi) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf(item.name) }
    var quantity by remember { mutableStateOf(item.quantity.toString()) }
    var price by remember { mutableStateOf(item.price.toInputText()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ticket_edit_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                KlarityTextField(name, { name = it }, stringResource(R.string.field_name))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KlarityTextField(
                        quantity, { quantity = it }, stringResource(R.string.field_quantity),
                        modifier = Modifier.weight(1f),
                        keyboardType = KeyboardType.Number
                    )
                    KlarityTextField(
                        price, { price = it }, stringResource(R.string.field_price),
                        modifier = Modifier.weight(1.5f),
                        keyboardType = KeyboardType.Decimal
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                // Si un número quedó mal escrito, se mantiene el que estaba.
                onSave(
                    item.copy(
                        name = name.ifBlank { item.name },
                        quantity = quantity.toIntOrNull() ?: item.quantity,
                        price = price.replace(",", ".").toDoubleOrNull() ?: item.price
                    )
                )
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } }
    )
}

// Panel para elegir a qué producto del catálogo de precios corresponde.
// onSelect recibe null cuando se elige "No vincular".
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogSheet(
    candidates: List<String>,
    onSearch: suspend (String) -> List<String>,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf(candidates) }

    // Busca cuando el usuario deja de escribir por un momento.
    LaunchedEffect(query) {
        if (query.length >= 2) {
            delay(400)
            results = onSearch(query)
        } else {
            results = candidates
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.catalog_title), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(R.string.catalog_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            KlarityTextField(
                query, { query = it }, stringResource(R.string.search_product), icon = Icons.Default.Search
            )
            LazyColumn(Modifier.heightIn(max = 320.dp)) {
                items(results) { name ->
                    Text(name, Modifier.fillMaxWidth().clickable { onSelect(name) }.padding(vertical = 12.dp))
                }
            }
            TextButton(onClick = { onSelect(null) }) { Text(stringResource(R.string.catalog_unlink)) }
        }
    }
}
