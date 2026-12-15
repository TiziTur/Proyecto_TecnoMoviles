// Muestra el cartel del sistema que pide la huella (o el PIN).
package com.undef.superahorroturina.ui.components

import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.undef.superahorroturina.R
import javax.crypto.Cipher

// Antes de Android 11 este tipo de cifrado solo acepta huella, no PIN.
private val acceptsPin = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
private val authenticators = if (acceptsPin) BIOMETRIC_STRONG or DEVICE_CREDENTIAL else BIOMETRIC_STRONG

// Indica si el celular tiene huella o PIN configurado.
fun canUseBiometric(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS

// Pide la huella. Si sale bien, devuelve el cipher ya autorizado para cifrar o descifrar el token.
fun showBiometricPrompt(
    activity: FragmentActivity,
    cipher: Cipher,
    title: String,
    onSuccess: (Cipher) -> Unit,
    onCancel: () -> Unit = {}
) {
    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
            onSuccess(result.cryptoObject!!.cipher!!)
        }

        override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
            onCancel()
        }
    }

    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle(title)
        .setAllowedAuthenticators(authenticators)
    if (!acceptsPin) info.setNegativeButtonText(activity.getString(R.string.action_cancel))

    BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback)
        .authenticate(info.build(), BiometricPrompt.CryptoObject(cipher))
}
