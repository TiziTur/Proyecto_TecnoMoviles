// Gráficos de la pantalla de Estadísticas.
package com.undef.superahorroturina.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.undef.superahorroturina.model.StatSummary
import com.undef.superahorroturina.ui.theme.ChartColors
import com.undef.superahorroturina.ui.theme.KlarityGradient
import com.undef.superahorroturina.util.toMoney
import com.undef.superahorroturina.util.toShortMoney

// Número que va de 0 a 1 al abrir la pantalla. Hace que los gráficos "crezcan".
@Composable
private fun rememberGrowAnimation(): Float {
    val animation = remember { Animatable(0f) }
    LaunchedEffect(Unit) { animation.animateTo(1f, tween(800)) }
    return animation.value
}

// Gráfico de barras verticales. La barra más alta es la del monto más grande.
@Composable
fun BarChart(data: List<StatSummary>) {
    val max = data.maxOf { it.amount }
    val animation = rememberGrowAnimation()

    Row(
        modifier = Modifier.fillMaxWidth().height(190.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { stat ->
            val height = if (max > 0) (stat.amount / max).toFloat() else 0f
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    if (stat.amount > 0) stat.amount.toShortMoney() else "",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(140.dp * height * animation + 3.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(KlarityGradient)
                )
                Text(
                    stat.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

// Gráfico de anillo con el total en el centro. Cada porción usa un color de ChartColors.
@Composable
fun DonutChart(data: List<StatSummary>, centerLabel: String, modifier: Modifier = Modifier) {
    val total = data.sumOf { it.amount }
    val animation = rememberGrowAnimation()

    Box(modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(14.dp)) {
            var startAngle = -90f // empieza arriba
            data.forEachIndexed { index, stat ->
                val angle = (stat.amount / total * 360).toFloat() * animation
                drawArc(
                    color = ChartColors[index % ChartColors.size],
                    startAngle = startAngle,
                    sweepAngle = angle,
                    useCenter = false,
                    topLeft = Offset.Zero,
                    size = Size(size.width, size.height),
                    style = Stroke(width = 26.dp.toPx())
                )
                startAngle += angle
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(total.toShortMoney(), style = MaterialTheme.typography.titleLarge)
            Text(
                centerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Fila con nombre, monto, porcentaje y una barra de color.
@Composable
fun PercentRow(stat: StatSummary, total: Double, index: Int) {
    val color = ChartColors[index % ChartColors.size]
    val percent = if (total > 0) (stat.amount / total).toFloat() else 0f

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stat.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
            Text(
                "${stat.amount.toMoney()} · ${(percent * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge
            )
        }
        ProgressBar(percent, color)
    }
}
