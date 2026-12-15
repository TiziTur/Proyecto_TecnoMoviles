// Pestaña "General": total gastado, promedio por compra y evolución por mes.
package com.undef.superahorroturina.ui.screens.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Receipt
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
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.ui.theme.Red600
import com.undef.superahorroturina.util.toMoney

@Composable
fun StatsGeneralTab(uiState: StatsUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard(
            label = stringResource(R.string.stat_total_spent),
            value = uiState.totalAllTime.toMoney(),
            icon = Icons.Default.AccountBalanceWallet,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = stringResource(R.string.stat_avg_purchase),
            value = uiState.avgPurchase.toMoney(),
            icon = Icons.Default.Receipt,
            modifier = Modifier.weight(1f)
        )
    }

    SectionHeader(stringResource(R.string.stats_monthly_evolution))
    KlarityCard { BarChart(uiState.monthlyStats) }

    SectionHeader(stringResource(R.string.stats_month_comparison))
    KlarityCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(uiState.currentMonthSpent.toMoney(), style = MaterialTheme.typography.headlineSmall)
            val change = uiState.monthOverMonthPct?.toInt()
            if (change != null) {
                // Gastar más que el mes pasado se muestra en rojo; gastar menos, en verde.
                Badge(if (change > 0) "+$change%" else "$change%", if (change > 0) Red600 else Green)
            }
        }
        Text(
            stringResource(
                if (uiState.monthOverMonthPct == null) R.string.stats_no_previous_month
                else R.string.stats_vs_last_month
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
