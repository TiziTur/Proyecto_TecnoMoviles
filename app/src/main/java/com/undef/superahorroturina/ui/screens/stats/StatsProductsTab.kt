// Pestaña "Productos": en qué se gasta más, qué aumentó y cada cuánto se compra.
package com.undef.superahorroturina.ui.screens.stats

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.state.StatsUiState
import com.undef.superahorroturina.ui.theme.Red600
import com.undef.superahorroturina.util.toMoney

@Composable
fun StatsProductsTab(uiState: StatsUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            label = stringResource(R.string.stats_purchases_this_month),
            value = uiState.purchaseCountThisMonth.toString(),
            icon = Icons.Default.EventRepeat,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = stringResource(R.string.stats_avg_items),
            value = "%.1f".format(uiState.avgItemsPerPurchase),
            icon = Icons.Default.ShoppingBasket,
            modifier = Modifier.weight(1f)
        )
    }

    SectionHeader(stringResource(R.string.stats_top_products))
    KlarityCard {
        if (uiState.topProducts.isEmpty()) Text(stringResource(R.string.stats_no_data))
        val total = uiState.topProducts.sumOf { it.amount }
        uiState.topProducts.forEachIndexed { index, stat -> PercentRow(stat, total, index) }
    }

    SectionHeader(stringResource(R.string.stats_price_increases))
    KlarityCard {
        if (uiState.priceIncreases.isEmpty()) Text(stringResource(R.string.stats_no_data))
        uiState.priceIncreases.forEach { change ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(change.productName, maxLines = 1)
                    Text(
                        "${change.oldPrice.toMoney()} → ${change.newPrice.toMoney()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Badge("+${change.pctChange.toInt()}%", Red600)
            }
        }
    }
}
