package com.jerboahq.okclaude

import android.content.Context
import android.os.SystemClock

/** In-process glue between the listening service and the accessibility service. */
object Bridge {
    const val CLAUDE = "com.anthropic.claude"
    const val VOICE_BUTTON = "Voice Mode"
    private const val PENDING_WINDOW_MS = 30_000L

    @Volatile private var pendingUntil = 0L
    @Volatile var service: WakeService? = null
    @Volatile var a11yConnected = false

    fun markPending() { pendingUntil = SystemClock.elapsedRealtime() + PENDING_WINDOW_MS }
    fun clearPending() { pendingUntil = 0L }
    fun isPending() = SystemClock.elapsedRealtime() < pendingUntil

    fun prefs(ctx: Context) = ctx.getSharedPreferences("okclaude", Context.MODE_PRIVATE)
    fun listenScreenOff(ctx: Context) = prefs(ctx).getBoolean("screen_off", true)
}
