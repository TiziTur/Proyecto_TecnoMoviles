// Pantalla de configuración.
package com.undef.superahorroturina.ui.screens.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.undef.superahorroturina.R
import com.undef.superahorroturina.data.local.HistorySort
import com.undef.superahorroturina.ui.components.*

@Composable
fun SettingsScreen(onBack: () -> Unit, viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activity = LocalContext.current as FragmentActivity
    val fingerprintTitle = stringResource(R.string.biometric_enroll_title)

    // Pide permiso para mostrar notificaciones. Si lo aceptan, prende las alertas.
    val notificationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted -> viewModel.onPriceAlertsChange(isGranted) }

    KlarityScreen(title = stringResource(R.string.screen_settings), onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SettingsSection(stringResource(R.string.settings_appearance)) {
                SwitchRow(
                    icon = Icons.Default.DarkMode,
                    title = stringResource(R.string.settings_dark_mode),
                    checked = uiState.darkMode,
                    onCheckedChange = { viewModel.onDarkModeChange(it) }
                )
                LinkRow(
                    icon = Icons.Default.Language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_desc),
                    onClick = { openLanguageSettings(activity) }
                )
            }

            SettingsSection(stringResource(R.string.settings_security)) {
                val isAvailable = canUseBiometric(activity)
                SwitchRow(
                    icon = Icons.Default.Fingerprint,
                    title = stringResource(R.string.settings_biometric_title),
                    subtitle = if (isAvailable) "" else stringResource(R.string.settings_biometric_unavailable),
                    checked = uiState.biometricEnabled,
                    enabled = isAvailable,
                    onCheckedChange = { enabled ->
                        if (enabled) {
                            showBiometricPrompt(
                                activity, viewModel.getEncryptCipher(), fingerprintTitle,
                                onSuccess = { cipher -> viewModel.enableBiometric(cipher) }
                            )
                        } else {
                            viewModel.disableBiometric()
                        }
                    }
                )
            }

            SettingsSection(stringResource(R.string.settings_notifications)) {
                SwitchRow(
                    icon = Icons.Default.NotificationsActive,
                    title = stringResource(R.string.settings_price_alerts),
                    subtitle = stringResource(R.string.settings_price_alerts_desc),
                    checked = uiState.priceAlerts,
                    onCheckedChange = { enabled ->
                        // Desde Android 13 hay que pedir permiso para mostrar notificaciones.
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.onPriceAlertsChange(enabled)
                        }
                    }
                )
            }

            SettingsSection(stringResource(R.string.settings_budget)) {
                KlarityTextField(
                    value = uiState.monthlyLimit,
                    onValueChange = { viewModel.onMonthlyLimitChange(it) },
                    label = stringResource(R.string.settings_budget_hint),
                    icon = Icons.Default.AttachMoney,
                    keyboardType = KeyboardType.Number
                )
            }

            SettingsSection(stringResource(R.string.settings_sort_history)) {
                SortOption(R.string.settings_sort_newest, HistorySort.NEWEST, uiState.historySort, viewModel::onHistorySortChange)
                SortOption(R.string.settings_sort_oldest, HistorySort.OLDEST, uiState.historySort, viewModel::onHistorySortChange)
                SortOption(R.string.settings_sort_highest, HistorySort.HIGHEST, uiState.historySort, viewModel::onHistorySortChange)
            }

            SettingsSection(stringResource(R.string.settings_help)) {
                LinkRow(
                    icon = Icons.Default.Email,
                    title = stringResource(R.string.settings_contact),
                    subtitle = stringResource(R.string.settings_contact_desc),
                    onClick = { sendEmail(activity) }
                )
            }
        }
    }
}

// ── Intents: abren otras apps del celular ───────────────

// Abre la pantalla de Android donde se elige el idioma.
private fun openLanguageSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        // Desde Android 13 cada app puede tener su propio idioma.
        Intent(Settings.ACTION_APP_LOCALE_SETTINGS, Uri.parse("package:${context.packageName}"))
    } else {
        Intent(Settings.ACTION_LOCALE_SETTINGS)
    }
    context.startActivity(intent)
}

// Abre la app de correo con un mensaje nuevo.
private fun sendEmail(context: Context) {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(context.getString(R.string.contact_email)))
        putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.contact_subject))
    }
    context.startActivity(Intent.createChooser(intent, null))
}

// ── Piezas de la pantalla ───────────────────────────────

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    KlarityCard {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        content()
    }
}

// Fila con un interruptor. Se puede tocar en cualquier parte de la fila.
@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String = "",
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            onValueChange = onCheckedChange
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBox(icon)
        RowText(title, subtitle, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

// Fila que abre otra pantalla o app.
@Composable
private fun LinkRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.clickable(onClick = onClick), verticalAlignment = Alignment.CenterVertically) {
        IconBox(icon)
        RowText(title, subtitle, Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null)
    }
}

@Composable
private fun RowText(title: String, subtitle: String, modifier: Modifier) {
    Column(modifier.padding(horizontal = 12.dp)) {
        Text(title)
        if (subtitle.isNotEmpty()) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Opción para ordenar el historial. Solo una puede estar elegida.
@Composable
private fun SortOption(label: Int, option: HistorySort, selected: HistorySort, onSelect: (HistorySort) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onSelect(option) }.padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = option == selected, onClick = null)
        Text(stringResource(label), Modifier.padding(start = 12.dp))
    }
}
