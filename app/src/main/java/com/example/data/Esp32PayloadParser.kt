package com.example.data

import org.json.JSONObject
import java.util.Locale

object Esp32PayloadParser {

    fun parse(raw: String, defaultNodeId: String, isTestPacket: Boolean = false): ParsedTelemetry? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null

        // Try JSON first
        if (trimmed.startsWith("{")) {
            return parseJson(trimmed, defaultNodeId, isTestPacket)
        }
        // Fallback: key=value pairs separated by commas, semicolons, or newlines (common ESP32 Serial/UDP text format)
        if (trimmed.contains("=") || trimmed.contains(":")) {
            return parseKeyValue(trimmed, defaultNodeId, isTestPacket)
        }
        // Plain text message from ESP32
        return ParsedTelemetry(
            nodeId = defaultNodeId,
            espMessage = trimmed,
            rawPayload = trimmed,
            isTestPacket = isTestPacket,
        )
    }

    private fun parseJson(raw: String, defaultNodeId: String, isTestPacket: Boolean): ParsedTelemetry? {
        return runCatching {
            val json = JSONObject(raw)
            val gpsObj = json.optJSONObject("gps") ?: json.optJSONObject("location")

            fun optFloat(vararg keys: String): Float? {
                for (k in keys) {
                    if (json.has(k) && !json.isNull(k)) {
                        val v = json.optString(k).toFloatOrNull()
                        if (v != null && v.isFinite()) return v
                    }
                }
                return null
            }

            fun optDoubleNested(obj: JSONObject?, vararg keys: String): Double? {
                for (k in keys) {
                    if (json.has(k) && !json.isNull(k)) {
                        val v = json.optString(k).toDoubleOrNull()
                        if (v != null && v.isFinite()) return v
                    }
                    if (obj != null && obj.has(k) && !obj.isNull(k)) {
                        val v = obj.optString(k).toDoubleOrNull()
                        if (v != null && v.isFinite()) return v
                    }
                }
                return null
            }

            fun optStringAny(vararg keys: String): String? {
                for (k in keys) {
                    if (json.has(k) && !json.isNull(k)) {
                        val s = json.optString(k).trim()
                        if (s.isNotEmpty()) return s
                    }
                }
                return null
            }

            val nodeId = optStringAny("id", "node_id", "nodeId", "transformer_id", "tx_id") ?: defaultNodeId
            val oilTemp = optFloat("oil_temp", "oilTemp", "temp", "temperature", "t_oil")
            val windingTemp = optFloat("winding_temp", "windingTemp", "winding", "hotspot", "t_winding")
            val gas = optFloat("gas", "gas_ppm", "smoke", "ppm", "mq2", "mq5", "dga")
            val current = optFloat("current", "load_current", "load", "amp", "amps", "i_load")
            val oilLevel = optFloat("oil_level", "oilLevel", "level", "oil_pct")
            val vibration = optFloat("vibration", "vib", "tilt", "accel", "g")
            val humidity = optFloat("humidity", "hum", "rh")
            val voltage = optFloat("voltage", "volt", "volts", "v_line")
            val lat = optDoubleNested(gpsObj, "lat", "latitude")
            val lng = optDoubleNested(gpsObj, "lng", "lon", "longitude")
            val alt = optDoubleNested(gpsObj, "alt", "altitude")?.toFloat()
            val sats = (optDoubleNested(gpsObj, "sats", "satellites") ?: 0.0).toInt().takeIf { it > 0 }
            val espMsg = optStringAny("msg", "message", "alert", "sms", "sms_text")
            val statusStr = optStringAny("status", "risk", "severity", "blast_risk")
            val statusOverride = statusStr?.let { RiskLevel.fromString(it) }

            ParsedTelemetry(
                nodeId = nodeId,
                oilTemp = oilTemp,
                windingTemp = windingTemp,
                gasPpm = gas,
                loadCurrent = current,
                oilLevelPct = oilLevel,
                vibrationG = vibration,
                humidityPct = humidity,
                voltageV = voltage,
                latitude = lat,
                longitude = lng,
                altitudeM = alt,
                satellites = sats,
                espMessage = espMsg,
                statusOverride = if (statusStr != null) statusOverride else null,
                rawPayload = raw,
                isTestPacket = isTestPacket || json.optBoolean("test", false),
            )
        }.getOrNull()
    }

    private fun parseKeyValue(raw: String, defaultNodeId: String, isTestPacket: Boolean): ParsedTelemetry {
        val map = mutableMapOf<String, String>()
        val parts = raw.split(Regex("[,;\n]+"))
        for (part in parts) {
            val sepIdx = part.indexOf('=').takeIf { it > 0 } ?: part.indexOf(':')
            if (sepIdx > 0 && sepIdx < part.lastIndex) {
                val key = part.substring(0, sepIdx).trim().lowercase(Locale.US)
                val value = part.substring(sepIdx + 1).trim()
                if (key.isNotEmpty() && value.isNotEmpty()) {
                    map[key] = value
                }
            }
        }
        fun f(vararg keys: String): Float? = keys.firstNotNullOfOrNull { map[it]?.toFloatOrNull() }
        fun d(vararg keys: String): Double? = keys.firstNotNullOfOrNull { map[it]?.toDoubleOrNull() }
        fun s(vararg keys: String): String? = keys.firstNotNullOfOrNull { map[it] }

        return ParsedTelemetry(
            nodeId = s("id", "node", "tx") ?: defaultNodeId,
            oilTemp = f("oil_temp", "temp", "t"),
            windingTemp = f("winding_temp", "winding", "wt"),
            gasPpm = f("gas", "ppm", "smoke", "mq2"),
            loadCurrent = f("current", "amp", "load", "i"),
            oilLevelPct = f("oil_level", "level", "oil"),
            vibrationG = f("vibration", "vib", "g"),
            humidityPct = f("humidity", "hum", "h"),
            voltageV = f("voltage", "volt", "v"),
            latitude = d("lat", "latitude"),
            longitude = d("lng", "lon", "longitude"),
            altitudeM = f("alt", "altitude"),
            satellites = f("sats", "sat")?.toInt(),
            espMessage = s("msg", "message", "alert", "sms"),
            statusOverride = s("status", "risk")?.let { RiskLevel.fromString(it) },
            rawPayload = raw,
            isTestPacket = isTestPacket,
        )
    }

    const val SAMPLE_JSON_TEMPLATE = """{
  "id": "TX-01",
  "oil_temp": 64.5,
  "winding_temp": 78.2,
  "gas": 145,
  "current": 58.4,
  "oil_level": 82,
  "vibration": 0.9,
  "humidity": 52,
  "voltage": 231.5,
  "lat": 17.385044,
  "lng": 78.486671,
  "sats": 9,
  "msg": "Transformer operating normally"
}"""
}
