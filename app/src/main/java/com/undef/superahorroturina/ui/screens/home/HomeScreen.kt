// Pantalla de inicio: gasto del mes, herramientas con IA y últimas compras.
package com.undef.superahorroturina.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.navigation.Routes
import com.undef.superahorroturina.ui.state.HomeUiState
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.util.toMoney
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onTabClick: (String) -> Unit,
    onNewPurchaseClick: () -> Unit,
    onPurchaseClick: (Int) -> Unit,
    onSettingsClick: () -> Unit,
    onChatClick: () -> Unit,
    onPricesClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope() // abrir y cerrar el menú es una animación, va en una corrutina

    // Actualiza las compras cada vez que se vuelve a esta pantalla.
    LifecycleResumeEffect(Unit) {
        viewModel.loadPurchases()
        onPauseOrDispose { }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SideMenu(
                userName = uiState.userName,
                onChatClick = onChatClick,
                onPricesClick = onPricesClick,
                onSettingsClick = onSettingsClick,
                onLogoutClick = { viewModel.logout(onLogout) },
                onClose = { scope.launch { drawerState.close() } }
            )
        }
    ) {
        KlarityScreen(
            title = stringResource(R.string.app_name),
            navigationIcon = {
                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                    Icon(Icons.Default.Menu, stringResource(R.string.action_menu))
                }
            },
            actions = {
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, stringResource(R.string.screen_settings))
                }
            },
            bottomBar = { BottomBar(Routes.Home.route, onTabClick) },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onNewPurchaseClick,
                    icon = { Icon(Icons.Default.Add, stringResource(R.string.action_new_purchase)) },
                    text = { Text(stringResource(R.string.action_new_purchase)) },
                    containerColor = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            if (uiState.isLoading && uiState.recentPurchases.isEmpty()) {
                LoadingContent()
            } else {
                HomeContent(uiState, viewModel::refresh, onTabClick, onPurchaseClick, onChatClick, onPricesClick)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onTabClick: (String) -> Unit,
    onPurchaseClick: (Int) -> Unit,
    onChatClick: () -> Unit,
    onPricesClick: () -> Unit
) {
    // Permite deslizar hacia abajo para actualizar.
    PullToRefreshBox(isRefreshing = uiState.isRefreshing, onRefresh = onRefresh) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.home_welcome, uiState.userName),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            item { MonthCard(uiState.totalThisMonth, uiState.monthlyLimit) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard(
                        label = stringResource(R.string.stat_purchases),
                        value = uiState.purchaseCount.toString(),
                        icon = Icons.Default.ShoppingCart,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_supermarkets),
                        value = uiState.supermarketCount.toString(),
                        icon = Icons.Default.Store,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item { SectionHeader(stringResource(R.string.home_tools_title)) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ToolCard(
                        title = stringResource(R.string.home_ai_assistant),
                        subtitle = stringResource(R.string.home_ai_assistant_subtitle),
                        icon = Icons.Default.AutoAwesome,
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onChatClick,
                        modifier = Modifier.weight(1f)
                    )
                    ToolCard(
                        title = stringResource(R.string.home_comparison_card_title),
                        subtitle = stringResource(R.string.home_comparison_card_subtitle),
                        icon = Icons.Default.Balance,
                        color = Green,
                        onClick = onPricesClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item { CheapestCard(uiState.cheapestHeadline, onPricesClick) }
            item {
                SectionHeader(
                    title = stringResource(R.string.home_recent),
                    actionLabel = stringResource(R.string.action_see_all),
                    onAction = { onTabClick(Routes.History.route) }
                )
            }
            if (uiState.recentPurchases.isEmpty()) {
                item { EmptyContent(Icons.Default.ShoppingBag, stringResource(R.string.home_empty)) }
            }
            items(uiState.recentPurchases) { purchase ->
                PurchaseCard(purchase, onClick = { onPurchaseClick(purchase.id) })
            }
        }
    }
}

// Gasto del mes y cuánto queda del presupuesto.
@Composable
private fun MonthCard(spent: Double, limit: Double) {
    val progress = if (limit > 0) (spent / limit).toFloat() else 0f

    // Blanco = bien, amarillo = cerca del límite, rosado = se pasó.
    val barColor = when {
        progress > 1f -> Color(0xFFFCA5A5)
        progress > 0.8f -> Color(0xFFFDE047)
        else -> Color.White
    }

    GradientCard {
        Text(stringResource(R.string.home_month_total), style = MaterialTheme.typography.labelLarge)
        Text(spent.toMoney(), style = MaterialTheme.typography.headlineLarge)
        ProgressBar(progress, barColor, trackColor = Color.White.copy(alpha = 0.25f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.home_budget_of, limit.toMoney()),
                style = MaterialTheme.typography.bodySmall
            )
            Text("${(progress * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = barColor)
        }
    }
}

// Acceso a una herramienta (chat o comparativa).
@Composable
private fun ToolCard(
    title: String, subtitle: String, icon: ImageVector, color: Color, onClick: () -> Unit, modifier: Modifier
) {
    KlarityCard(modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onClick)) {
        IconBox(icon, color)
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

// Dónde conviene comprar, según los precios de referencia.
@Composable
private fun CheapestCard(headline: String?, onClick: () -> Unit) {
    KlarityCard(Modifier.clip(MaterialTheme.shapes.large).clickable(onClick = onClick)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBox(Icons.Default.TipsAndUpdates)
            Column {
                Text(stringResource(R.string.home_cheapest_question), style = MaterialTheme.typography.titleSmall)
                Text(
                    when {
                        headline == null -> stringResource(R.string.home_cheapest_calculating)
                        headline.isEmpty() -> stringResource(R.string.home_cheapest_no_data)
                        else -> headline
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Menú lateral ────────────────────────────────────────

@Composable
private fun SideMenu(
    userName: String,
    onChatClick: () -> Unit,
    onPricesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onClose: () -> Unit
) {
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(16.dp)) {
            GradientCard {
                KlarityLogo(48.dp)
                Text(stringResource(R.string.home_welcome, userName), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(16.dp))
            MenuItem(Icons.Default.AutoAwesome, stringResource(R.string.home_ai_assistant)) { onClose(); onChatClick() }
            MenuItem(Icons.Default.Balance, stringResource(R.string.screen_price_comparison)) { onClose(); onPricesClick() }
            MenuItem(Icons.Default.Settings, stringResource(R.string.screen_settings)) { onClose(); onSettingsClick() }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            MenuItem(Icons.AutoMirrored.Filled.Logout, stringResource(R.string.action_logout), onLogoutClick)
        }
    }
}

@Composable
private fun MenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    NavigationDrawerItem(
        icon = { Icon(icon, contentDescription = null) },
        label = { Text(label) },
        selected = false,
        onClick = onClick
    )
}
