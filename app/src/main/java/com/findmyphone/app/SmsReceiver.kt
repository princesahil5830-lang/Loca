package com.findmyphone.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage

/**
 * Manifest-registered receiver -> Android wakes the app up for this,
 * even if the app was swiped away from Recents or the phone rebooted
 * (as long as it hasn't been "Force Stopped" from Settings, and
 * battery optimization is disabled for the app - handled in MainActivity).
 *
 * It does almost nothing itself: checks the message text against the
 * secret code, and if it matches, immediately hands off to a foreground
 * Service, because fetching GPS + sending a reply SMS can take a moment
 * longer than a BroadcastReceiver is allowed to run.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        if (!Prefs.isArmed(context)) return

        val secretCode = Prefs.getCode(context)
        if (secretCode.isBlank()) return

        val messages: Array<SmsMessage> = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return

        // Multi-part SMS: all parts share the same sender, so just concat the bodies.
        val sender = messages[0].originatingAddress ?: return
        val fullBody = messages.joinToString(separator = "") { it.messageBody ?: "" }

        if (fullBody.trim().equals(secretCode, ignoreCase = true)) {
            val serviceIntent = Intent(context, LocationService::class.java).apply {
                putExtra(LocationService.EXTRA_REPLY_TO, sender)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
    }
}
