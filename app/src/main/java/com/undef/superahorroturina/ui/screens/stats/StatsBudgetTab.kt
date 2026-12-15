// Pestaña "Presupuesto": cuánto se gastó del límite mensual y en qué días se gasta más.
package com.undef.superahorroturina.ui.screens.stats

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.BarChart
import com.undef.superahorroturina.ui.components.KlarityCard
import com.undef.superahorroturina.ui.components.ProgressBar
import com.undef.superahorroturina.ui.components.SectionHeader
import com.undef.superahorroturina.ui.state.StatsUiState
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.ui.theme.Orange
import com.undef.superahorroturina.ui.theme.Red600
import com.undef.superahorroturina.util.toMoney

@Composable
fun StatsBudgetTab(uiState: StatsUiState) {
    SectionHeader(stringResource(R.string.stats_budget_title))
    KlarityCard {
        if (uiState.monthlyLimit == 0.0) {
            Text(stringResource(R.string.stats_budget_no_limit))
        } else {
            BudgetContent(uiState)
        }
    }

    SectionHeader(stringResource(R.string.stats_weekday_spending))
    KlarityCard { BarChart(uiState.weekdayStats) }
}

@Composable
private fun BudgetContent(uiState: StatsUiState) {
    val progress = (uiState.currentMonthSpent / uiState.monthlyLimit).toFloat()
    val color = when {
        progress > 1f -> Red600
        progress > 0.8f -> Orange
        else -> Green
    }

    Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, color = color)
    ProgressBar(progress, color)
    Text("${uiState.currentMonthSpent.toMoney()} / ${uiState.monthlyLimit.toMoney()}")

    // Estimación de fin de mes, en rojo si se va a pasar del límite.
    val willExceed = uiState.projectedMonthSpent > uiState.monthlyLimit
    Text(
        stringResource(
            if (willExceed) R.string.stats_projection_over else R.string.stats_projection,
            uiState.projectedMonthSpent.toMoney()
        ),
        style = MaterialTheme.typography.bodySmall,
        color = if (willExceed) Red600 else MaterialTheme.colorScheme.onSurfaceVariant
    )
}
