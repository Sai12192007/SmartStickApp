package com.example.smartstickassistant.core.comm

import android.util.Log
import com.example.smartstickassistant.data.model.StickData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.Socket

class StickCommunicationManager(
    private val onDataReceived: (StickData) -> Unit,
    private val onStatusChanged: (Boolean) -> Unit
) {
    private var socket: Socket? = null
    private var isRunning = false

    suspend fun connect(ip: String, port: Int) {
        withContext(Dispatchers.IO) {
            try {
                socket = Socket(ip, port)
                isRunning = true
                onStatusChanged(true)
                listenForData()
            } catch (e: Exception) {
                Log.e("StickComm", "Connection failed: ${e.message}")
                onStatusChanged(false)
            }
        }
    }

    private fun listenForData() {
        try {
            val reader = BufferedReader(InputStreamReader(socket?.getInputStream()))
            while (isRunning) {
                val line = reader.readLine() ?: break
                try {
                    val data = Json.decodeFromString<StickData>(line)
                    onDataReceived(data)
                } catch (e: Exception) {
                    Log.e("StickComm", "Error parsing data: ${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.e("StickComm", "Read error: ${e.message}")
        } finally {
            disconnect()
        }
    }

    fun disconnect() {
        isRunning = false
        try {
            socket?.close()
        } catch (e: Exception) {
            Log.e("StickComm", "Error closing socket: ${e.message}")
        }
        socket = null
        onStatusChanged(false)
    }
}
