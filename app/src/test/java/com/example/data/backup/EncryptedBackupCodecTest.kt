package com.example.data.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EncryptedBackupCodecTest {
    @Test
    fun encryptsAndDecryptsPayloadWithPassword() {
        val original = "Ashika backup data".toByteArray()
        val encrypted = EncryptedBackupCodec.encrypt(original, "correct horse battery")
        assertArrayEquals(original, EncryptedBackupCodec.decrypt(encrypted, "correct horse battery"))
    }

    @Test
    fun rejectsIncorrectPassword() {
        val encrypted = EncryptedBackupCodec.encrypt("private".toByteArray(), "correct horse battery")
        assertThrows(Exception::class.java) {
            EncryptedBackupCodec.decrypt(encrypted, "incorrect password")
        }
    }

    @Test
    fun rejectsModifiedBackupBytes() {
        val encrypted = EncryptedBackupCodec.encrypt("private".toByteArray(), "correct horse battery")
        encrypted[encrypted.lastIndex] = (encrypted.last().toInt() xor 1).toByte()
        assertThrows(Exception::class.java) {
            EncryptedBackupCodec.decrypt(encrypted, "correct horse battery")
        }
    }

    @Test
    fun rejectsShortPasswords() {
        assertThrows(IllegalArgumentException::class.java) {
            EncryptedBackupCodec.encrypt(byteArrayOf(1), "short")
        }
    }
}
