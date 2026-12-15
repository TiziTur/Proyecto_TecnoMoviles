// Pantalla que muestra cuánto habría costado la misma compra en otros supermercados.
package com.undef.superahorroturina.ui.screens.purchase

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.network.dto.PurchaseComparisonResponse
import com.undef.superahorroturina.data.network.dto.PurchaseProductMatchDto
import com.undef.superahorroturina.data.network.dto.PurchaseSupermarketComparisonDto
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.ui.theme.Red600
import com.undef.superahorroturina.util.toMoney
import com.undef.superahorroturina.util.toTitleCase
import kotlin.math.abs

@Composable
fun PurchaseComparisonScreen(onBack: () -> Unit, viewModel: PurchaseComparisonViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val comparison = uiState.comparison

    KlarityScreen(title = stringResource(R.string.screen_purchase_comparison), onBack = onBack) {
        when {
            uiState.isLoading -> LoadingContent(stringResource(R.string.purchase_comparison_loading))
            comparison == null -> ErrorContent(uiState.error, onRetry = { viewModel.load() })
            else -> ComparisonList(comparison)
        }
    }
}

@Composable
private fun ComparisonList(comparison: PurchaseComparisonResponse) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { PaidCard(comparison) }
        item {
            Text(
                stringResource(R.string.purchase_comparison_prices_date, comparison.pricesDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (comparison.comparisons.isEmpty()) {
            item { EmptyContent(Icons.Default.SearchOff, stringResource(R.string.purchase_comparison_no_data)) }
        }
        // Vienen ordenados: primero el más barato.
        items(comparison.comparisons) { supermarket -> SupermarketCard(supermarket) }
        if (comparison.unmatchedProducts.isNotEmpty()) {
            item {
                Text(
                    stringResource(
                        R.string.purchase_comparison_unmatched,
                        comparison.unmatchedProducts.joinToString(", ")
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// Lo que pagó el usuario y cuánto podía ahorrar.
@Composable
private fun PaidCard(comparison: PurchaseComparisonResponse) {
    val cheapest = comparison.comparisons.firstOrNull()

    GradientCard {
        Text(
            stringResource(R.string.purchase_comparison_bought_at, comparison.supermarket),
            style = MaterialTheme.typography.labelLarge
        )
        Text(comparison.userTotal.toMoney(), style = MaterialTheme.typography.headlineLarge)
        if (cheapest != null && cheapest.savings > 0) {
            Text(
                stringResource(
                    R.string.purchase_comparison_could_save,
                    cheapest.savings.toMoney(),
                    cheapest.supermarket.toTitleCase()
                )
            )
        }
    }
}

// Un supermercado con el total estimado. Al tocarlo muestra el precio de cada producto.
@Composable
private fun SupermarketCard(comparison: PurchaseSupermarketComparisonDto) {
    var isExpanded by remember { mutableStateOf(false) }
    val isCheaper = comparison.savings >= 0

    KlarityCard(Modifier.clip(MaterialTheme.shapes.large).clickable { isExpanded = !isExpanded }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBox(Icons.Default.Store)
            Column(Modifier.weight(1f)) {
                Text(comparison.supermarket.toTitleCase(), style = MaterialTheme.typography.titleSmall)
                Text(
                    stringResource(R.string.purchase_comparison_matched, comparison.matchedCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(comparison.total.toMoney(), style = MaterialTheme.typography.titleMedium)
                val sign = if (isCheaper) "-" else "+"
                Badge("$sign${abs(comparison.savingsPct)}%", if (isCheaper) Green else Red600)
            }
        }
        AnimatedVisibility(isExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                comparison.products.forEach { product -> ProductRow(product) }
            }
        }
    }
}

// Precio de un producto en ese supermercado contra lo que pagó el usuario.
@Composable
private fun ProductRow(product: PurchaseProductMatchDto) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(product.ticketName, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            if (product.matchedName.isNotEmpty()) {
                Text(
                    product.matchedName.toTitleCase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        if (product.matchedName.isEmpty()) {
            Text(stringResource(R.string.purchase_comparison_no_price), style = MaterialTheme.typography.labelSmall)
        } else {
            Text(
                product.sepaPrice.toMoney(),
                style = MaterialTheme.typography.labelLarge,
                color = if (product.sepaPrice <= product.ticketPrice) Green else Red600
            )
        }
    }
}
