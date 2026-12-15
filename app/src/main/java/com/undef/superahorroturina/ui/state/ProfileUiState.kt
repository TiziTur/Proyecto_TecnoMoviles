package com.undef.superahorroturina.ui.state

// Datos que muestra la pantalla de perfil.
data class ProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val isEditing: Boolean = false,
    val isSaving: Boolean = false,
    val error: String = ""
)
