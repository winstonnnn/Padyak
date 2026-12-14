package com.padyak.core.data.crash

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.content.ContextCompat
import com.padyak.core.domain.model.EmergencyContact
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Sends the SOS text from the rider's own SIM (normal SMS rates, no paid API).
 *
 * Google Play limits the SEND_SMS permission. Before publishing, either get Play's approval
 * or replace this class with another sender (for example push notifications via a server).
 */
@Singleton
class EmergencySmsSender @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED

    /** Returns the names of contacts we could NOT text. */
    fun send(contacts: List<EmergencyContact>, message: String): List<String> {
        if (!hasPermission()) return contacts.map { it.name }

        val smsManager = smsManager()
        val parts = smsManager.divideMessage(message) // long messages are split into parts

        return contacts.mapNotNull { contact ->
            val sent = runCatching {
                smsManager.sendMultipartTextMessage(contact.phone, null, parts, null, null)
            }.isSuccess
            if (sent) null else contact.name
        }
    }

    private fun smsManager(): SmsManager =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(SmsManager::class.java)
        } else {
            @Suppress("DEPRECATION")
            SmsManager.getDefault()
        }
}
