package com.fridgely.app.data.repository

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

internal data class PasswordCredentials(val hash: String, val salt: String)

internal object PasswordHasher {
    private const val ITERATIONS = 600_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_LENGTH_BYTES = 16
    private val random = SecureRandom()

    fun hash(password: String): PasswordCredentials {
        val salt = ByteArray(SALT_LENGTH_BYTES).also(random::nextBytes)
        val derivedKey = derive(password, salt)
        return PasswordCredentials(
            hash = Base64.getEncoder().encodeToString(derivedKey),
            salt = Base64.getEncoder().encodeToString(salt)
        )
    }

    fun verifies(password: String, credentials: PasswordCredentials): Boolean = try {
        val salt = Base64.getDecoder().decode(credentials.salt)
        val expected = Base64.getDecoder().decode(credentials.hash)
        MessageDigest.isEqual(derive(password, salt), expected)
    } catch (_: IllegalArgumentException) {
        false
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val passwordChars = password.toCharArray()
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
            passwordChars.fill('\u0000')
        }
    }
}