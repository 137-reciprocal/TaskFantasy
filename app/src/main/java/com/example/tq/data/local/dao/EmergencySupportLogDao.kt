package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.EmergencySupportLog
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencySupportLogDao {
    @Query("SELECT * FROM emergency_support_log WHERE userId = :userId ORDER BY triggeredAt DESC")
    fun getEmergencyLogs(userId: String): Flow<List<EmergencySupportLog>>

    @Query("SELECT * FROM emergency_support_log WHERE userId = :userId ORDER BY triggeredAt DESC LIMIT :limit")
    fun getRecentEmergencyLogs(userId: String, limit: Int = 10): Flow<List<EmergencySupportLog>>

    @Query("SELECT * FROM emergency_support_log WHERE userId = :userId AND triggeredAt >= :since ORDER BY triggeredAt DESC")
    fun getEmergencyLogsSince(userId: String, since: Long): Flow<List<EmergencySupportLog>>

    @Query("SELECT * FROM emergency_support_log WHERE id = :logId")
    suspend fun getLogById(logId: String): EmergencySupportLog?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: EmergencySupportLog): Long

    @Update
    suspend fun updateLog(log: EmergencySupportLog)

    @Query("UPDATE emergency_support_log SET exitedAt = :timestamp, durationMinutes = :duration WHERE id = :logId")
    suspend fun updateLogExit(logId: String, timestamp: Long, duration: Int)

    @Query("SELECT COUNT(*) FROM emergency_support_log WHERE userId = :userId")
    suspend fun getTotalEmergencyModeCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM emergency_support_log WHERE userId = :userId AND triggeredAt >= :since")
    suspend fun getEmergencyModeCountSince(userId: String, since: Long): Int

    @Query("SELECT AVG(durationMinutes) FROM emergency_support_log WHERE userId = :userId AND durationMinutes > 0")
    suspend fun getAverageDuration(userId: String): Float?
}
