// Pantalla con el detalle de una compra: datos, ticket y productos.
package com.undef.superahorroturina.ui.screens.purchase

import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.model.Purchase
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.screens.ticket.TicketCard
import com.undef.superahorroturina.ui.screens.ticket.TicketConfirmScreen
import com.undef.superahorroturina.ui.screens.ticket.TicketProgressScreen
import com.undef.superahorroturina.ui.screens.ticket.TicketViewModel
import com.undef.superahorroturina.ui.state.TicketScanState
import com.undef.superahorroturina.util.toMoney
import com.undef.superahorroturina.util.toText

@Composable
fun PurchaseDetailScreen(
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    onCompareClick: (Int) -> Unit,
    onAddProductClick: (Int) -> Unit,
    onEditProductClick: (Int, Int) -> Unit,
    viewModel: PurchaseDetailViewModel = hiltViewModel(),
    ticketViewModel: TicketViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scanState by ticketViewModel.scanState.collectAsStateWithLifecycle()
    val purchase = uiState.purchase

    LifecycleResumeEffect(Unit) {
        viewModel.loadPurchase()
        onPauseOrDispose { }
    }

    // Durante la lectura del ticket, "atrás" vuelve al detalle. Mientras se guarda no hace nada.
    BackHandler(enabled = scanState !is TicketScanState.Idle) {
        if (scanState !is TicketScanState.Inserting) ticketViewModel.cancelScan()
    }

    // Mientras se lee un ticket se muestran otras pantallas en lugar del detalle.
    when (val state = scanState) {
        is TicketScanState.Scanning, is TicketScanState.Inserting ->
            TicketProgressScreen(state, onCancel = { ticketViewModel.cancelScan() })

        is TicketScanState.Confirm ->
            TicketConfirmScreen(state, ticketViewModel)

        else -> when {
            purchase != null -> PurchaseDetailContent(
                purchase = purchase,
                error = uiState.error,
                ticketViewModel = ticketViewModel,
                onBack = onBack,
                onEditClick = { onEditClick(purchase.id) },
                onCompareClick = { onCompareClick(purchase.id) },
                onAddProductClick = { onAddProductClick(purchase.id) },
                onEditProductClick = { productId -> onEditProductClick(purchase.id, productId) },
                onDeleteProduct = { productId -> viewModel.deleteProduct(productId) },
                onDeletePurchase = { viewModel.deletePurchase(onDeleted = onBack) }
            )
            uiState.isLoading -> LoadingContent()
            else -> ErrorContent(uiState.error, onRetry = { viewModel.loadPurchase() })
        }
    }

    if (scanState is TicketScanState.Error) {
        MessageDialog(
            message = (scanState as TicketScanState.Error).message,
            onDismiss = { ticketViewModel.cancelScan() }
        )
    }
}

@Composable
private fun PurchaseDetailContent(
    purchase: Purchase,
    error: String,
    ticketViewModel: TicketViewModel,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onCompareClick: () -> Unit,
    onAddProductClick: () -> Unit,
    onEditProductClick: (Int) -> Unit,
    onDeleteProduct: (Int) -> Unit,
    onDeletePurchase: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    KlarityScreen(
        title = purchase.supermarket,
        onBack = onBack,
        actions = {
            IconButton(onClick = { sharePurchase(context, purchase) }) {
                Icon(Icons.Default.Share, stringResource(R.string.action_share_purchase))
            }
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.Edit, stringResource(R.string.action_edit))
            }
            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(
                    Icons.Default.Delete,
                    stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddProductClick) {
                Icon(Icons.Default.Add, stringResource(R.string.action_add_product))
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (error.isNotEmpty()) item { FormError(error) }
            item { PurchaseTotalCard(purchase, onCompareClick) }
            item { TicketCard(ticketViewModel) }
            item { SectionHeader(stringResource(R.string.purchase_products, purchase.products.size)) }
            if (purchase.products.isEmpty()) {
                item { EmptyContent(Icons.Default.ShoppingBasket, stringResource(R.string.purchase_no_products)) }
            }
            items(purchase.products, key = { it.id }) { product ->
                ProductListItem(
                    product = product,
                    onEdit = { onEditProductClick(product.id) },
                    onDelete = { onDeleteProduct(product.id) }
                )
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            message = stringResource(R.string.dialog_delete_purchase_msg),
            onConfirm = {
                showDeleteDialog = false
                onDeletePurchase()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

// Total y fecha de la compra, con el botón para compararla en otros supermercados.
@Composable
private fun PurchaseTotalCard(purchase: Purchase, onCompareClick: () -> Unit) {
    GradientCard {
        Text("${purchase.date.toText()} · ${purchase.time.toText()}", style = MaterialTheme.typography.labelLarge)
        Text(purchase.total.toMoney(), style = MaterialTheme.typography.headlineLarge)
        if (purchase.products.isNotEmpty()) {
            FilledTonalButton(onClick = onCompareClick) {
                Icon(Icons.Default.Balance, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_compare_prices))
            }
        }
    }
}

// Intent para compartir el resumen de la compra con otra app (WhatsApp, Gmail...).
private fun sharePurchase(context: Context, purchase: Purchase) {
    val products = purchase.products.joinToString("\n") { product ->
        "• ${product.name} x${product.quantity}: ${(product.price * product.quantity).toMoney()}"
    }
    val text = """
        |🛒 ${purchase.supermarket} · ${purchase.date.toText()}
        |$products
        |Total: ${purchase.total.toMoney()}
    """.trimMargin()

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, null))
}
