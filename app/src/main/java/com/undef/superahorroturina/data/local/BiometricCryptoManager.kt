// Guarda el token de sesión cifrado, para poder entrar con la huella.
// La clave vive en Android Keystore y el sistema solo deja usarla después de
// reconocer la huella (o el PIN), así que sin huella no se puede leer el token.
package com.undef.superahorroturina.data.local

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

private val Context.biometricDataStore by preferencesDataStore(name = "biometric_session")

@Singleton
class BiometricCryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val TOKEN = stringPreferencesKey("token_ciphertext") // token cifrado
        val IV = stringPreferencesKey("token_iv")            // dato necesario para descifrarlo
    }

    // La huella está activada si hay un token cifrado guardado.
    suspend fun isBiometricEnabled(): Boolean =
        context.biometricDataStore.data.first()[Keys.TOKEN] != null

    // Prepara el cifrador para activar la huella. Siempre usa una clave nueva.
    fun getEncryptCipher(): Cipher {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, createSecretKey())
        return cipher
    }

    // Prepara el cifrador para entrar con la huella.
    // Devuelve null si no hay nada guardado o si cambiaron las huellas del celular.
    suspend fun getDecryptCipher(): Cipher? {
        val iv = context.biometricDataStore.data.first()[Keys.IV] ?: return null
        val key = openKeyStore().getKey(KEY_ALIAS, null) as? SecretKey ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv.fromBase64()))
            cipher
        } catch (e: KeyPermanentlyInvalidatedException) {
            null
        }
    }

    // Cifra y guarda el token. El cipher ya tiene que venir autorizado por la huella.
    suspend fun saveEncryptedToken(cipher: Cipher, token: String) {
        val encrypted = cipher.doFinal(token.toByteArray())
        context.biometricDataStore.edit { prefs ->
            prefs[Keys.TOKEN] = encrypted.toBase64()
            prefs[Keys.IV] = cipher.iv.toBase64()
        }
    }

    // Lee el token guardado. El cipher ya tiene que venir autorizado por la huella.
    suspend fun decryptToken(cipher: Cipher): String? {
        val encrypted = context.biometricDataStore.data.first()[Keys.TOKEN] ?: return null
        return String(cipher.doFinal(encrypted.fromBase64()))
    }

    // Desactiva la huella: borra la clave y el token guardado.
    suspend fun disableBiometricLogin() {
        openKeyStore().deleteEntry(KEY_ALIAS)
        context.biometricDataStore.edit { it.clear() }
    }

    private fun openKeyStore(): KeyStore =
        KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    // Crea una clave que solo se puede usar con la huella o el PIN.
    private fun createSecretKey(): SecretKey {
        val purposes = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, purposes)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        // Desde Android 11 también se puede autorizar con el PIN.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            spec.setUserAuthenticationParameters(
                0, KeyProperties.AUTH_BIOMETRIC_STRONG or KeyProperties.AUTH_DEVICE_CREDENTIAL
            )
        }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(spec.build())
        return generator.generateKey()
    }

    private fun ByteArray.toBase64(): String = Base64.encodeToString(this, Base64.NO_WRAP)
    private fun String.fromBase64(): ByteArray = Base64.decode(this, Base64.NO_WRAP)

    private companion object {
        const val KEY_ALIAS = "klarity_session_key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
    }
}
