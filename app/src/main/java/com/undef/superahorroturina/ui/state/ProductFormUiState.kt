package com.undef.superahorroturina.ui.state

// Datos que muestra el formulario de producto.
data class ProductFormUiState(
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val price: String = "",
    val quantity: String = "1",
    val hasNameError: Boolean = false,
    val hasPriceError: Boolean = false,
    val isSaving: Boolean = false,
    val error: String = ""
) {
    // Se calcula solo, a partir del precio y la cantidad.
    val subtotal: Double
        get() = (price.toDoubleOrNull() ?: 0.0) * (quantity.toIntOrNull() ?: 0)
}
