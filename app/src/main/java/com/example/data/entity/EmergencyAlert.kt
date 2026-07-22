package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_alerts")
data class EmergencyAlert(
    @PrimaryKey(autoGenerate = false) val sessionId: String,
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long? = null,
    val triggerMethod: String, // "DISCREET_TAP", "ONE_TAP_SOS", "HOLD_COUNTDOWN", "DECOY_CALCULATOR", "DURESS_PIN"
    val isSilentMode: Boolean = true,
    val status: String = "ACTIVE", // "ACTIVE", "RESOLVED", "CANCELLED"
    val liveTrackingUrl: String = "",
    val initialAddress: String = "",
    val contactsAlertedCount: Int = 0
)
