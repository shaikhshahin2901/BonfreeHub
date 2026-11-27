package com.example

import com.example.data.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `password hashing uses random salt and verifies accurately`() {
        val hash1 = PasswordHasher.hashPassword("Secret#123")
        val hash2 = PasswordHasher.hashPassword("Secret#123")
        assertNotEquals(hash1, hash2)
        assertTrue(PasswordHasher.verifyPassword("Secret#123", hash1))
        assertFalse(PasswordHasher.verifyPassword("WrongPass", hash1))
    }

    @Test
    fun `qr payload verification rejects tampered signatures`() {
        val id = "BFH-2026-4455"
        val validQr = PasswordHasher.buildMemberQrPayload(id)
        assertEquals(id, PasswordHasher.parseAndVerifyMemberQr(validQr))
        assertNull(PasswordHasher.parseAndVerifyMemberQr("BONFREE|$id|TAMPERED99"))
    }
}
