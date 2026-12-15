// Pantalla de inicio de sesión.
package com.undef.superahorroturina.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.state.LoginUiState
import com.undef.superahorroturina.ui.theme.SuperAhorroTheme

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as FragmentActivity // la necesita el cartel de la huella
    val fingerprintTitle = stringResource(R.string.login_fingerprint_title)
    val activateTitle = stringResource(R.string.biometric_enroll_title)

    // Pide la huella y, si es correcta, entra a la app.
    val loginWithFingerprint = {
        viewModel.startBiometricLogin { cipher ->
            showBiometricPrompt(activity, cipher, fingerprintTitle, onSuccess = { authorizedCipher ->
                viewModel.finishBiometricLogin(authorizedCipher, onLoginSuccess)
            })
        }
    }

    // Si la huella está activada, la pide apenas se abre la pantalla.
    LaunchedEffect(uiState.isBiometricEnabled) {
        if (uiState.isBiometricEnabled) loginWithFingerprint()
    }

    LoginContent(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = { viewModel.login(canUseBiometric(activity), onLoginSuccess) },
        onFingerprintClick = loginWithFingerprint,
        onRegisterClick = onRegisterClick
    )

    if (uiState.offerBiometric) {
        BiometricOfferDialog(
            onAccept = {
                showBiometricPrompt(
                    activity, viewModel.getEncryptCipher(), activateTitle,
                    onSuccess = { cipher -> viewModel.enableBiometric(cipher, onLoginSuccess) },
                    onCancel = onLoginSuccess
                )
            },
            onDecline = onLoginSuccess
        )
    }
}

@Composable
private fun LoginContent(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onFingerprintClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBackground())
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        KlarityLogo(72.dp)
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(R.string.splash_subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        KlarityCard {
            Text(
                if (uiState.userName.isEmpty()) stringResource(R.string.login_title)
                else stringResource(R.string.login_welcome_back, uiState.userName),
                style = MaterialTheme.typography.titleLarge
            )
            KlarityTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = stringResource(R.string.field_email),
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                error = if (uiState.hasEmailError) stringResource(R.string.error_email) else ""
            )
            PasswordField(uiState.password, onPasswordChange, stringResource(R.string.field_password))
            FormError(uiState.error)
            KlarityButton(
                text = stringResource(R.string.action_login),
                onClick = onLoginClick,
                loading = uiState.isLoading,
                enabled = uiState.email.isNotBlank() && uiState.password.isNotBlank()
            )
            if (uiState.isBiometricEnabled) {
                OutlinedButton(onClick = onFingerprintClick, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Fingerprint, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.login_fingerprint_title))
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.login_no_account))
            TextButton(onClick = onRegisterClick) { Text(stringResource(R.string.action_register)) }
        }
    }
}

// Pregunta si quiere usar la huella la próxima vez.
@Composable
private fun BiometricOfferDialog(onAccept: () -> Unit, onDecline: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDecline,
        icon = { Icon(Icons.Default.Fingerprint, contentDescription = null) },
        title = { Text(stringResource(R.string.biometric_enroll_title)) },
        text = { Text(stringResource(R.string.biometric_enroll_message)) },
        confirmButton = { TextButton(onClick = onAccept) { Text(stringResource(R.string.action_activate)) } },
        dismissButton = { TextButton(onClick = onDecline) { Text(stringResource(R.string.action_not_now)) } }
    )
}

@Preview(showBackground = true, name = "Modo claro")
@Composable
private fun LoginPreview() {
    SuperAhorroTheme(darkTheme = false) { LoginContent(LoginUiState(), {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F18, name = "Modo oscuro")
@Composable
private fun LoginDarkPreview() {
    SuperAhorroTheme(darkTheme = true) { LoginContent(LoginUiState(), {}, {}, {}, {}, {}) }
}
