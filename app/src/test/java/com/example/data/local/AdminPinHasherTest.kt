package com.example.data.local

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminPinHasherTest {
    @Test
    fun storesDifferentSaltedHashesForSamePin() {
        val first = AdminPinHasher.hash("1234")
        val second = AdminPinHasher.hash("1234")
        assertNotEquals(first, second)
        assertTrue(AdminPinHasher.verify("1234", first))
        assertTrue(AdminPinHasher.verify("1234", second))
    }

    @Test
    fun rejectsWrongPinAndMalformedHash() {
        val encoded = AdminPinHasher.hash("1234")
        assertFalse(AdminPinHasher.verify("4321", encoded))
        assertFalse(AdminPinHasher.verify("1234", "invalid"))
    }

    @Test
    fun acceptsLegacySha256ForOneTimeMigration() {
        val legacy = java.security.MessageDigest.getInstance("SHA-256")
            .digest("1234".toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertTrue(AdminPinHasher.verifyLegacySha256("1234", legacy))
        assertFalse(AdminPinHasher.verifyLegacySha256("4321", legacy))
    }
}
