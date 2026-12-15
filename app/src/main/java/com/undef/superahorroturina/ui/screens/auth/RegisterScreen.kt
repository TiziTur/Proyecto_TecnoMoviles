// Pantalla para crear una cuenta.
package com.undef.superahorroturina.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    KlarityScreen(title = stringResource(R.string.register_title), onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                stringResource(R.string.register_subtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            KlarityCard {
                KlarityTextField(
                    value = uiState.firstName,
                    onValueChange = { viewModel.onFirstNameChange(it) },
                    label = stringResource(R.string.field_first_name),
                    icon = Icons.Default.Person,
                    capitalization = KeyboardCapitalization.Words
                )
                KlarityTextField(
                    value = uiState.lastName,
                    onValueChange = { viewModel.onLastNameChange(it) },
                    label = stringResource(R.string.field_last_name),
                    icon = Icons.Default.Person,
                    capitalization = KeyboardCapitalization.Words
                )
                KlarityTextField(
                    value = uiState.email,
                    onValueChange = { viewModel.onEmailChange(it) },
                    label = stringResource(R.string.field_email),
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )
                KlarityTextField(
                    value = uiState.phone,
                    onValueChange = { viewModel.onPhoneChange(it) },
                    label = stringResource(R.string.field_phone),
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )
                PasswordField(
                    value = uiState.password,
                    onValueChange = { viewModel.onPasswordChange(it) },
                    label = stringResource(R.string.field_password)
                )
                PasswordField(
                    value = uiState.confirmPassword,
                    onValueChange = { viewModel.onConfirmPasswordChange(it) },
                    label = stringResource(R.string.field_confirm_password)
                )
                FormError(uiState.error)
                KlarityButton(
                    text = stringResource(R.string.action_create_account),
                    onClick = { viewModel.register(onRegisterSuccess) },
                    loading = uiState.isLoading
                )
            }
        }
    }
}
