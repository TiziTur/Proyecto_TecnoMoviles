// Datos que se envían y reciben al iniciar sesión, registrarse y editar el perfil.
package com.undef.superahorroturina.data.network.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val password: String,
    val phone: String
)

data class UpdateUserRequest(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String
)
