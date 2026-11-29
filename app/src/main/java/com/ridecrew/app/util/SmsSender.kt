package com.ridecrew.app.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

/** Sends text messages with the phone's own SIM. Needs the SEND_SMS permission. */
class SmsSender(private val context: Context) {
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    /**
     * Sends [message] to [phone], split into parts when it is longer than one SMS.
     * Returns false when permission is missing or the system refuses; never throws.
     */
    fun send(phone: String, message: String): Boolean {
        if (!hasPermission() || phone.isBlank()) return false
        return try {
            val manager = context.getSystemService(SmsManager::class.java)
            val parts = manager.divideMessage(message)
            manager.sendMultipartTextMessage(phone, null, parts, null, null)
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Sends to every number. Returns how many were accepted by the system. */
    fun sendAll(phones: List<String>, message: String): Int = phones.count { send(it, message) }
}
