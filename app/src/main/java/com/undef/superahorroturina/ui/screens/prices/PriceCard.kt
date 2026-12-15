// Tarjeta de un producto en la comparativa. Al tocarla muestra el precio en cada supermercado.
package com.undef.superahorroturina.ui.screens.prices

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.network.dto.PriceComparisonItemDto
import com.undef.superahorroturina.data.network.dto.PriceEntryDto
import com.undef.superahorroturina.ui.components.Badge
import com.undef.superahorroturina.ui.components.IconBox
import com.undef.superahorroturina.ui.components.KlarityCard
import com.undef.superahorroturina.ui.components.styleOf
import com.undef.superahorroturina.ui.theme.Green
import com.undef.superahorroturina.util.toMoney
import com.undef.superahorroturina.util.toTitleCase

@Composable
fun PriceCard(product: PriceComparisonItemDto) {
    var isExpanded by remember(product) { mutableStateOf(false) } // se cierra si cambia el producto
    val style = styleOf(product.category)

    KlarityCard(Modifier.clip(MaterialTheme.shapes.large).clickable { isExpanded = !isExpanded }) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconBox(style.icon, style.color)
            Column(Modifier.weight(1f)) {
                Text(
                    product.productName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${product.cheapestPrice.toMoney()} · ${product.cheapestAt.toTitleCase()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Green,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (product.savingsPct > 0) Badge("-${product.savingsPct}%", Green)
        }
        AnimatedVisibility(isExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                product.prices.forEach { entry ->
                    PriceRow(entry, isCheapest = entry.supermarket == product.cheapestAt)
                }
                if (product.maxSavings > 0) {
                    Text(
                        stringResource(
                            R.string.prices_save, product.cheapestAt.toTitleCase(), product.maxSavings.toMoney()
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// Un supermercado con su precio. El más barato va en verde.
@Composable
private fun PriceRow(entry: PriceEntryDto, isCheapest: Boolean) {
    val color = if (isCheapest) Green else MaterialTheme.colorScheme.onSurfaceVariant
    val name = entry.supermarket.toTitleCase()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            if (isCheapest) Icons.Default.CheckCircle else Icons.Default.Store,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Text(
            if (entry.isUserData) stringResource(R.string.prices_paid_by_you, name) else name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall
        )
        Text(entry.price.toMoney(), style = MaterialTheme.typography.labelLarge, color = color)
    }
}
