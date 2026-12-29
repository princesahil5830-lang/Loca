package com.findmyphone.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * The SmsReceiver is manifest-registered so Android re-enables it on its own
 * after a reboot - this class exists only as a safe place to hook future
 * "re-arm after reboot" logic if ever needed. Currently a no-op placeholder.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Nothing required: manifest-registered receivers and SharedPreferences
        // both already survive reboot automatically.
    }
}
