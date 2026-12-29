package com.findmyphone.app

import android.content.Context

/**
 * Simple wrapper around SharedPreferences to store the secret code
 * that unlocks the "send me my location" SMS command.
 */
object Prefs {
    private const val FILE = "locate_my_phone_prefs"
    private const val KEY_CODE = "secret_code"
    private const val KEY_ARMED = "armed"

    private fun prefs(context: Context) =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getCode(context: Context): String =
        prefs(context).getString(KEY_CODE, "") ?: ""

    fun setCode(context: Context, code: String) {
        prefs(context).edit().putString(KEY_CODE, code.trim()).apply()
    }

    fun isArmed(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ARMED, false)

    fun setArmed(context: Context, armed: Boolean) {
        prefs(context).edit().putBoolean(KEY_ARMED, armed).apply()
    }
}
