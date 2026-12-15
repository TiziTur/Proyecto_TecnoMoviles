// Guarda los datos del usuario que inició sesión.
// Los datos personales quedan en DataStore. El token queda solo en memoria, por seguridad:
// al cerrar la app se pierde, salvo que esté activada la huella (ver BiometricCryptoManager).
package com.undef.superahorroturina.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "session")

data class SessionData(
    val token: String = "",
    val userId: Int = -1,
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = ""
)

@Singleton
class SessionDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val USER_ID = intPreferencesKey("user_id")
        val FIRST_NAME = stringPreferencesKey("first_name")
        val LAST_NAME = stringPreferencesKey("last_name")
        val EMAIL = stringPreferencesKey("email")
        val PHONE = stringPreferencesKey("phone")
    }

    private val _token = MutableStateFlow("")

    // Sesión completa: junta el token en memoria con los datos guardados.
    val session: Flow<SessionData> = combine(_token, context.dataStore.data) { token, prefs ->
        SessionData(
            token = token,
            userId = prefs[Keys.USER_ID] ?: -1,
            firstName = prefs[Keys.FIRST_NAME] ?: "",
            lastName = prefs[Keys.LAST_NAME] ?: "",
            email = prefs[Keys.EMAIL] ?: "",
            phone = prefs[Keys.PHONE] ?: ""
        )
    }

    // Token con el formato que pide el servidor en el header Authorization.
    val bearerToken: Flow<String> = session.map { "Bearer ${it.token}" }

    suspend fun saveSession(data: SessionData) {
        _token.value = data.token
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_ID] = data.userId
            prefs[Keys.FIRST_NAME] = data.firstName
            prefs[Keys.LAST_NAME] = data.lastName
            prefs[Keys.EMAIL] = data.email
            prefs[Keys.PHONE] = data.phone
        }
    }

    // Recupera el token después de entrar con la huella.
    fun restoreToken(token: String) {
        _token.value = token
    }

    suspend fun clearSession() {
        _token.value = ""
        context.dataStore.edit { it.clear() }
    }
}
