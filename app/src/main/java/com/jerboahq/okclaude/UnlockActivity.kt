package com.jerboahq.okclaude

import android.app.Activity
import android.app.KeyguardManager
import android.os.Bundle

/**
 * Invisible screen shown over the lock screen after a wake phrase. It asks for
 * for fingerprint, face or PIN, then closes.
 */
class UnlockActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        // Only brings up the unlock prompt. WakeService opens Claude on USER_PRESENT,
        // because this callback can report success before the phone is really unlocked.
        getSystemService(KeyguardManager::class.java).requestDismissKeyguard(this,
            object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() { finish() }
                override fun onDismissCancelled() { finish() }
                override fun onDismissError() { finish() }
            })
    }
}
