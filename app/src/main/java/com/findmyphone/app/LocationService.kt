package com.findmyphone.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.telephony.SmsManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

/**
 * Foreground service: fetches one fresh GPS fix as fast as possible and
 * SMS-replies it to whoever sent the trigger code, then stops itself.
 * Target: whole round trip finished within a couple of seconds of the
 * SMS arriving, which is why it asks for PRIORITY_HIGH_ACCURACY with no
 * extra waiting and skips any UI.
 */
class LocationService : Service() {

    companion object {
        const val EXTRA_REPLY_TO = "reply_to"
        private const val CHANNEL_ID = "locate_my_phone_channel"
        private const val NOTIF_ID = 101
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val replyTo = intent?.getStringExtra(EXTRA_REPLY_TO)

        startForeground(NOTIF_ID, buildNotification())

        if (replyTo.isNullOrBlank()) {
            stopSelf(startId)
            return START_NOT_STICKY
        }

        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION)
            != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            sendSms(replyTo, "Locate My Phone: location permission not granted on this phone.")
            stopSelf(startId)
            return START_NOT_STICKY
        }

        val client = LocationServices.getFusedLocationProviderClient(this)
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setDurationMillis(8000) // give up after 8s if no fix, still reply with last-known
            .build()

        client.getCurrentLocation(request, null)
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    replyWithLocation(replyTo, location)
                    stopSelf(startId)
                } else {
                    // fall back to last known location so we always reply with *something*
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            replyWithLocation(replyTo, last)
                        } else {
                            sendSms(replyTo, "Locate My Phone: could not get a GPS fix right now.")
                        }
                        stopSelf(startId)
                    }.addOnFailureListener {
                        sendSms(replyTo, "Locate My Phone: location lookup failed.")
                        stopSelf(startId)
                    }
                }
            }
            .addOnFailureListener {
                sendSms(replyTo, "Locate My Phone: location lookup failed.")
                stopSelf(startId)
            }

        return START_NOT_STICKY
    }

    private fun replyWithLocation(replyTo: String, location: Location) {
        val mapsLink = "https://maps.google.com/?q=${location.latitude},${location.longitude}"
        val message = "My location: $mapsLink (accuracy ~${location.accuracy.toInt()}m)"
        sendSms(replyTo, message)
    }

    private fun sendSms(to: String, message: String) {
        try {
            val smsManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(SmsManager::class.java)
            } else {
                @Suppress("DEPRECATION")
                SmsManager.getDefault()
            }
            // Split for safety in case the message/link pushes it over 160 chars.
            val parts = smsManager.divideMessage(message)
            smsManager.sendMultipartTextMessage(to, null, parts, null, null)
        } catch (e: Exception) {
            // Nothing else we can do if SMS sending itself fails (e.g. no SIM / permission revoked).
        }
    }

    private fun buildNotification(): Notification {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }
}
