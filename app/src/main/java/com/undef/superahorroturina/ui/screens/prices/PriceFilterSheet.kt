// Panel con los filtros de la comparativa: orden, marca y rango de precio.
package com.undef.superahorroturina.ui.screens.prices

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.model.PriceFilters
import com.undef.superahorroturina.ui.components.KlarityButton
import com.undef.superahorroturina.ui.components.KlarityTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceFilterSheet(
    filters: PriceFilters,
    brands: List<String>,
    onFiltersChange: (PriceFilters) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(stringResource(R.string.history_filters), style = MaterialTheme.typography.titleLarge)

            // Orden
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SortChip(R.string.prices_sort_savings, "", filters, onFiltersChange)
                SortChip(R.string.prices_sort_asc, "price_asc", filters, onFiltersChange)
                SortChip(R.string.prices_sort_desc, "price_desc", filters, onFiltersChange)
            }

            // Marca
            KlarityTextField(
                value = filters.brand,
                onValueChange = { onFiltersChange(filters.copy(brand = it)) },
                label = stringResource(R.string.prices_brand)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(brands) { brand ->
                    SuggestionChip(
                        onClick = { onFiltersChange(filters.copy(brand = brand)) },
                        label = { Text(brand) }
                    )
                }
            }

            // Precio
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KlarityTextField(
                    value = filters.minPrice,
                    onValueChange = { onFiltersChange(filters.copy(minPrice = it)) },
                    label = stringResource(R.string.prices_min),
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
                KlarityTextField(
                    value = filters.maxPrice,
                    onValueChange = { onFiltersChange(filters.copy(maxPrice = it)) },
                    label = stringResource(R.string.prices_max),
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.weight(1f)
                )
            }

            KlarityButton(stringResource(R.string.action_done), onClick = onDismiss)
            TextButton(
                // Limpia estos filtros, pero mantiene la búsqueda y la categoría.
                onClick = { onFiltersChange(PriceFilters(query = filters.query, category = filters.category)) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.action_clear))
            }
        }
    }
}

@Composable
private fun SortChip(label: Int, sort: String, filters: PriceFilters, onFiltersChange: (PriceFilters) -> Unit) {
    FilterChip(
        selected = filters.sort == sort,
        onClick = { onFiltersChange(filters.copy(sort = sort)) },
        label = { Text(stringResource(label)) }
    )
}
