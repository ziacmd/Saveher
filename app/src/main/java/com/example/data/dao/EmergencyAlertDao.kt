package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.EmergencyAlert
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyAlertDao {
    @Query("SELECT * FROM emergency_alerts ORDER BY startTime DESC")
    fun getAllAlerts(): Flow<List<EmergencyAlert>>

    @Query("SELECT * FROM emergency_alerts WHERE status = 'ACTIVE' ORDER BY startTime DESC LIMIT 1")
    fun getActiveAlert(): Flow<EmergencyAlert?>

    @Query("SELECT * FROM emergency_alerts WHERE status = 'ACTIVE' ORDER BY startTime DESC LIMIT 1")
    suspend fun getActiveAlertDirect(): EmergencyAlert?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: EmergencyAlert)

    @Update
    suspend fun updateAlert(alert: EmergencyAlert)

    @Query("UPDATE emergency_alerts SET status = :status, endTime = :endTime WHERE sessionId = :sessionId")
    suspend fun updateAlertStatus(sessionId: String, status: String, endTime: Long = System.currentTimeMillis())
}
