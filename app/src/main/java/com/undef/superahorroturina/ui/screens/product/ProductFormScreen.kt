// Pantalla para agregar o editar un producto de una compra.
package com.undef.superahorroturina.ui.screens.product

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.util.toMoney

@Composable
fun ProductFormScreen(onBack: () -> Unit, viewModel: ProductFormViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val title = if (viewModel.isEditing) R.string.product_edit_title else R.string.product_new_title

    // Abre el lector de códigos de barras de Google y completa el campo "Código".
    val scanBarcode = {
        GmsBarcodeScanning.getClient(context)
            .startScan()
            .addOnSuccessListener { barcode -> viewModel.onCodeChange(barcode.rawValue ?: "") }
    }

    KlarityScreen(title = stringResource(title), onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            KlarityCard {
                KlarityTextField(
                    value = uiState.code,
                    onValueChange = { viewModel.onCodeChange(it) },
                    label = stringResource(R.string.field_code),
                    icon = Icons.Default.QrCode,
                    keyboardType = KeyboardType.Number,
                    trailingIcon = {
                        IconButton(onClick = { scanBarcode() }) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                stringResource(R.string.action_scan_barcode),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
                KlarityTextField(
                    value = uiState.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    label = stringResource(R.string.field_name),
                    icon = Icons.AutoMirrored.Filled.Label,
                    capitalization = KeyboardCapitalization.Words,
                    error = if (uiState.hasNameError) stringResource(R.string.error_name) else ""
                )
                KlarityTextField(
                    value = uiState.description,
                    onValueChange = { viewModel.onDescriptionChange(it) },
                    label = stringResource(R.string.field_description),
                    icon = Icons.Default.Description,
                    capitalization = KeyboardCapitalization.Sentences
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KlarityTextField(
                        value = uiState.price,
                        onValueChange = { viewModel.onPriceChange(it) },
                        label = stringResource(R.string.field_price),
                        icon = Icons.Default.AttachMoney,
                        keyboardType = KeyboardType.Decimal,
                        error = if (uiState.hasPriceError) stringResource(R.string.error_price) else "",
                        modifier = Modifier.weight(1.5f)
                    )
                    KlarityTextField(
                        value = uiState.quantity,
                        onValueChange = { viewModel.onQuantityChange(it) },
                        label = stringResource(R.string.field_quantity),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            GradientCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.product_subtotal))
                    Text(uiState.subtotal.toMoney(), style = MaterialTheme.typography.titleLarge)
                }
            }
            FormError(uiState.error)
            KlarityButton(
                text = stringResource(R.string.action_save),
                onClick = { viewModel.save(onSaved = onBack) },
                loading = uiState.isSaving
            )
        }
    }
}
