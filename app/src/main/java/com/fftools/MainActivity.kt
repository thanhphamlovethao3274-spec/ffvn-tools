package com.fftools

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val adb = AdbBridge()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val hostEt = findViewById<EditText>(R.id.hostEt)
        val portEt = findViewById<EditText>(R.id.portEt)
        val connectBtn = findViewById<Button>(R.id.connectBtn)
        val statusTv = findViewById<TextView>(R.id.statusTv)
        val resSeek = findViewById<SeekBar>(R.id.resSeek)
        val resLabel = findViewById<TextView>(R.id.resLabel)
        val sensSeek = findViewById<SeekBar>(R.id.sensSeek)
        val sensLabel = findViewById<TextView>(R.id.sensLabel)
        val applyRes = findViewById<Button>(R.id.applyRes)
        val applySens = findViewById<Button>(R.id.applySens)
        val startOverlay = findViewById<Button>(R.id.startOverlay)

        connectBtn.setOnClickListener {
            adb.connect(hostEt.text.toString(), portEt.text.toString().toIntOrNull() ?: 5555) { ok, msg ->
                runOnUiThread { statusTv.text = msg }
            }
        }

        resSeek.max = 70
        resSeek.progress = 20
        resLabel.text = "${30 + resSeek.progress}%"
        resSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                resLabel.text = "${30 + p}%"
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        applyRes.setOnClickListener {
            val percent = 30 + resSeek.progress
            val scale = percent / 100.0
            adb.sendCmd("shell cmd game set --downscale $scale com.garena.ffvn") {
                runOnUiThread { statusTv.text = "Đặt ${percent}%" }
            }
        }

        sensSeek.max = 40
        sensSeek.progress = 5
        sensLabel.text = String.format("%.1fx", 1.0 + sensSeek.progress / 10.0)
        sensSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, f: Boolean) {
                sensLabel.text = String.format("%.1fx", 1.0 + p / 10.0)
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })

        applySens.setOnClickListener {
            val val_ = (1.0 + sensSeek.progress / 10.0) * 100
            adb.sendCmd("shell settings put system pointer_speed ${val_.toInt()}") {
                runOnUiThread { statusTv.text = "Sens: ${sensLabel.text}" }
            }
        }

        startOverlay.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:$packageName")))
            } else {
                startService(Intent(this, OverlayService::class.java))
            }
        }
    }
}