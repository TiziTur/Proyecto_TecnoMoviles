// Tema de la app: aplica los colores, las letras y las formas a todas las pantallas.
package com.undef.superahorroturina.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Blue600,
    onPrimary = LightSurface,
    primaryContainer = BlueSoft,
    onPrimaryContainer = Blue600,
    secondary = Cyan700,
    onSecondary = LightSurface,
    secondaryContainer = CyanSoft,
    onSecondaryContainer = Cyan700,
    background = LightBackground,
    onBackground = LightText,
    surface = LightSurface,
    onSurface = LightText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSoft,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurface,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightBorder,
    outlineVariant = LightBorder,
    error = Red600,
    onError = LightSurface,
    errorContainer = RedSoft,
    onErrorContainer = Red600
)

private val DarkColorScheme = darkColorScheme(
    primary = Blue400,
    onPrimary = DarkBackground,
    primaryContainer = BlueDark,
    onPrimaryContainer = Blue400,
    secondary = Cyan400,
    onSecondary = DarkBackground,
    secondaryContainer = CyanDark,
    onSecondaryContainer = Cyan400,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSoft,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurface,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Red400,
    onError = DarkBackground,
    errorContainer = RedDark,
    onErrorContainer = Red400
)

// Esquinas redondeadas de botones, campos y tarjetas.
private val KlarityShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SuperAhorroTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    // Los íconos de la barra de estado (hora, batería) se ponen claros u oscuros según el tema.
    val activity = LocalView.current.context as? Activity
    val view = LocalView.current
    if (activity != null) {
        SideEffect {
            WindowCompat.getInsetsController(activity.window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        shapes = KlarityShapes,
        content = content
    )
}
