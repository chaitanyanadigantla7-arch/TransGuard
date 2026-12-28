package com.example.data

enum class RiskLevel(val label: String, val priority: Int) {
    STANDBY("STANDBY", 0),
    NORMAL("NORMAL", 1),
    ELEVATED("ELEVATED", 2),
    WARNING("WARNING", 3),
    CRITICAL("CRITICAL", 4);

    companion object {
        fun fromString(value: String?): RiskLevel =
            entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) } ?: NORMAL
    }
}

enum class ContactSeverityFilter(val label: String) {
    CRITICAL_ONLY("Critical Only"),
    WARNING_AND_CRITICAL("Warn + Crit"),
    ALL_ALERTS("All Alerts");

    fun matches(level: RiskLevel): Boolean = when (this) {
        CRITICAL_ONLY -> level == RiskLevel.CRITICAL
        WARNING_AND_CRITICAL -> level == RiskLevel.WARNING || level == RiskLevel.CRITICAL
        ALL_ALERTS -> level.priority >= RiskLevel.NORMAL.priority
    }

    companion object {
        fun fromString(value: String?): ContactSeverityFilter =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: WARNING_AND_CRITICAL
    }
}

enum class LinkProtocol(val label: String) {
    HTTP_POLL("HTTP Poll"),
    UDP_LISTEN("UDP Push"),
    DUAL("HTTP + UDP"),
}

enum class ConnectionStatus(val label: String) {
    OFFLINE("OFFLINE"),
    CONNECTING("CONNECTING"),
    LIVE_HTTP("HTTP LIVE"),
    UDP_LISTENING("UDP READY"),
    DUAL_ACTIVE("DUAL LINK"),
    ERROR("LINK ERROR"),
}

enum class SmsDispatchStatus(val label: String) {
    NONE("No SMS"),
    AUTO_SENT("Auto Sent"),
    COMPOSER_OPENED("Composer Opened"),
    FAILED("Failed"),
    NO_CONTACTS("No Contacts"),
    NO_PERMISSION("Needs Permission"),
}

data class AlertThresholds(
    val oilTempWarn: Float = 75f,
    val oilTempCrit: Float = 95f,
    val windingTempWarn: Float = 90f,
    val windingTempCrit: Float = 110f,
    val gasWarnPpm: Float = 300f,
    val gasCritPpm: Float = 600f,
    val currentWarnA: Float = 80f,
    val currentCritA: Float = 100f,
    val oilLevelWarnPct: Float = 40f,
    val oilLevelCritPct: Float = 20f,
    val vibrationWarnG: Float = 2.5f,
    val vibrationCritG: Float = 4.5f,
)

data class Esp32Settings(
    val nodeId: String = "TX-01",
    val httpUrl: String = "http://192.168.4.1/data",
    val udpPort: Int = 8888,
    val pollIntervalSec: Int = 3,
    val protocol: LinkProtocol = LinkProtocol.HTTP_POLL,
    val autoSmsEnabled: Boolean = true,
    val autoSmsOnWarning: Boolean = false,
    val smsCooldownSec: Int = 60,
    val notificationsEnabled: Boolean = true,
    val thresholds: AlertThresholds = AlertThresholds(),
)

data class ParsedTelemetry(
    val nodeId: String,
    val timestamp: Long = System.currentTimeMillis(),
    val oilTemp: Float? = null,
    val windingTemp: Float? = null,
    val gasPpm: Float? = null,
    val loadCurrent: Float? = null,
    val oilLevelPct: Float? = null,
    val vibrationG: Float? = null,
    val humidityPct: Float? = null,
    val voltageV: Float? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitudeM: Float? = null,
    val satellites: Int? = null,
    val espMessage: String? = null,
    val statusOverride: RiskLevel? = null,
    val rawPayload: String = "",
    val isTestPacket: Boolean = false,
) {
    val hasGps: Boolean
        get() = latitude != null && longitude != null && !(latitude == 0.0 && longitude == 0.0)
}

data class BlastAssessment(
    val score: Int,
    val level: RiskLevel,
    val factors: List<String>,
    val rateOfRisePerMin: Float? = null,
    val formattedSummary: String,
)

data class Esp32LinkStats(
    val status: ConnectionStatus = ConnectionStatus.OFFLINE,
    val packetsReceived: Int = 0,
    val failedAttempts: Int = 0,
    val lastPacketTimeMs: Long? = null,
    val lastLatencyMs: Long? = null,
    val lastSource: String = "—",
    val lastError: String? = null,
    val lastRawPayload: String? = null,
)
