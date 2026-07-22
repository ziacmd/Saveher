package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.entity.LocationLog
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationLogDao {
    @Query("SELECT * FROM location_logs WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getLogsForSession(sessionId: String): Flow<List<LocationLog>>

    @Query("SELECT * FROM location_logs WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getLogsForSessionList(sessionId: String): List<LocationLog>

    @Query("SELECT * FROM location_logs ORDER BY timestamp DESC LIMIT 200")
    fun getAllRecentLogs(): Flow<List<LocationLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LocationLog): Long

    @Query("DELETE FROM location_logs WHERE sessionId = :sessionId")
    suspend fun deleteLogsForSession(sessionId: String)

    @Query("DELETE FROM location_logs")
    suspend fun clearAllLogs()
}
