package com.fftools

import java.io.OutputStream
import java.net.Socket
import kotlin.concurrent.thread

class AdbBridge {
    private var socket: Socket? = null
    private var out: OutputStream? = null

    fun connect(host: String, port: Int, onResult: (Boolean, String) -> Unit) {
        thread {
            try {
                socket = Socket(host, port).apply { soTimeout = 5000 }
                out = socket!!.getOutputStream()
                onResult(true, "Connected $host:$port")
            } catch (e: Exception) {
                onResult(false, "Fail: ${e.message}")
            }
        }
    }

    fun sendCmd(cmd: String, onResult: ((String) -> Unit)? = null) {
        thread {
            try {
                out?.write("$cmd\n".toByteArray())
                onResult?.invoke("Sent: $cmd")
            } catch (e: Exception) {
                onResult?.invoke("Err: ${e.message}")
            }
        }
    }

    fun disconnect() {
        try { socket?.close() } catch (_: Exception) {}
        socket = null; out = null
    }
}