// Resultado de una operación con el servidor: salió bien (con datos) o mal (con un mensaje).
package com.undef.superahorroturina.data.repository

import android.util.Log
import kotlinx.coroutines.CancellationException

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
}

// Ejecuta una operación de red. Si no hay conexión devuelve un Error en vez de cerrar la app.
suspend fun <T> apiCall(block: suspend () -> ApiResult<T>): ApiResult<T> =
    try {
        block()
    } catch (e: CancellationException) {
        throw e // se canceló a propósito (por ejemplo, el usuario tocó "Cancelar"): no es un error
    } catch (e: Exception) {
        Log.e("ApiCall", "Falló la operación de red", e)
        ApiResult.Error("No se pudo conectar con el servidor. Revisá tu conexión.")
    }
