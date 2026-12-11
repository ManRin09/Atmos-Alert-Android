package com.example.atmosalert.data.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.example.atmosalert.data.remote.AuthLog
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface TokenStorage {
    fun saveToken(token: String, persist: Boolean = true)
    fun getToken(): String?
    fun clearToken()
}

class InMemoryTokenStorage : TokenStorage {
    @Volatile
    private var token: String? = null

    override fun saveToken(token: String, persist: Boolean) {
        this.token = token
    }

    override fun getToken(): String? = token

    override fun clearToken() {
        token = null
    }
}

/**
 * Almacena el token JWT cifrado con AES-GCM usando Android Keystore en SharedPreferences.
 * Si `persist = false`, mantiene el token solo en memoria para la sesión actual.
 */
class SecureTokenStorage(
    context: Context,
) : TokenStorage {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    @Volatile
    private var sessionToken: String? = null

    override fun saveToken(token: String, persist: Boolean) {
        sessionToken = token
        if (!persist) {
            prefs.edit().remove(KEY_ENCRYPTED_TOKEN).remove(KEY_TOKEN_IV).apply()
            return
        }

        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val encryptedBytes = cipher.doFinal(token.toByteArray(Charsets.UTF_8))
            val encodedCipher = Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
            val encodedIv = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)

            prefs.edit()
                .putString(KEY_ENCRYPTED_TOKEN, encodedCipher)
                .putString(KEY_TOKEN_IV, encodedIv)
                .apply()
        } catch (e: Exception) {
            AuthLog.e(TAG, "Failed to encrypt/persist JWT token: ${e.message}", e)
            prefs.edit().remove(KEY_ENCRYPTED_TOKEN).remove(KEY_TOKEN_IV).apply()
        }
    }

    override fun getToken(): String? {
        sessionToken?.takeIf { it.isNotBlank() }?.let { return it }

        val encodedCipher = prefs.getString(KEY_ENCRYPTED_TOKEN, null) ?: return null
        val encodedIv = prefs.getString(KEY_TOKEN_IV, null) ?: return null

        return try {
            val secretKey = getExistingSecretKey() ?: return null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val iv = Base64.decode(encodedIv, Base64.NO_WRAP)
            val encryptedBytes = Base64.decode(encodedCipher, Base64.NO_WRAP)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
            val decrypted = String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
            decrypted.takeIf { it.isNotBlank() }?.also { sessionToken = it }
        } catch (e: Exception) {
            AuthLog.e(TAG, "Failed to decrypt JWT token, clearing stored token: ${e.message}", e)
            clearToken()
            null
        }
    }

    override fun clearToken() {
        sessionToken = null
        prefs.edit().remove(KEY_ENCRYPTED_TOKEN).remove(KEY_TOKEN_IV).apply()
    }

    private fun getExistingSecretKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    private fun getOrCreateSecretKey(): SecretKey {
        getExistingSecretKey()?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE,
        )
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private companion object {
        const val TAG = "SecureTokenStorage"
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "atmos_alert_jwt_key"
        const val PREFS_NAME = "atmos_alert_auth_prefs"
        const val KEY_ENCRYPTED_TOKEN = "encrypted_jwt_token"
        const val KEY_TOKEN_IV = "encrypted_jwt_iv"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128
    }
}
