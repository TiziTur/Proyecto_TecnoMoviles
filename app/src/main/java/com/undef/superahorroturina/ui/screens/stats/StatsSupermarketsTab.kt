// Pestaña "Supermercados": cómo se reparte el gasto y cuánto se gasta por compra en cada uno.
package com.undef.superahorroturina.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.DonutChart
import com.undef.superahorroturina.ui.components.KlarityCard
import com.undef.superahorroturina.ui.components.PercentRow
import com.undef.superahorroturina.ui.components.SectionHeader
import com.undef.superahorroturina.ui.state.StatsUiState
import com.undef.superahorroturina.util.toMoney

@Composable
fun StatsSupermarketsTab(uiState: StatsUiState) {
    SectionHeader(stringResource(R.string.stats_by_supermarket))
    KlarityCard {
        DonutChart(
            data = uiState.supermarketStats,
            centerLabel = stringResource(R.string.stat_total_spent),
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        val total = uiState.supermarketStats.sumOf { it.amount }
        uiState.supermarketStats.forEachIndexed { index, stat -> PercentRow(stat, total, index) }
    }

    SectionHeader(stringResource(R.string.stats_avg_ticket))
    KlarityCard {
        uiState.avgTicketBySupermarket.forEach { stat ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stat.label)
                Text(stat.amount.toMoney(), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
