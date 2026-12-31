package com.fftools

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class MacroService : AccessibilityService() {

    companion object {
        var instance: MacroService? = null
        var targetX = 500f
        var targetY = 500f
        var active = false
        var tapsPerSecond = 35
    }

    private val handler = Handler(Looper.getMainLooper())
    private val runnable = object : Runnable {
        override fun run() {
            if (!active) return
            tap()
            val delay = (1000 / tapsPerSecond).coerceAtLeast(16)
            handler.postDelayed(this, delay.toLong())
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun startLoop() {
        active = true
        handler.post(runnable)
    }

    fun stopLoop() {
        active = false
        handler.removeCallbacks(runnable)
    }

    private fun tap() {
        if (targetX < 0 || targetY < 0) return
        val path = Path().apply { moveTo(targetX, targetY) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 5))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onDestroy() {
        stopLoop()
        instance = null
        super.onDestroy()
    }
}