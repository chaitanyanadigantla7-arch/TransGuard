package com.example.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetSocketAddress
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit

sealed interface Esp32Event {
    data class Payload(
        val raw: String,
        val source: String,
        val latencyMs: Long,
    ) : Esp32Event

    data class Error(
        val message: String,
        val source: String,
    ) : Esp32Event

    data class StatusMessage(val message: String) : Esp32Event
}

class Esp32Client {
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    suspend fun pingOnce(url: String): Esp32Event = withContext(Dispatchers.IO) {
        val normalized = normalizeUrl(url)
        val start = System.currentTimeMillis()
        runCatching {
            val request = Request.Builder()
                .url(normalized)
                .get()
                .header("Accept", "application/json, text/plain, */*")
                .build()
            httpClient.newCall(request).execute().use { response ->
                val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1)
                if (!response.isSuccessful) {
                    Esp32Event.Error("HTTP ${response.code}: ${response.message}", normalized)
                } else {
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        Esp32Event.Error("Empty response from ESP32", normalized)
                    } else {
                        Esp32Event.Payload(raw = body, source = "HTTP", latencyMs = elapsed)
                    }
                }
            }
        }.getOrElse { ex ->
            Esp32Event.Error(ex.message ?: "Unable to reach ESP32", normalized)
        }
    }

    fun pollHttp(url: String, intervalSec: Int): Flow<Esp32Event> = flow {
        while (currentCoroutineContext().isActive) {
            emit(pingOnce(url))
            delay(intervalSec.coerceIn(1, 60) * 1000L)
        }
    }.flowOn(Dispatchers.IO)

    fun listenUdp(port: Int): Flow<Esp32Event> = flow {
        var socket: DatagramSocket? = null
        try {
            socket = DatagramSocket(null).apply {
                reuseAddress = true
                bind(InetSocketAddress(port.coerceIn(1024, 65535)))
                soTimeout = 1000
            }
            emit(Esp32Event.StatusMessage("UDP listening on port $port"))
            val buffer = ByteArray(4096)
            while (currentCoroutineContext().isActive) {
                val packet = DatagramPacket(buffer, buffer.size)
                try {
                    socket.receive(packet)
                    val payload = String(packet.data, packet.offset, packet.length, Charsets.UTF_8).trim()
                    if (payload.isNotEmpty()) {
                        emit(
                            Esp32Event.Payload(
                                raw = payload,
                                source = "UDP ${packet.address?.hostAddress ?: ""}:$port",
                                latencyMs = 1L,
                            ),
                        )
                    }
                } catch (_: SocketTimeoutException) {
                    // Normal timeout so coroutine cancellation stays responsive
                }
            }
        } catch (ex: Exception) {
            emit(Esp32Event.Error(ex.message ?: "UDP socket error on port $port", "UDP:$port"))
        } finally {
            runCatching { socket?.close() }
        }
    }.flowOn(Dispatchers.IO)

    private fun normalizeUrl(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "http://$trimmed"
        }
    }
}
