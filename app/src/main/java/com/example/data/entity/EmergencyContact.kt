package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val relationship: String,
    val priorityOrder: Int = 1,
    val isPrimary: Boolean = false,
    val sendSmsAlert: Boolean = true,
    val autoCallOnSos: Boolean = false,
    val avatarColorHex: String = "#E53935"
)
