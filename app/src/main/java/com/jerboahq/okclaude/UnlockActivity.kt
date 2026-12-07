package com.jerboahq.okclaude

import android.app.Activity
import android.app.KeyguardManager
import android.os.Bundle

/**
 * Invisible screen shown over the lock screen after a wake phrase. It asks for
 * fingerprint, face or PIN; once unlocked it opens Claude, otherwise it just closes.
 */
class UnlockActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        getSystemService(KeyguardManager::class.java).requestDismissKeyguard(this,
            object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() { Bridge.launchClaude(this@UnlockActivity); finish() }
                override fun onDismissCancelled() { finish() }
                override fun onDismissError() { finish() }
            })
    }
}
