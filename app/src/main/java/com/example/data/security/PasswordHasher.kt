package com.example.data.security

import java.security.MessageDigest
import java.security.SecureRandom
import kotlin.random.Random

object PasswordHasher {
    private val secureRandom = SecureRandom()
    private const val QR_APP_PEPPER = "BONFREE_HUB_LOYALTY_V1"

    fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)
        val saltHex = salt.toHex()
        val digestHex = sha256Hex(saltHex + password)
        return "$saltHex:$digestHex"
    }

    fun verifyPassword(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val saltHex = parts[0]
        val expectedHash = parts[1]
        val actualHash = sha256Hex(saltHex + password)
        return MessageDigest.isEqual(
            expectedHash.toByteArray(Charsets.UTF_8),
            actualHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun generateMembershipId(): String {
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        return "BFH-$part1-$part2"
    }

    fun buildMemberQrPayload(membershipId: String): String {
        val sig = sha256Hex("$QR_APP_PEPPER|$membershipId").take(10).uppercase()
        return "BONFREE|$membershipId|$sig"
    }

    fun parseAndVerifyMemberQr(rawQr: String): String? {
        val trimmed = rawQr.trim()
        if (trimmed.startsWith("BFH-", ignoreCase = true)) {
            return trimmed.uppercase()
        }
        val parts = trimmed.split("|")
        if (parts.size != 3 || parts[0] != "BONFREE") return null
        val memberId = parts[1].trim().uppercase()
        val sig = parts[2].trim().uppercase()
        val expectedSig = sha256Hex("$QR_APP_PEPPER|$memberId").take(10).uppercase()
        return if (sig == expectedSig) memberId else null
    }

    private fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
        return bytes.toHex()
    }

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }
}
