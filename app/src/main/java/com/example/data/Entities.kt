package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phoneNumber: String,
    val role: String = "Engineer",
    val severityFilter: String = ContactSeverityFilter.WARNING_AND_CRITICAL.name,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val lastAlertedAt: Long? = null,
)

@Entity(tableName = "alert_logs")
data class AlertLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val nodeId: String,
    val severity: String,
    val riskScore: Int,
    val title: String,
    val message: String,
    val rawPayload: String,
    val latitude: Double?,
    val longitude: Double?,
    val oilTemp: Float?,
    val gasPpm: Float?,
    val loadCurrent: Float?,
    val smsStatus: String,
    val recipientsCount: Int,
    val recipientsSummary: String,
    val isTestPacket: Boolean = false,
)

@Entity(tableName = "telemetry_readings")
data class TelemetryReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val nodeId: String,
    val oilTemp: Float?,
    val windingTemp: Float?,
    val gasPpm: Float?,
    val loadCurrent: Float?,
    val oilLevelPct: Float?,
    val vibrationG: Float?,
    val humidityPct: Float?,
    val voltageV: Float?,
    val latitude: Double?,
    val longitude: Double?,
    val altitudeM: Float?,
    val satellites: Int?,
    val riskScore: Int,
    val riskLevel: String,
    val espMessage: String?,
    val rawPayload: String,
    val isTestPacket: Boolean = false,
)
