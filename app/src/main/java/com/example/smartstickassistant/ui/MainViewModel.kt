package com.example.smartstickassistant.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartstickassistant.core.comm.StickCommunicationManager
import com.example.smartstickassistant.core.engine.DecisionEngine
import com.example.smartstickassistant.core.ml.ObjectDetectorHelper
import com.example.smartstickassistant.core.tts.TtsManager
import com.example.smartstickassistant.data.model.StickData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val ttsManager = TtsManager(application)
    private val decisionEngine = DecisionEngine { message ->
        ttsManager.speak(message, ttsSpeed.value)
    }

    private val detectorListener = object : ObjectDetectorHelper.DetectorListener {
        override fun onError(error: String) {
            _errorState.value = error
        }

        override fun onResults(results: List<ObjectDetectorHelper.DetectionResult>, inferenceTime: Long) {
            if (isDetectionActive.value && appMode.value == AppMode.APP) {
                decisionEngine.processPhoneDetections(results)
                _currentDetections.value = results
            }
        }
    }

    private val objectDetectorHelper = ObjectDetectorHelper(
        context = application,
        detectorListener = detectorListener
    )

    private val stickCommManager = StickCommunicationManager(
        onDataReceived = { data ->
            if (isDetectionActive.value && appMode.value == AppMode.STICK) {
                decisionEngine.processStickData(data)
                _lastStickData.value = data
            }
        },
        onStatusChanged = { connected ->
            _isStickConnected.value = connected
        }
    )

    // UI States
    val appMode = mutableStateOf(AppMode.APP)
    val isDetectionActive = mutableStateOf(false)
    val ttsSpeed = mutableStateOf(1.0f)
    val stickIp = mutableStateOf("192.168.1.100")
    val stickPort = mutableStateOf(5000)

    private val _isStickConnected = MutableStateFlow(false)
    val isStickConnected: StateFlow<Boolean> = _isStickConnected

    private val _currentDetections = MutableStateFlow<List<ObjectDetectorHelper.DetectionResult>>(emptyList())
    val currentDetections: StateFlow<List<ObjectDetectorHelper.DetectionResult>> = _currentDetections

    private val _lastStickData = MutableStateFlow<StickData?>(null)
    val lastStickData: StateFlow<StickData?> = _lastStickData

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState

    fun toggleDetection() {
        isDetectionActive.value = !isDetectionActive.value
        if (isDetectionActive.value) {
            ttsManager.speak("Detection started")
            if (appMode.value == AppMode.STICK && !isStickConnected.value) {
                connectToStick()
            }
        } else {
            ttsManager.speak("Detection stopped")
        }
    }

    fun setMode(mode: AppMode) {
        appMode.value = mode
        ttsManager.speak("Switched to ${mode.name} mode")
        if (mode == AppMode.STICK && !isStickConnected.value && isDetectionActive.value) {
            connectToStick()
        }
    }

    fun connectToStick() {
        viewModelScope.launch {
            stickCommManager.connect(stickIp.value, stickPort.value)
        }
    }

    fun sendSos() {
        // Simulate SOS
        val message = "SOS sent with location. Lat: 12.9716, Long: 77.5946"
        ttsManager.speak(message)
    }

    fun onFrameCaptured(bitmap: Bitmap, rotation: Int) {
        if (isDetectionActive.value && appMode.value == AppMode.APP) {
            objectDetectorHelper.detectLivestreamFrame(bitmap, rotation)
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
        objectDetectorHelper.clearObjectDetector()
        stickCommManager.disconnect()
    }

    enum class AppMode {
        APP, STICK
    }
}
