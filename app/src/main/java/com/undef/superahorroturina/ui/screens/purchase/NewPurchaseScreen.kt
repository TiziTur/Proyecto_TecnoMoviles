// Pantalla para crear o editar una compra: supermercado, fecha y hora.
package com.undef.superahorroturina.ui.screens.purchase

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*

@Composable
fun NewPurchaseScreen(
    onBack: () -> Unit,
    onSaved: (Int) -> Unit,
    viewModel: NewPurchaseViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title = if (viewModel.isEditing) R.string.purchase_edit_title else R.string.purchase_new_title

    KlarityScreen(title = stringResource(title), onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KlarityCard {
                SupermarketDropdown(
                    selected = uiState.supermarket,
                    options = uiState.supermarkets,
                    onSelect = { viewModel.onSupermarketChange(it) }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DateField(
                        date = uiState.date,
                        onDateChange = { viewModel.onDateChange(it) },
                        label = stringResource(R.string.field_date),
                        modifier = Modifier.weight(1.3f)
                    )
                    TimeField(
                        time = uiState.time,
                        onTimeChange = { viewModel.onTimeChange(it) },
                        label = stringResource(R.string.field_time),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (!viewModel.isEditing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconBox(Icons.Default.Lightbulb)
                    Text(
                        stringResource(R.string.purchase_new_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            FormError(uiState.error)
            KlarityButton(
                text = stringResource(R.string.action_save),
                onClick = { viewModel.save(onSaved) },
                loading = uiState.isSaving,
                enabled = uiState.supermarket.isNotBlank()
            )
        }
    }
}

// Lista desplegable para elegir el supermercado.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SupermarketDropdown(selected: String, options: List<String>, onSelect: (String) -> Unit) {
    var isExpanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = isExpanded, onExpandedChange = { isExpanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.field_supermarket)) },
            leadingIcon = { Icon(Icons.Default.Store, contentDescription = null) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(isExpanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = MaterialTheme.shapes.medium
        )
        ExposedDropdownMenu(expanded = isExpanded, onDismissRequest = { isExpanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        isExpanded = false
                    }
                )
            }
        }
    }
}
