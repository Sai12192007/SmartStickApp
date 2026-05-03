package com.example.smartstickassistant.core.engine

import android.os.SystemClock
import com.example.smartstickassistant.core.ml.ObjectDetectorHelper
import com.example.smartstickassistant.data.model.StickData

class DecisionEngine(
    private val onSpeakRequested: (String) -> Unit
) {
    private var lastSpeechTime = 0L
    private val speechCooldown = 3000L // 3 seconds between DIFFERENT objects
    private val repeatCooldown = 7000L // 7 seconds before repeating the SAME object
    private var lastSpokenObject = ""
    private var lastSpokenPosition = ""

    private val priorities = mapOf(
        "stairs" to Priority.HIGH,
        "obstacle" to Priority.HIGH,
        "person" to Priority.MEDIUM,
        "car" to Priority.MEDIUM,
        "laptop" to Priority.LOW,
        "mouse" to Priority.LOW,
        "keyboard" to Priority.LOW,
        "cell phone" to Priority.LOW,
        "bottle" to Priority.LOW,
        "cup" to Priority.LOW,
        "chair" to Priority.LOW,
        "table" to Priority.LOW,
        "door" to Priority.LOW
    )

    enum class Priority(val value: Int) {
        HIGH(3), MEDIUM(2), LOW(1), NONE(0)
    }

    fun processPhoneDetections(results: List<ObjectDetectorHelper.DetectionResult>) {
        if (results.isEmpty()) return

        // Filter for confidence > 40% for verbalizing to reduce "jumbling"
        val reliableDetections = results.filter { it.score > 0.40f }
        if (reliableDetections.isEmpty()) return

        // Find the highest priority object
        val bestDetection = reliableDetections.maxByOrNull { detection ->
            priorities[detection.label.lowercase()]?.value ?: Priority.NONE.value
        } ?: return

        val label = bestDetection.label.lowercase()
        val priority = priorities[label] ?: Priority.NONE

        // Determine position
        val center = bestDetection.boundingBox.centerX()
        val position = when {
            center < 0.35f -> "on your left"
            center > 0.65f -> "on your right"
            else -> "ahead"
        }

        val message = "${label.capitalize()} $position"
        trySpeak(message, label, position, priority)
    }

    fun processStickData(data: StickData) {
        val label = data.`object`.lowercase()
        val priority = priorities[label] ?: Priority.HIGH
        val message = "${label.capitalize()} ahead, ${data.distance}"
        trySpeak(message, label, "ahead", priority)
    }

    private fun trySpeak(message: String, label: String, position: String, priority: Priority) {
        val currentTime = SystemClock.uptimeMillis()
        val timeSinceLastSpeech = currentTime - lastSpeechTime
        
        val isSameObjectAndPos = (label == lastSpokenObject && position == lastSpokenPosition)
        
        // Priority logic:
        // HIGH priority (stairs/obstacles) can interrupt cooldown after 1.5s
        val canInterrupt = priority == Priority.HIGH && timeSinceLastSpeech > 1500L
        
        val cooldownToUse = if (isSameObjectAndPos) repeatCooldown else speechCooldown

        if (timeSinceLastSpeech >= cooldownToUse || canInterrupt) {
            onSpeakRequested(message)
            lastSpeechTime = currentTime
            lastSpokenObject = label
            lastSpokenPosition = position
        }
    }

    private fun String.capitalize(): String = this.replaceFirstChar { it.uppercase() }
}
