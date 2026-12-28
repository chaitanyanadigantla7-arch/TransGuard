package com.example.sms

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.telephony.SmsManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.EmergencyContactEntity
import com.example.data.SmsDispatchStatus

data class SmsDispatchResult(
    val status: SmsDispatchStatus,
    val sentCount: Int,
    val recipientsSummary: String,
    val error: String? = null,
)

class SmsDispatcher(private val context: Context) {

    fun hasSmsPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED

    fun hasNotificationPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    fun sendAutomatedSms(
        contacts: List<EmergencyContactEntity>,
        message: String,
    ): SmsDispatchResult {
        if (contacts.isEmpty()) {
            return SmsDispatchResult(SmsDispatchStatus.NO_CONTACTS, 0, "No active recipients")
        }
        if (!hasSmsPermission()) {
            return SmsDispatchResult(SmsDispatchStatus.NO_PERMISSION, 0, "SEND_SMS permission not granted")
        }

        val smsManager: SmsManager = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(SmsManager::class.java) ?: SmsManager.getDefault()
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
        } catch (ex: Exception) {
            return SmsDispatchResult(SmsDispatchStatus.FAILED, 0, "SMS unavailable", ex.message)
        }

        val sentNames = mutableListOf<String>()
        var lastError: String? = null

        for (contact in contacts) {
            val cleanNumber = contact.phoneNumber.replace(Regex("[^0-9+]"), "")
            if (cleanNumber.length < 5) continue
            runCatching {
                val parts = smsManager.divideMessage(message)
                if (parts.size > 1) {
                    smsManager.sendMultipartTextMessage(cleanNumber, null, parts, null, null)
                } else {
                    smsManager.sendTextMessage(cleanNumber, null, message, null, null)
                }
                sentNames += contact.name
            }.onFailure { err ->
                lastError = err.message
            }
        }

        return if (sentNames.isNotEmpty()) {
            SmsDispatchResult(
                status = SmsDispatchStatus.AUTO_SENT,
                sentCount = sentNames.size,
                recipientsSummary = sentNames.joinToString(", "),
                error = lastError,
            )
        } else {
            SmsDispatchResult(
                status = SmsDispatchStatus.FAILED,
                sentCount = 0,
                recipientsSummary = "Failed to send",
                error = lastError ?: "SMS dispatch failed",
            )
        }
    }

    fun openSmsComposer(phoneNumbers: List<String>, message: String): Boolean {
        val cleaned = phoneNumbers.map { it.replace(Regex("[^0-9+]"), "") }.filter { it.isNotEmpty() }
        val target = cleaned.joinToString(";")
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$target")
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openMaps(latitude: Double, longitude: Double, label: String): Boolean {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(geoIntent) }.isSuccess) return true
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://maps.google.com/?q=$latitude,$longitude"),
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
    }

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notif_channel_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_desc)
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun showAlertNotification(title: String, body: String, notificationId: Int) {
        if (!hasNotificationPermission()) return
        ensureNotificationChannel()
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        runCatching { manager.notify(notificationId, notif) }
    }

    companion object {
        private const val CHANNEL_ID = "transguard_alerts"
    }
}
