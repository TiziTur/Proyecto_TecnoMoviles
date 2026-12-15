// Pantalla de estadísticas. Tiene 4 pestañas y cada una está en su propio archivo.
package com.undef.superahorroturina.ui.screens.stats

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.BottomBar
import com.undef.superahorroturina.ui.components.EmptyContent
import com.undef.superahorroturina.ui.components.KlarityScreen
import com.undef.superahorroturina.ui.components.LoadingContent
import com.undef.superahorroturina.ui.navigation.Routes

@Composable
fun StatsScreen(onTabClick: (String) -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.stats_tab_general),
        stringResource(R.string.stats_tab_budget),
        stringResource(R.string.stats_tab_supermarkets),
        stringResource(R.string.stats_tab_products)
    )

    KlarityScreen(
        title = stringResource(R.string.screen_stats),
        bottomBar = { BottomBar(Routes.Stats.route, onTabClick) }
    ) {
        if (uiState.isLoading) {
            LoadingContent()
            return@KlarityScreen
        }
        if (uiState.totalAllTime == 0.0) {
            EmptyContent(Icons.Default.BarChart, stringResource(R.string.stats_empty))
            return@KlarityScreen
        }

        Column {
            ScrollableTabRow(selectedTab, containerColor = Color.Transparent, edgePadding = 8.dp) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = index == selectedTab,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // key: al cambiar de pestaña se arma de nuevo y los gráficos se animan otra vez.
            key(selectedTab) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> StatsGeneralTab(uiState)
                        1 -> StatsBudgetTab(uiState)
                        2 -> StatsSupermarketsTab(uiState)
                        3 -> StatsProductsTab(uiState)
                    }
                }
            }
        }
    }
}
