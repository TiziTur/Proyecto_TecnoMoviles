// Pantalla que compara el precio de un mismo producto en distintos supermercados.
// Los filtros están en PriceFilterSheet.kt y la tarjeta de cada producto en PriceCard.kt.
package com.undef.superahorroturina.ui.screens.prices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Tune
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
import com.undef.superahorroturina.ui.state.PriceComparisonUiState

@Composable
fun PriceComparisonScreen(onBack: () -> Unit, viewModel: PriceComparisonViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    var showFilters by remember { mutableStateOf(false) }

    KlarityScreen(title = stringResource(R.string.screen_price_comparison), onBack = onBack) {
        Column {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                KlarityTextField(
                    value = filters.query,
                    onValueChange = { viewModel.onFiltersChange(filters.copy(query = it)) },
                    label = stringResource(R.string.search_product),
                    icon = Icons.Default.Search,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { showFilters = true }) {
                    Icon(Icons.Default.Tune, stringResource(R.string.history_filters))
                }
            }
            CategoryChips(
                counts = uiState.categoryCounts,
                selected = filters.category,
                onSelect = { viewModel.onFiltersChange(filters.copy(category = it)) }
            )
            when {
                uiState.isLoading && uiState.products.isEmpty() -> LoadingContent()
                uiState.error.isNotEmpty() && uiState.products.isEmpty() ->
                    ErrorContent(uiState.error, onRetry = { viewModel.retry() })
                uiState.products.isEmpty() ->
                    EmptyContent(Icons.Default.SearchOff, stringResource(R.string.prices_empty))
                else -> PriceList(uiState, onEndReached = { viewModel.loadMore() })
            }
        }
    }

    if (showFilters) {
        PriceFilterSheet(
            filters = filters,
            brands = uiState.brands,
            onFiltersChange = { viewModel.onFiltersChange(it) },
            onDismiss = { showFilters = false }
        )
    }
}

// Botones de categorías con la cantidad de productos de cada una.
@Composable
private fun CategoryChips(counts: Map<String, Int>, selected: String, onSelect: (String) -> Unit) {
    val categories = categoryStyles.keys.filter { it in counts } // en orden y solo las que tienen productos

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            FilterChip(
                selected = category == selected,
                onClick = { onSelect(if (category == selected) "" else category) }, // tocar de nuevo la quita
                label = { Text("$category (${counts[category]})") },
                leadingIcon = {
                    Icon(styleOf(category).icon, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            )
        }
    }
}

@Composable
private fun PriceList(uiState: PriceComparisonUiState, onEndReached: () -> Unit) {
    // Mientras se actualiza, una línea de carga arriba de la lista.
    if (uiState.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            if (uiState.error.isNotEmpty()) {
                FormError(uiState.error)
            } else {
                Text(
                    stringResource(R.string.prices_showing, uiState.products.size, uiState.total),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(uiState.products) { product -> PriceCard(product) }
        item {
            // Este último elemento se crea recién al llegar al final: ahí se pide la página siguiente.
            LaunchedEffect(uiState.products.size) { onEndReached() }
            if (uiState.isLoadingMore) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else {
                Text(
                    stringResource(R.string.prices_source, uiState.source),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
