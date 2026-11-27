package com.fiangg.aodclock

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("aodclock", Context.MODE_PRIVATE)

    var use24h: Boolean
        get() = sp.getBoolean("use24h", true)
        set(value) {
            sp.edit().putBoolean("use24h", value).apply()
        }

    var dimClock: Boolean
        get() = sp.getBoolean("dimClock", true)
        set(value) {
            sp.edit().putBoolean("dimClock", value).apply()
        }
}
