package com.example.mob_dev_portfolio.utils

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.Charset
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

object KeystoreHelper {
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val KEY_ALIAS = "MySecureAPIKey"

    // Encrypts and stores an API key securely using Android's Keystore
    fun storeApiKey(context: Context, apiKey: String) {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }

        if (!keyStore.containsAlias(KEY_ALIAS)) {
            generateSecretKey()
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val encryptedData = cipher.doFinal(apiKey.toByteArray(Charset.defaultCharset()))
        val encryptedString = Base64.encodeToString(encryptedData, Base64.DEFAULT)
        val iv = Base64.encodeToString(cipher.iv, Base64.DEFAULT)

        val sharedPreferences = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putString("api_key", encryptedString)
            .putString("api_key_iv", iv)
            .apply()
    }
    //Generates a new AES secret key and stores it securely in android keystore
    private fun generateSecretKey() {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        keyGenerator.generateKey()
    }
    // Retrieves the AES secret key from the android keystore
    private fun getSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    //Retrieves and decrypts the stored API key
    fun retrieveApiKey(context: Context): String? {
        val sharedPreferences = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
        val encryptedString = sharedPreferences.getString("api_key", null) ?: return null
        val ivString = sharedPreferences.getString("api_key_iv", null) ?: return null

        val encryptedData = Base64.decode(encryptedString, Base64.DEFAULT)
        val iv = Base64.decode(ivString, Base64.DEFAULT)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))

        val decryptedData = cipher.doFinal(encryptedData)
        return String(decryptedData, Charset.defaultCharset())
    }
}
