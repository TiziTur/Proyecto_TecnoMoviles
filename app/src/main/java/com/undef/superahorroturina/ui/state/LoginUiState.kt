package com.undef.superahorroturina.ui.state

// Datos que muestra la pantalla de inicio de sesión.
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val hasEmailError: Boolean = false,
    val isLoading: Boolean = false,
    val error: String = "",
    val userName: String = "",              // nombre del último usuario, para saludarlo
    val isBiometricEnabled: Boolean = false, // ya puede entrar con la huella
    val offerBiometric: Boolean = false      // preguntar si quiere activar la huella
)
