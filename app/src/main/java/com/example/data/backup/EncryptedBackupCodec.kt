package com.example.data.backup

import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Password-based AES-256-GCM envelope for portable local backups. PBKDF2-HMAC-SHA1 keeps the KDF available on minSdk 24.
 * The password is never stored. Each export receives a fresh random salt and IV.
 */
object EncryptedBackupCodec {
    private val magic = "ASHBKUP1".toByteArray(Charsets.US_ASCII)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val KEY_BITS = 256
    private const val ITERATIONS = 210_000
    private const val MAX_ENVELOPE_BYTES = 64 * 1024 * 1024

    fun encrypt(plainText: ByteArray, password: String): ByteArray {
        require(password.length >= 8) { "Use a backup password with at least 8 characters." }
        require(plainText.size <= MAX_ENVELOPE_BYTES - magic.size - SALT_BYTES - IV_BYTES - 16) {
            "Backup data exceeds the 64 MB safety limit."
        }
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(TAG_BITS, iv))
        val encrypted = cipher.doFinal(plainText)
        return ByteBuffer.allocate(magic.size + SALT_BYTES + IV_BYTES + encrypted.size)
            .put(magic)
            .put(salt)
            .put(iv)
            .put(encrypted)
            .array()
    }

    fun decrypt(envelope: ByteArray, password: String): ByteArray {
        require(password.length >= 8) { "Enter the backup password used during export." }
        val minimumSize = magic.size + SALT_BYTES + IV_BYTES + 16
        require(envelope.size in minimumSize..MAX_ENVELOPE_BYTES) {
            "This backup file is incomplete, invalid, or larger than the 64 MB safety limit."
        }
        val buffer = ByteBuffer.wrap(envelope)
        val header = ByteArray(magic.size).also(buffer::get)
        require(header.contentEquals(magic)) { "This is not a supported Ashika encrypted backup." }
        val salt = ByteArray(SALT_BYTES).also(buffer::get)
        val iv = ByteArray(IV_BYTES).also(buffer::get)
        val ciphertext = ByteArray(buffer.remaining()).also(buffer::get)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, deriveKey(password, salt), GCMParameterSpec(TAG_BITS, iv))
        return try {
            cipher.doFinal(ciphertext)
        } catch (error: AEADBadTagException) {
            throw SecurityException("Wrong password or the backup file was modified.", error)
        }
    }

    private fun deriveKey(password: String, salt: ByteArray): SecretKeySpec {
        val passwordChars = password.toCharArray()
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_BITS)
        return try {
            val keyBytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
            try {
                SecretKeySpec(keyBytes, "AES")
            } finally {
                keyBytes.fill(0)
            }
        } finally {
            spec.clearPassword()
            passwordChars.fill('\\u0000')
        }
    }
}
