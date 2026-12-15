package com.example.data.local

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Salted, deliberately expensive local PIN hashing with legacy SHA-256 migration support. */
internal object AdminPinHasher {
    private const val PREFIX = "pbkdf2-sha1"
    private const val ITERATIONS = 210_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    fun hash(pin: String): String {
        require(pin.length >= 4 && pin.all(Char::isDigit)) { "Admin PIN must contain at least 4 digits." }
        val salt = ByteArray(SALT_BYTES).also(SecureRandom()::nextBytes)
        val derived = derive(pin, salt, ITERATIONS)
        return PREFIX + "$" + ITERATIONS + "$" + salt.toHex() + "$" + derived.toHex()
    }

    fun verify(pin: String, encoded: String): Boolean {
        if (pin.isEmpty()) return false
        val parts = encoded.split('$')
        if (parts.size != 4 || parts[0] != PREFIX) return false
        val iterations = parts[1].toIntOrNull()?.takeIf { it in 100_000..1_000_000 } ?: return false
        val salt = parts[2].fromHexOrNull() ?: return false
        val expected = parts[3].fromHexOrNull() ?: return false
        if (salt.size != SALT_BYTES || expected.size != KEY_BITS / 8) return false
        return MessageDigest.isEqual(expected, derive(pin, salt, iterations))
    }

    fun verifyLegacySha256(pin: String, encoded: String): Boolean {
        if (!encoded.matches(Regex("[0-9a-fA-F]{64}"))) return false
        val actual = MessageDigest.getInstance("SHA-256").digest(pin.toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(encoded.lowercase().toByteArray(Charsets.US_ASCII), actual.toHex().toByteArray(Charsets.US_ASCII))
    }

    private fun derive(pin: String, salt: ByteArray, iterations: Int): ByteArray {
        val chars = pin.toCharArray()
        val spec = PBEKeySpec(chars, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
            chars.fill('\u0000')
        }
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0 || !matches(Regex("[0-9a-fA-F]*"))) return null
        return runCatching { chunked(2).map { it.toInt(16).toByte() }.toByteArray() }.getOrNull()
    }
}
