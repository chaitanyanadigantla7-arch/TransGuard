package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.transGuardPrefs by preferencesDataStore(name = "transguard_settings")

enum class AppLanguage(val code: String, val nativeLabel: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    TELUGU("te", "తెలుగు", "తె");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
    }
}

class SettingsStore(private val context: Context) {
    private object Keys {
        val NODE_ID = stringPreferencesKey("node_id")
        val HTTP_URL = stringPreferencesKey("http_url")
        val UDP_PORT = intPreferencesKey("udp_port")
        val POLL_INTERVAL = intPreferencesKey("poll_interval_sec")
        val PROTOCOL = stringPreferencesKey("protocol")
        val AUTO_SMS = booleanPreferencesKey("auto_sms_enabled")
        val AUTO_SMS_WARNING = booleanPreferencesKey("auto_sms_on_warning")
        val SMS_COOLDOWN = intPreferencesKey("sms_cooldown_sec")
        val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val LANGUAGE = stringPreferencesKey("app_language")
        val DISCLAIMER_ACCEPTED = booleanPreferencesKey("disclaimer_accepted")

        val OIL_TEMP_WARN = floatPreferencesKey("oil_temp_warn")
        val OIL_TEMP_CRIT = floatPreferencesKey("oil_temp_crit")
        val WINDING_TEMP_WARN = floatPreferencesKey("winding_temp_warn")
        val WINDING_TEMP_CRIT = floatPreferencesKey("winding_temp_crit")
        val GAS_WARN = floatPreferencesKey("gas_warn")
        val GAS_CRIT = floatPreferencesKey("gas_crit")
        val CURRENT_WARN = floatPreferencesKey("current_warn")
        val CURRENT_CRIT = floatPreferencesKey("current_crit")
        val OIL_LEVEL_WARN = floatPreferencesKey("oil_level_warn")
        val OIL_LEVEL_CRIT = floatPreferencesKey("oil_level_crit")
        val VIB_WARN = floatPreferencesKey("vib_warn")
        val VIB_CRIT = floatPreferencesKey("vib_crit")
    }

    val settingsFlow: Flow<Esp32Settings> = context.transGuardPrefs.data.map { prefs ->
        Esp32Settings(
            nodeId = prefs[Keys.NODE_ID] ?: "TX-01",
            httpUrl = prefs[Keys.HTTP_URL] ?: "http://192.168.4.1/data",
            udpPort = prefs[Keys.UDP_PORT] ?: 8888,
            pollIntervalSec = prefs[Keys.POLL_INTERVAL] ?: 3,
            protocol = prefs[Keys.PROTOCOL]?.let {
                runCatching { LinkProtocol.valueOf(it) }.getOrNull()
            } ?: LinkProtocol.HTTP_POLL,
            autoSmsEnabled = prefs[Keys.AUTO_SMS] ?: true,
            autoSmsOnWarning = prefs[Keys.AUTO_SMS_WARNING] ?: false,
            smsCooldownSec = prefs[Keys.SMS_COOLDOWN] ?: 60,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS] ?: true,
            thresholds = AlertThresholds(
                oilTempWarn = prefs[Keys.OIL_TEMP_WARN] ?: 75f,
                oilTempCrit = prefs[Keys.OIL_TEMP_CRIT] ?: 95f,
                windingTempWarn = prefs[Keys.WINDING_TEMP_WARN] ?: 90f,
                windingTempCrit = prefs[Keys.WINDING_TEMP_CRIT] ?: 110f,
                gasWarnPpm = prefs[Keys.GAS_WARN] ?: 300f,
                gasCritPpm = prefs[Keys.GAS_CRIT] ?: 600f,
                currentWarnA = prefs[Keys.CURRENT_WARN] ?: 80f,
                currentCritA = prefs[Keys.CURRENT_CRIT] ?: 100f,
                oilLevelWarnPct = prefs[Keys.OIL_LEVEL_WARN] ?: 40f,
                oilLevelCritPct = prefs[Keys.OIL_LEVEL_CRIT] ?: 20f,
                vibrationWarnG = prefs[Keys.VIB_WARN] ?: 2.5f,
                vibrationCritG = prefs[Keys.VIB_CRIT] ?: 4.5f,
            ),
        )
    }

    val themeModeFlow: Flow<ThemeMode> = context.transGuardPrefs.data.map { prefs ->
        prefs[Keys.THEME_MODE]?.let {
            runCatching { ThemeMode.valueOf(it) }.getOrNull()
        } ?: ThemeMode.DARK
    }

    val languageFlow: Flow<AppLanguage> = context.transGuardPrefs.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val disclaimerAcceptedFlow: Flow<Boolean> = context.transGuardPrefs.data.map { prefs ->
        prefs[Keys.DISCLAIMER_ACCEPTED] ?: false
    }

    suspend fun saveSettings(settings: Esp32Settings) {
        context.transGuardPrefs.edit { prefs ->
            prefs[Keys.NODE_ID] = settings.nodeId.ifBlank { "TX-01" }
            prefs[Keys.HTTP_URL] = settings.httpUrl.trim()
            prefs[Keys.UDP_PORT] = settings.udpPort.coerceIn(1024, 65535)
            prefs[Keys.POLL_INTERVAL] = settings.pollIntervalSec.coerceIn(1, 60)
            prefs[Keys.PROTOCOL] = settings.protocol.name
            prefs[Keys.AUTO_SMS] = settings.autoSmsEnabled
            prefs[Keys.AUTO_SMS_WARNING] = settings.autoSmsOnWarning
            prefs[Keys.SMS_COOLDOWN] = settings.smsCooldownSec.coerceIn(10, 600)
            prefs[Keys.NOTIFICATIONS] = settings.notificationsEnabled
            prefs[Keys.OIL_TEMP_WARN] = settings.thresholds.oilTempWarn
            prefs[Keys.OIL_TEMP_CRIT] = settings.thresholds.oilTempCrit
            prefs[Keys.WINDING_TEMP_WARN] = settings.thresholds.windingTempWarn
            prefs[Keys.WINDING_TEMP_CRIT] = settings.thresholds.windingTempCrit
            prefs[Keys.GAS_WARN] = settings.thresholds.gasWarnPpm
            prefs[Keys.GAS_CRIT] = settings.thresholds.gasCritPpm
            prefs[Keys.CURRENT_WARN] = settings.thresholds.currentWarnA
            prefs[Keys.CURRENT_CRIT] = settings.thresholds.currentCritA
            prefs[Keys.OIL_LEVEL_WARN] = settings.thresholds.oilLevelWarnPct
            prefs[Keys.OIL_LEVEL_CRIT] = settings.thresholds.oilLevelCritPct
            prefs[Keys.VIB_WARN] = settings.thresholds.vibrationWarnG
            prefs[Keys.VIB_CRIT] = settings.thresholds.vibrationCritG
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.transGuardPrefs.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.transGuardPrefs.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setDisclaimerAccepted(accepted: Boolean) {
        context.transGuardPrefs.edit { it[Keys.DISCLAIMER_ACCEPTED] = accepted }
    }
}
