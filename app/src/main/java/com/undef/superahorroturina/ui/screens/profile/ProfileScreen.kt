// Pantalla "Mi perfil": muestra los datos del usuario y permite modificarlos.
package com.undef.superahorroturina.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.ui.components.*
import com.undef.superahorroturina.ui.navigation.Routes
import com.undef.superahorroturina.ui.state.ProfileUiState

@Composable
fun ProfileScreen(onTabClick: (String) -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    KlarityScreen(
        title = stringResource(R.string.screen_profile),
        actions = {
            if (uiState.isEditing) {
                IconButton(onClick = { viewModel.cancelEditing() }) {
                    Icon(Icons.Default.Close, stringResource(R.string.action_cancel))
                }
            } else {
                IconButton(onClick = { viewModel.startEditing() }) {
                    Icon(Icons.Default.Edit, stringResource(R.string.action_edit))
                }
            }
        },
        bottomBar = { BottomBar(Routes.Profile.route, onTabClick) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ProfileHeader(uiState)
            KlarityCard {
                // Los campos se pueden escribir solo mientras se está editando.
                KlarityTextField(
                    value = uiState.firstName,
                    onValueChange = { viewModel.onFirstNameChange(it) },
                    label = stringResource(R.string.field_first_name),
                    icon = Icons.Default.Person,
                    capitalization = KeyboardCapitalization.Words,
                    enabled = uiState.isEditing
                )
                KlarityTextField(
                    value = uiState.lastName,
                    onValueChange = { viewModel.onLastNameChange(it) },
                    label = stringResource(R.string.field_last_name),
                    icon = Icons.Default.Person,
                    capitalization = KeyboardCapitalization.Words,
                    enabled = uiState.isEditing
                )
                KlarityTextField(
                    value = uiState.email,
                    onValueChange = { viewModel.onEmailChange(it) },
                    label = stringResource(R.string.field_email),
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    enabled = uiState.isEditing
                )
                KlarityTextField(
                    value = uiState.phone,
                    onValueChange = { viewModel.onPhoneChange(it) },
                    label = stringResource(R.string.field_phone),
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone,
                    enabled = uiState.isEditing
                )
                FormError(uiState.error)
                if (uiState.isEditing) {
                    KlarityButton(
                        text = stringResource(R.string.action_save),
                        onClick = { viewModel.save() },
                        loading = uiState.isSaving
                    )
                }
            }
        }
    }
}

// Tarjeta de arriba: círculo con las iniciales, nombre y correo.
@Composable
private fun ProfileHeader(uiState: ProfileUiState) {
    val initials = uiState.firstName.take(1) + uiState.lastName.take(1)

    GradientCard {
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(80.dp)
                .background(Color.White.copy(alpha = 0.2f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(initials.uppercase(), style = MaterialTheme.typography.headlineMedium)
        }
        Text(
            "${uiState.firstName} ${uiState.lastName}",
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = MaterialTheme.typography.titleLarge
        )
        Text(uiState.email, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}
