package com.fiangg.aodclock

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

/**
 * Reads and writes the system Always-On Display switch.
 * Needs WRITE_SECURE_SETTINGS, granted once over adb.
 */
object AodController {
    private const val SECURE_KEY = "doze_always_on"   // Pixel and most AOSP-based phones
    private const val SAMSUNG_KEY = "aod_mode"        // Samsung One UI (Settings.System)

    const val GRANT_COMMAND =
        "adb shell pm grant com.fiangg.aodclock android.permission.WRITE_SECURE_SETTINGS"

    fun canWrite(context: Context): Boolean =
        context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isOn(context: Context): Boolean {
        val resolver = context.contentResolver
        val secureOn = Settings.Secure.getInt(resolver, SECURE_KEY, 0) == 1
        val samsungOn = Settings.System.getInt(resolver, SAMSUNG_KEY, -1) == 1
        return secureOn || samsungOn
    }

    fun setOn(context: Context, on: Boolean): Boolean {
        if (!canWrite(context)) return false
        val resolver = context.contentResolver
        val value = if (on) 1 else 0
        var ok = false

        try {
            ok = Settings.Secure.putInt(resolver, SECURE_KEY, value)
        } catch (e: Exception) {
            // ignore, try the other key
        }

        // Only touch the Samsung key when the phone already has it.
        try {
            if (Settings.System.getInt(resolver, SAMSUNG_KEY, -1) != -1) {
                val samsungOk = Settings.System.putInt(resolver, SAMSUNG_KEY, value)
                ok = ok || samsungOk
            }
        } catch (e: Exception) {
            // ignore
        }
        return ok
    }
}
