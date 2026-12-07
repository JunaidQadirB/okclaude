package com.jerboahq.okclaude

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.RecognitionListener
import org.vosk.android.SpeechService
import org.vosk.android.StorageService

/** Foreground service: listens for the wake phrases with Vosk, then hands off to Claude. */
class WakeService : Service(), RecognitionListener {
    private val main = Handler(Looper.getMainLooper())
    private var model: Model? = null
    private var speech: SpeechService? = null
    private var screenOn = true
    private var waking = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            screenOn = i.action == Intent.ACTION_SCREEN_ON
            if (!screenOn && !Bridge.listenScreenOff(this@WakeService)) pause() else resume()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Bridge.service = this
        startForeground(1, notification("Starting…"), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        registerReceiver(screenReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON); addAction(Intent.ACTION_SCREEN_OFF)
        })
        StorageService.unpack(this, "model-en-us", "model",
            { m -> model = m; resume() },
            { e -> Log.e(TAG, "model unpack failed", e); notify("Model failed to load") })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        unregisterReceiver(screenReceiver)
        clearUnlockWait()
        speech?.let { it.stop(); it.shutdown() }
        speech = null
        model?.close(); model = null
        Bridge.service = null
        super.onDestroy()
    }

    /** Start (or restart) listening, unless we should stay quiet right now. */
    fun resume() = main.post {
        val m = model ?: return@post
        if (speech != null) return@post
        if (!screenOn && !Bridge.listenScreenOff(this)) return@post
        try {
            val rec = Recognizer(m, 16000f, WakePhrases.grammar(WakePhrases.DEFAULT))
                .apply { setWords(true) } // per-word confidence for WakePhrases.matches
            waking = false
            speech = SpeechService(rec, 16000f).also { it.startListening(this) }
            notify("Listening for “OK Claude”")
        } catch (e: Exception) {
            Log.e(TAG, "start listening failed", e); notify("Mic unavailable")
        }
    }

    /** Stop listening and release the microphone. */
    fun pause() = main.post {
        // stop() interrupts and joins Vosk's audio thread; releasing the recorder
        // while that thread is mid-read throws and kills the process.
        speech?.let { it.stop(); it.shutdown() }
        speech = null
        notify("Paused")
    }

    private fun onWake() {
        if (waking) return
        waking = true
        Log.i(TAG, "wake phrase heard")
        pause()
        openClaudeVoice()
    }

    /** Wake the screen, open Claude, and let the accessibility service press Voice Mode. */
    fun openClaudeVoice() {
        val pm = getSystemService(PowerManager::class.java)
        @Suppress("DEPRECATION")
        pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP, "okclaude:wake")
            .acquire(5_000)
        if (getSystemService(KeyguardManager::class.java).isKeyguardLocked) {
            // Claude cannot show over the lock screen. Show the unlock prompt, and open
            // Claude only on USER_PRESENT: HyperOS reports keyguard-dismiss success too early.
            openAfterUnlock()
            startActivity(Intent(this, UnlockActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } else if (!Bridge.launchClaude(this)) {
            notify("Claude app not installed")
        }
    }

    private var unlockReceiver: BroadcastReceiver? = null

    private fun openAfterUnlock() {
        unlockReceiver?.let { unregisterReceiver(it) }
        val r = object : BroadcastReceiver() {
            override fun onReceive(c: Context, i: Intent) { clearUnlockWait(); Bridge.launchClaude(this@WakeService) }
        }
        unlockReceiver = r
        registerReceiver(r, IntentFilter(Intent.ACTION_USER_PRESENT))
        main.postDelayed({ clearUnlockWait() }, 30_000)
    }

    private fun clearUnlockWait() {
        unlockReceiver?.let { unregisterReceiver(it) }
        unlockReceiver = null
    }

    // Partial results fire on half-heard speech; decide only on a finished utterance.
    override fun onPartialResult(hypothesis: String) {}
    override fun onResult(hypothesis: String) {
        if (WakePhrases.matches(hypothesis)) onWake() else if (hypothesis.contains("claude") || hypothesis.contains("ashley"))
            Log.d(TAG, "rejected: $hypothesis")
    }
    override fun onFinalResult(hypothesis: String) {}
    override fun onError(e: Exception) { Log.e(TAG, "recognizer error", e); pause(); main.postDelayed({ resume() }, 3_000) }
    override fun onTimeout() { pause(); resume() }

    private fun notify(text: String) =
        getSystemService(NotificationManager::class.java).notify(1, notification(text))

    private fun notification(text: String): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("wake", "Wake word", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, "wake")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentTitle("OK Claude")
            .setContentText(text)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    companion object { const val TAG = "OkClaude" }
}
