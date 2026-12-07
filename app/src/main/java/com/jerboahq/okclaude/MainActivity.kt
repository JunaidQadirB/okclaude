package com.jerboahq.okclaude

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView

/** One plain screen: the setup steps, a start/stop switch and a test button. */
class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (16 * resources.displayMetrics.density).toInt()
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad * 3, pad, pad)
        }
        status = TextView(this).apply { textSize = 16f; setPadding(0, 0, 0, pad) }
        col.addView(status)

        col.addView(button("1. Allow microphone") {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.POST_NOTIFICATIONS), 1)
        })
        col.addView(button("2. Turn on OK Claude in Accessibility") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        col.addView(button("3. Battery: no restrictions") {
            startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:$packageName")))
        })
        col.addView(button("4. Xiaomi: allow Autostart") { openAutostart() })
        col.addView(button("Start listening") { start() })
        col.addView(button("Stop listening") {
            Bridge.prefs(this).edit().putBoolean("enabled", false).apply()
            stopService(Intent(this, WakeService::class.java)); refresh()
        })
        col.addView(button("Test: open Claude voice now") {
            if (Bridge.service == null) startForegroundService(Intent(this, WakeService::class.java))
            window.decorView.postDelayed({ Bridge.service?.openClaudeVoice() }, 500)
        })
        col.addView(CheckBox(this).apply {
            text = "Listen while the screen is off"
            isChecked = Bridge.listenScreenOff(this@MainActivity)
            setOnCheckedChangeListener { _, on -> Bridge.prefs(this@MainActivity).edit().putBoolean("screen_off", on).apply() }
        })
        col.addView(TextView(this).apply {
            text = "Say: ok claude · hey claude · ok ashley · hey ashley"
            setPadding(0, pad, 0, 0)
        })
        setContentView(col)
        if (intent.getBooleanExtra(EXTRA_START, false)) start()
    }

    private fun start() {
        Bridge.prefs(this).edit().putBoolean("enabled", true).apply()
        startForegroundService(Intent(this, WakeService::class.java)); refresh()
    }

    /** Xiaomi's own Autostart screen, or the app's settings page on other phones. */
    private fun openAutostart() {
        val miui = Intent().setClassName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")
        try { startActivity(miui) } catch (e: Exception) {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
        }
    }

    companion object { const val EXTRA_START = "start" }

    override fun onResume() { super.onResume(); refresh() }

    override fun onRequestPermissionsResult(code: Int, perms: Array<out String>, results: IntArray) = refresh()

    private fun refresh() {
        val mic = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val battery = getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)
        status.text = buildString {
            appendLine("Microphone: ${if (mic) "allowed" else "not allowed"}")
            appendLine("Accessibility: ${if (Bridge.a11yConnected) "on" else "off"}")
            appendLine("Battery: ${if (battery) "no restrictions" else "restricted"}")
            append("Listening service: ${if (Bridge.service != null) "running" else "stopped"}")
        }
    }

    private fun button(label: String, onClick: (View) -> Unit) =
        Button(this).apply { text = label; isAllCaps = false; setOnClickListener(onClick) }
}
