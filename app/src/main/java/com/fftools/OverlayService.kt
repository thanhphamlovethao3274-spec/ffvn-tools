package com.fftools

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var view: View? = null

    override fun onBind(intent: Intent?) = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        val btn = Button(this).apply {
            text = "TAP"
            setOnTouchListener { _, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        MacroService.targetX = 500f
                        MacroService.targetY = 500f
                        MacroService.instance?.startLoop()
                    }
                    MotionEvent.ACTION_UP -> MacroService.instance?.stopLoop()
                }
                true
            }
        }
        layout.addView(btn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 300
        }
        view = layout
        wm.addView(layout, params)
    }

    override fun onDestroy() {
        view?.let { wm.removeView(it) }
        super.onDestroy()
    }
}