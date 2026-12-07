package com.jerboahq.okclaude

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/** Presses Claude's "Voice Mode" button after a wake word, and resumes listening once Claude is left. */
class ClaudeTapService : AccessibilityService() {
    override fun onServiceConnected() { Bridge.a11yConnected = true }
    override fun onDestroy() { Bridge.a11yConnected = false; super.onDestroy() }
    override fun onInterrupt() {}

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (pkg == Bridge.CLAUDE) {
            if (Bridge.isPending() && pressVoiceMode()) Bridge.clearPending()
            return
        }
        // Left Claude for another real app: start listening again.
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            pkg != "com.android.systemui" && pkg != packageName && !Bridge.isPending()
        ) Bridge.service?.resume()
    }

    private fun pressVoiceMode(): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = find(root) ?: return false
        var target: AccessibilityNodeInfo? = node
        while (target != null && !target.isClickable) target = target.parent
        if (target?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true) {
            Log.i(WakeService.TAG, "pressed Voice Mode"); return true
        }
        val r = Rect().also { node.getBoundsInScreen(it) }
        val path = Path().apply { moveTo(r.exactCenterX(), r.exactCenterY()) }
        return dispatchGesture(
            GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 60)).build(), null, null)
    }

    private fun find(n: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        if (n.contentDescription?.toString() == Bridge.VOICE_BUTTON) return n
        for (i in 0 until n.childCount) n.getChild(i)?.let { c -> find(c)?.let { return it } }
        return null
    }
}
