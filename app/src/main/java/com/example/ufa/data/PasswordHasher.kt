package com.example.ufa.data

import java.security.MessageDigest
import java.security.SecureRandom

// Never store real passwords: store "salt:hash" instead
object PasswordHasher {

    fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }   // random per user
        return salt.toHex() + ":" + sha256(salt, password).toHex()
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = parts[0].hexToBytes()
        return MessageDigest.isEqual(sha256(salt, password), parts[1].hexToBytes())
    }

    private fun sha256(salt: ByteArray, password: String): ByteArray =
        MessageDigest.getInstance("SHA-256").run {
            update(salt)
            digest(password.toByteArray())
        }

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}