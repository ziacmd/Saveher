package com.example.repository

import android.content.Context
import com.example.data.db.AppDatabase
import com.example.data.entity.EmergencyAlert
import com.example.data.entity.EmergencyContact
import com.example.data.entity.LocationLog
import com.example.data.preferences.SecurityPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class SafetyRepository(private val context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val contactDao = db.emergencyContactDao()
    private val locationDao = db.locationLogDao()
    private val alertDao = db.emergencyAlertDao()
    val securityPrefs = SecurityPreferences(context)

    val allContacts: Flow<List<EmergencyContact>> = contactDao.getAllContacts()
    val activeAlert: Flow<EmergencyAlert?> = alertDao.getActiveAlert()
    val recentLocationLogs: Flow<List<LocationLog>> = locationDao.getAllRecentLogs()

    init {
        // Pre-populate default sample trusted contacts if empty
        CoroutineScope(Dispatchers.IO).launch {
            val contacts = contactDao.getAllContactsList()
            if (contacts.isEmpty()) {
                contactDao.insertContact(
                    EmergencyContact(
                        name = "Mom (Primary)",
                        phoneNumber = "+1 (555) 019-2831",
                        relationship = "Mother",
                        priorityOrder = 1,
                        isPrimary = true,
                        sendSmsAlert = true,
                        autoCallOnSos = true,
                        avatarColorHex = "#E53935"
                    )
                )
                contactDao.insertContact(
                    EmergencyContact(
                        name = "Elena Vance",
                        phoneNumber = "+1 (555) 018-9942",
                        relationship = "Sister",
                        priorityOrder = 2,
                        isPrimary = false,
                        sendSmsAlert = true,
                        autoCallOnSos = false,
                        avatarColorHex = "#8E24AA"
                    )
                )
                contactDao.insertContact(
                    EmergencyContact(
                        name = "Maya Lin",
                        phoneNumber = "+1 (555) 014-7210",
                        relationship = "Best Friend",
                        priorityOrder = 3,
                        isPrimary = false,
                        sendSmsAlert = true,
                        autoCallOnSos = false,
                        avatarColorHex = "#1E88E5"
                    )
                )
            }
        }
    }

    suspend fun getContactsList(): List<EmergencyContact> = withContext(Dispatchers.IO) {
        contactDao.getAllContactsList()
    }

    suspend fun addContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.insertContact(contact)
    }

    suspend fun updateContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.updateContact(contact)
    }

    suspend fun deleteContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.deleteContact(contact)
    }

    suspend fun triggerEmergencyAlert(
        triggerMethod: String,
        initialLat: Double = 37.7749,
        initialLng: Double = -122.4194,
        isSilent: Boolean = true
    ): String = withContext(Dispatchers.IO) {
        val sessionId = "SOS-" + UUID.randomUUID().toString().take(8).uppercase()
        val sharingUrl = "https://safeher.app/track/$sessionId"
        val contacts = contactDao.getAllContactsList()

        val alert = EmergencyAlert(
            sessionId = sessionId,
            startTime = System.currentTimeMillis(),
            triggerMethod = triggerMethod,
            isSilentMode = isSilent,
            status = "ACTIVE",
            liveTrackingUrl = sharingUrl,
            initialAddress = "Market St & 4th St, San Francisco, CA",
            contactsAlertedCount = contacts.size
        )
        alertDao.insertAlert(alert)

        // Log initial GPS point
        val initialLog = LocationLog(
            sessionId = sessionId,
            latitude = initialLat,
            longitude = initialLng,
            accuracyMeters = 4.2f,
            speedKmH = 0.0f,
            addressText = "Market St & 4th St, San Francisco, CA",
            batteryPercentage = 88,
            isEmergencyMode = true
        )
        locationDao.insertLog(initialLog)

        sessionId
    }

    suspend fun addLocationPoint(
        sessionId: String,
        latitude: Double,
        longitude: Double,
        speed: Float = 0.0f,
        address: String = "Live Moving Stream",
        battery: Int = 85
    ) = withContext(Dispatchers.IO) {
        val log = LocationLog(
            sessionId = sessionId,
            latitude = latitude,
            longitude = longitude,
            speedKmH = speed,
            addressText = address,
            batteryPercentage = battery,
            isEmergencyMode = true
        )
        locationDao.insertLog(log)
    }

    suspend fun getLogsForSession(sessionId: String): List<LocationLog> = withContext(Dispatchers.IO) {
        locationDao.getLogsForSessionList(sessionId)
    }

    fun getLogsForSessionFlow(sessionId: String): Flow<List<LocationLog>> {
        return locationDao.getLogsForSession(sessionId)
    }

    suspend fun resolveAlert(sessionId: String) = withContext(Dispatchers.IO) {
        alertDao.updateAlertStatus(sessionId, "RESOLVED", System.currentTimeMillis())
    }

    suspend fun cancelAlert(sessionId: String) = withContext(Dispatchers.IO) {
        alertDao.updateAlertStatus(sessionId, "CANCELLED", System.currentTimeMillis())
    }
}
