package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY isEnabled DESC, name ASC")
    fun observeAll(): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE isEnabled = 1")
    suspend fun getEnabledOnce(): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: EmergencyContactEntity): Long

    @Update
    suspend fun update(contact: EmergencyContactEntity)

    @Delete
    suspend fun delete(contact: EmergencyContactEntity)

    @Query("UPDATE emergency_contacts SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE emergency_contacts SET lastAlertedAt = :timestamp WHERE id IN (:ids)")
    suspend fun markAlerted(ids: List<Long>, timestamp: Long)
}

@Dao
interface AlertLogDao {
    @Query("SELECT * FROM alert_logs ORDER BY timestamp DESC LIMIT 250")
    fun observeRecent(): Flow<List<AlertLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AlertLogEntity): Long

    @Query("UPDATE alert_logs SET smsStatus = :status, recipientsCount = :count, recipientsSummary = :summary WHERE id = :id")
    suspend fun updateSmsOutcome(id: Long, status: String, count: Int, summary: String)

    @Query("DELETE FROM alert_logs")
    suspend fun clearAll()
}

@Dao
interface TelemetryDao {
    @Query("SELECT * FROM telemetry_readings ORDER BY timestamp DESC LIMIT 60")
    fun observeRecent(): Flow<List<TelemetryReadingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: TelemetryReadingEntity): Long

    @Query("DELETE FROM telemetry_readings WHERE id NOT IN (SELECT id FROM telemetry_readings ORDER BY timestamp DESC LIMIT 200)")
    suspend fun pruneOld()

    @Query("DELETE FROM telemetry_readings")
    suspend fun clearAll()
}
