package com.example.security

import java.security.MessageDigest

object SecurityHelper {
    private const val SALT = "SafeHer_App_Security_Salt_2026_x92"

    fun hashPin(pin: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest((pin + SALT).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPin(enteredPin: String, storedHash: String): Boolean {
        if (storedHash.isEmpty()) return false
        return hashPin(enteredPin) == storedHash
    }
}
