package com.undef.superahorroturina.ui.state

import java.time.LocalDate
import java.time.LocalTime

// Datos que muestra el formulario de compra.
data class NewPurchaseUiState(
    val supermarket: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val supermarkets: List<String> = emptyList(), // opciones para elegir
    val isSaving: Boolean = false,
    val error: String = ""
)
