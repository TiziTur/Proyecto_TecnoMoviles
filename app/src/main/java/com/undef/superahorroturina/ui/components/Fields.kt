// Campos de formulario: texto, contraseña, fecha y hora.
package com.undef.superahorroturina.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.undef.superahorroturina.R
import com.undef.superahorroturina.util.toText
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

// Campo de texto de una línea. Si "error" tiene texto, se pinta de rojo y lo muestra abajo.
@Composable
fun KlarityTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalization: KeyboardCapitalization = KeyboardCapitalization.None,
    error: String = "",
    enabled: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        modifier = modifier.fillMaxWidth(),
        leadingIcon = if (icon != null) { { Icon(icon, contentDescription = null) } } else null,
        trailingIcon = trailingIcon,
        isError = error.isNotEmpty(),
        supportingText = if (error.isNotEmpty()) { { Text(error) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, capitalization = capitalization),
        visualTransformation = visualTransformation,
        enabled = enabled,
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

// Campo de contraseña con el botón del ojo para verla.
@Composable
fun PasswordField(value: String, onValueChange: (String) -> Unit, label: String, error: String = "") {
    var isVisible by remember { mutableStateOf(false) }
    KlarityTextField(
        value = value,
        onValueChange = onValueChange,
        label = label,
        icon = Icons.Default.Lock,
        keyboardType = KeyboardType.Password,
        error = error,
        visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { isVisible = !isVisible }) {
                Icon(
                    if (isVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = stringResource(R.string.action_show_password)
                )
            }
        }
    )
}

// ── Fecha y hora ────────────────────────────────────────

// Campo que no se escribe: al tocarlo ejecuta una acción (abrir el calendario o el reloj).
@Composable
private fun ClickableField(
    value: String, label: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit
) {
    Box(modifier) {
        KlarityTextField(value = value, onValueChange = {}, label = label, icon = icon)
        // Capa transparente encima del campo que recibe el toque.
        Box(Modifier.matchParentSize().clickable(onClick = onClick))
    }
}

// Campo de fecha que abre un calendario.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(date: LocalDate?, onDateChange: (LocalDate) -> Unit, label: String, modifier: Modifier = Modifier) {
    var showCalendar by remember { mutableStateOf(false) }

    ClickableField(date?.toText() ?: "", label, Icons.Default.CalendarToday, modifier) { showCalendar = true }

    if (showCalendar) {
        // El calendario trabaja en hora UTC. Si se usara la hora local guardaría el día anterior.
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date?.atStartOfDay()?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showCalendar = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        onDateChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showCalendar = false
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = {
                TextButton(onClick = { showCalendar = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        ) {
            DatePicker(state)
        }
    }
}

// Campo de hora que abre un reloj.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeField(time: LocalTime, onTimeChange: (LocalTime) -> Unit, label: String, modifier: Modifier = Modifier) {
    var showClock by remember { mutableStateOf(false) }

    ClickableField(time.toText(), label, Icons.Default.AccessTime, modifier) { showClock = true }

    if (showClock) {
        val state = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showClock = false },
            text = { TimePicker(state) },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(LocalTime.of(state.hour, state.minute))
                    showClock = false
                }) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = {
                TextButton(onClick = { showClock = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}
