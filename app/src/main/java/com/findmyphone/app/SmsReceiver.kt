package com.findmyphone.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import android.telephony.SmsMessage

class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        if (!Prefs.isArmed(context)) return

        val secretCode = Prefs.getCode(context)
        if (secretCode.isBlank()) return

        val messages: Array<SmsMessage> = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isEmpty()) return

        val sender = messages[0].originatingAddress ?: return
        val fullBody = messages.joinToString(separator = "") { it.messageBody ?: "" }

        if (fullBody.trim().equals(secretCode, ignoreCase = true)) {
            // SMS ko turant abort kar dete hain, taaki default Messages app
            // tak pahunche hi na, aur koi notification ya inbox entry bane hi na.
            abortBroadcast()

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
