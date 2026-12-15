// Colores de la app. Theme.kt los reparte entre el modo claro y el oscuro.
package com.undef.superahorroturina.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ── Azul (color principal) ──────────────────────────────
val Blue400 = Color(0xFF60A5FA)
val Blue600 = Color(0xFF2563EB)
val BlueSoft = Color(0xFFDBEAFE)
val BlueDark = Color(0xFF1E3358)

// ── Celeste (color secundario) ──────────────────────────
val Cyan400 = Color(0xFF22D3EE)
val Cyan700 = Color(0xFF0E7490)
val CyanSoft = Color(0xFFCFFAFE)
val CyanDark = Color(0xFF12394A)

// ── Colores con significado ─────────────────────────────
val Green = Color(0xFF059669)  // ahorro, todo bien
val Orange = Color(0xFFD97706) // atención
val Red400 = Color(0xFFF87171) // error (modo oscuro)
val Red600 = Color(0xFFDC2626) // error, aumento de precio
val RedSoft = Color(0xFFFEE2E2)
val RedDark = Color(0xFF7F1D1D)

// ── Modo claro ──────────────────────────────────────────
val LightBackground = Color(0xFFF4F6FA)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEAEEF6)
val LightBorder = Color(0xFFD5DCE8)
val LightText = Color(0xFF1A202C)
val LightTextSoft = Color(0xFF4A5568)

// ── Modo oscuro ─────────────────────────────────────────
val DarkBackground = Color(0xFF0C0F18)
val DarkSurface = Color(0xFF1A2030)
val DarkSurfaceVariant = Color(0xFF252C42)
val DarkBorder = Color(0xFF36405F)
val DarkText = Color(0xFFEEF2FF)
val DarkTextSoft = Color(0xFFB0BDD4)

// Degradado de las tarjetas destacadas. Arriba siempre va texto blanco.
val KlarityGradient = Brush.linearGradient(listOf(Blue600, Cyan700))

// Colores de los gráficos, en orden.
val ChartColors = listOf(
    Color(0xFF3B82F6), Color(0xFF06B6D4), Color(0xFF10B981),
    Color(0xFFF59E0B), Color(0xFFEF4444), Color(0xFF8B5CF6)
)
