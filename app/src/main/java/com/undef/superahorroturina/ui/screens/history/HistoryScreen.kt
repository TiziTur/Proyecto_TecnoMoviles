// Pantalla de historial: lista de compras con buscador, filtros y exportación a CSV.
package com.undef.superahorroturina.ui.screens.history

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.navigation.Routes
import com.undef.superahorroturina.ui.state.PurchaseFilters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onTabClick: (String) -> Unit,
    onPurchaseClick: (Int) -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }
    var purchaseToDelete by remember { mutableStateOf<Purchase?>(null) }
    val context = LocalContext.current

    LifecycleResumeEffect(Unit) {
        viewModel.loadPurchases()
        onPauseOrDispose { }
    }

    KlarityScreen(
        title = stringResource(R.string.screen_history),
        actions = {
            IconButton(onClick = {
                viewModel.exportToCsv { uri ->
                    // Intent para compartir el archivo con otra app (Gmail, Drive, WhatsApp...).
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, null))
                }
            }) {
                Icon(Icons.Default.Share, stringResource(R.string.action_export_csv))
            }
        },
        bottomBar = { BottomBar(Routes.History.route, onTabClick) }
    ) {
        if (uiState.isLoading && uiState.purchases.isEmpty()) {
            LoadingContent()
            return@KlarityScreen
        }

        PullToRefreshBox(isRefreshing = uiState.isRefreshing, onRefresh = { viewModel.refresh() }) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        KlarityTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.searchQuery.value = it },
                            label = stringResource(R.string.history_search),
                            icon = Icons.Default.Search,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { showFilters = !showFilters }) {
                            Icon(Icons.Default.Tune, stringResource(R.string.history_filters))
                        }
                    }
                }
                item {
                    AnimatedVisibility(visible = showFilters) {
                        FilterPanel(filters, onFiltersChange = { viewModel.filters.value = it })
                    }
                }
                item {
                    SupermarketChips(
                        supermarkets = uiState.supermarkets,
                        selected = filters.supermarket,
                        onSelect = { viewModel.filters.value = filters.copy(supermarket = it) }
                    )
                }
                item {
                    val count = uiState.purchases.size
                    Text(
                        pluralStringResource(R.plurals.purchase_count, count, count),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (uiState.purchases.isEmpty()) {
                    item { EmptyContent(Icons.Default.SearchOff, stringResource(R.string.history_empty)) }
                }
                items(uiState.purchases, key = { it.id }) { purchase ->
                    SwipeToDelete(onSwipe = { purchaseToDelete = purchase }) {
                        PurchaseCard(purchase, onClick = { onPurchaseClick(purchase.id) })
                    }
                }
            }
        }
    }

    purchaseToDelete?.let { purchase ->
        ConfirmDialog(
            message = stringResource(R.string.dialog_delete_purchase_msg),
            onConfirm = {
                viewModel.deletePurchase(purchase.id)
                purchaseToDelete = null
            },
            onDismiss = { purchaseToDelete = null }
        )
    }

    if (uiState.error.isNotEmpty()) {
        MessageDialog(uiState.error, onDismiss = { viewModel.clearError() })
    }
}

// Botones para filtrar por supermercado. "Todos" no filtra nada.
@Composable
private fun SupermarketChips(supermarkets: List<String>, selected: String, onSelect: (String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selected.isEmpty(),
                onClick = { onSelect("") },
                label = { Text(stringResource(R.string.action_all)) }
            )
        }
        items(supermarkets) { supermarket ->
            FilterChip(
                selected = supermarket == selected,
                onClick = { onSelect(supermarket) },
                label = { Text(supermarket) }
            )
        }
    }
}

// Filtros por fecha y por monto.
@Composable
private fun FilterPanel(filters: PurchaseFilters, onFiltersChange: (PurchaseFilters) -> Unit) {
    KlarityCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateField(
                date = filters.dateFrom,
                onDateChange = { onFiltersChange(filters.copy(dateFrom = it)) },
                label = stringResource(R.string.history_date_from),
                modifier = Modifier.weight(1f)
            )
            DateField(
                date = filters.dateTo,
                onDateChange = { onFiltersChange(filters.copy(dateTo = it)) },
                label = stringResource(R.string.history_date_to),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KlarityTextField(
                value = filters.minAmount,
                onValueChange = { onFiltersChange(filters.copy(minAmount = it)) },
                label = stringResource(R.string.history_amount_min),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
            KlarityTextField(
                value = filters.maxAmount,
                onValueChange = { onFiltersChange(filters.copy(maxAmount = it)) },
                label = stringResource(R.string.history_amount_max),
                keyboardType = KeyboardType.Number,
                modifier = Modifier.weight(1f)
            )
        }
        TextButton(onClick = { onFiltersChange(PurchaseFilters()) }) {
            Text(stringResource(R.string.action_clear))
        }
    }
}

// Permite deslizar una tarjeta hacia la izquierda para eliminarla.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDelete(onSwipe: () -> Unit, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) onSwipe()
            false // la tarjeta vuelve a su lugar: se borra recién cuando el usuario confirma
        }
    )
    SwipeToDismissBox(
        state = state,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.large)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(end = 24.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    Icons.Default.Delete,
                    stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    ) {
        content()
    }
}
