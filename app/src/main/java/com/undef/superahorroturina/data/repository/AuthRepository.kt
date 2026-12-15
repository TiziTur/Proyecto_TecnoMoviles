// Registro, inicio de sesión, perfil y cierre de sesión.
package com.undef.superahorroturina.data.repository

import com.undef.superahorroturina.data.local.BiometricCryptoManager
import com.undef.superahorroturina.data.local.SessionData
import com.undef.superahorroturina.data.local.SessionDataStore
import com.undef.superahorroturina.data.local.db.AppDatabase
import com.undef.superahorroturina.data.network.ApiService
import com.undef.superahorroturina.data.network.dto.AuthResponse
import com.undef.superahorroturina.data.network.dto.LoginRequest
import com.undef.superahorroturina.data.network.dto.RegisterRequest
import com.undef.superahorroturina.data.network.dto.UpdateUserRequest
import com.undef.superahorroturina.data.network.dto.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ApiService,
    private val session: SessionDataStore,
    private val database: AppDatabase,
    private val biometricCryptoManager: BiometricCryptoManager
) {
    fun getSessionFlow(): Flow<SessionData> = session.session

    suspend fun login(email: String, password: String): ApiResult<Unit> = apiCall {
        val response = api.login(LoginRequest(email, password))
        when {
            response.isSuccessful -> startSession(response.body()!!)
            response.code() == 401 -> ApiResult.Error("Email o contraseña incorrectos")
            else -> ApiResult.Error("No se pudo iniciar sesión (error ${response.code()})")
        }
    }

    suspend fun register(
        firstName: String, lastName: String, email: String, password: String, phone: String
    ): ApiResult<Unit> = apiCall {
        val response = api.register(RegisterRequest(firstName, lastName, email, password, phone))
        when {
            response.isSuccessful -> startSession(response.body()!!)
            response.code() == 409 -> ApiResult.Error("El email ya está registrado")
            else -> ApiResult.Error("No se pudo crear la cuenta (error ${response.code()})")
        }
    }

    suspend fun updateProfile(
        firstName: String, lastName: String, email: String, phone: String
    ): ApiResult<Unit> = apiCall {
        val token = session.bearerToken.first()
        val response = api.updateMe(token, UpdateUserRequest(firstName, lastName, email, phone))
        if (response.isSuccessful) {
            val currentToken = session.session.first().token
            session.saveSession(response.body()!!.toSession(currentToken))
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("No se pudo actualizar el perfil")
        }
    }

    // Borra la sesión, la huella y los datos guardados en el celular.
    suspend fun logout() {
        session.clearSession()
        biometricCryptoManager.disableBiometricLogin()
        clearLocalData()
    }

    // Guarda la sesión nueva. La huella se vuelve a ofrecer porque cambió el token.
    private suspend fun startSession(auth: AuthResponse): ApiResult<Unit> {
        biometricCryptoManager.disableBiometricLogin()

        // Si entró otra persona, borra las compras y las fotos de la anterior.
        val previousUserId = session.session.first().userId
        if (auth.user.id != previousUserId) clearLocalData()

        session.saveSession(auth.user.toSession(auth.token))
        return ApiResult.Success(Unit)
    }

    private suspend fun clearLocalData() = withContext(Dispatchers.IO) {
        database.clearAllTables()
    }

    private fun UserDto.toSession(token: String) =
        SessionData(token, id, firstName.trim(), lastName.trim(), email, phone)
}
