// Pantalla de bienvenida: muestra el logo con una animación y pasa a la siguiente pantalla.
package com.undef.superahorroturina.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.KlarityLogo
import com.undef.superahorroturina.ui.theme.KlarityGradient
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onLoggedIn: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val logoScale = remember { Animatable(0.5f) }
    val textAlpha = remember { Animatable(0f) }

    // Se ejecuta una sola vez, al abrir la pantalla.
    LaunchedEffect(Unit) {
        logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) // rebote
        textAlpha.animateTo(1f, tween(400))                                             // aparece
        delay(600)
        if (viewModel.isLoggedIn()) onLoggedIn() else onLoggedOut()
    }

    Box(
        modifier = Modifier.fillMaxSize().background(KlarityGradient),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(Modifier.scale(logoScale.value)) { KlarityLogo(96.dp) }
            Column(Modifier.alpha(textAlpha.value), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(stringResource(R.string.splash_subtitle), color = Color.White)
            }
        }
    }
}
