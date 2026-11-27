package com.fiangg.aodclock

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.fiangg.aodclock.ui.AodClockTheme
import com.fiangg.aodclock.ui.ClockScreen

/** Full-screen bedside clock: screen stays on, black background, tap to leave. */
class ClockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val prefs = Prefs(this)
        if (prefs.dimClock) {
            val params = window.attributes
            params.screenBrightness = 0.1f
            window.attributes = params
        }

        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        val use24h = prefs.use24h
        setContent {
            AodClockTheme(darkTheme = true) {
                ClockScreen(use24h = use24h, onExit = { finish() })
            }
        }
    }
}
