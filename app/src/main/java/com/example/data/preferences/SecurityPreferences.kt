package com.example.data.preferences

import android.content.Context
import android.content.SharedPreferences
import com.example.security.SecurityHelper

class SecurityPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("safeher_security_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN_HASH = "key_pin_hash"
        private const val KEY_DURESS_PIN_HASH = "key_duress_pin_hash"
        private const val KEY_IS_PIN_SET = "key_is_pin_set"
        private const val KEY_STEALTH_SOS = "key_stealth_sos"
        private const val KEY_DECOY_CALCULATOR_PIN = "key_decoy_calc_pin"
        private const val KEY_DISCREET_TAP_COUNT = "key_discreet_tap_count"
        private const val KEY_COUNTDOWN_SECONDS = "key_countdown_seconds"
        private const val KEY_USER_NAME = "key_user_name"
    }

    var isPinSet: Boolean
        get() = prefs.getBoolean(KEY_IS_PIN_SET, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_PIN_SET, value).apply()

    var userName: String
        get() = prefs.getString(KEY_USER_NAME, "Sarah") ?: "Sarah"
        set(value) = prefs.edit().putString(KEY_USER_NAME, value).apply()

    var stealthSosEnabled: Boolean
        get() = prefs.getBoolean(KEY_STEALTH_SOS, true)
        set(value) = prefs.edit().putBoolean(KEY_STEALTH_SOS, value).apply()

    var decoyCalcPin: String
        get() = prefs.getString(KEY_DECOY_CALCULATOR_PIN, "9110") ?: "9110"
        set(value) = prefs.edit().putString(KEY_DECOY_CALCULATOR_PIN, value).apply()

    var countdownSeconds: Int
        get() = prefs.getInt(KEY_COUNTDOWN_SECONDS, 5)
        set(value) = prefs.edit().putInt(KEY_COUNTDOWN_SECONDS, value).apply()

    fun setPin(pin: String) {
        val hash = SecurityHelper.hashPin(pin)
        prefs.edit()
            .putString(KEY_PIN_HASH, hash)
            .putBoolean(KEY_IS_PIN_SET, true)
            .apply()
    }

    fun setDuressPin(pin: String) {
        val hash = SecurityHelper.hashPin(pin)
        prefs.edit().putString(KEY_DURESS_PIN_HASH, hash).apply()
    }

    fun checkPin(pin: String): PinCheckResult {
        val storedHash = prefs.getString(KEY_PIN_HASH, "") ?: ""
        val storedDuressHash = prefs.getString(KEY_DURESS_PIN_HASH, "") ?: ""

        if (storedHash.isEmpty()) {
            return PinCheckResult.NOT_SET
        }

        if (SecurityHelper.verifyPin(pin, storedHash)) {
            return PinCheckResult.VALID
        }

        if (storedDuressHash.isNotEmpty() && SecurityHelper.verifyPin(pin, storedDuressHash)) {
            return PinCheckResult.DURESS_TRIGGERED
        }

        return PinCheckResult.INVALID
    }

    enum class PinCheckResult {
        VALID, INVALID, DURESS_TRIGGERED, NOT_SET
    }
}
