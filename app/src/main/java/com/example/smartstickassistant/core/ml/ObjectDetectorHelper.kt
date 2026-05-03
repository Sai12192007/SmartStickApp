package com.example.smartstickassistant.core.ml

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import android.util.Log
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.framework.image.MPImage
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetectorResult

class ObjectDetectorHelper(
    val context: Context,
    var threshold: Float = 0.25f,
    var maxResults: Int = 3,
    val detectorListener: DetectorListener?
) {

    private var objectDetector: ObjectDetector? = null

    init {
        setupObjectDetector()
    }

    fun setupObjectDetector() {
        val baseOptionsBuilder = BaseOptions.builder()
            .setDelegate(Delegate.CPU)
            .setModelAssetPath("efficientdet_lite0.tflite")

        val optionsBuilder = ObjectDetector.ObjectDetectorOptions.builder()
            .setBaseOptions(baseOptionsBuilder.build())
            .setScoreThreshold(0.35f) // Slightly higher for better accuracy (less noise)
            .setMaxResults(maxResults)
            .setRunningMode(com.google.mediapipe.tasks.vision.core.RunningMode.LIVE_STREAM)
            .setResultListener(this::returnLivestreamResult)
            .setErrorListener(this::returnLivestreamError)

        try {
            objectDetector = ObjectDetector.createFromOptions(context, optionsBuilder.build())
        } catch (e: IllegalStateException) {
            detectorListener?.onError("Object detector failed to initialize. See error logs for details")
            Log.e("Test", "TFLite failed to load model with error: " + e.message)
        }
    }

    fun detectLivestreamFrame(bitmap: Bitmap, rotation: Int) {
        val frameTime = SystemClock.uptimeMillis()
        val mpImage = BitmapImageBuilder(bitmap).build()

        val imageProcessingOptions = com.google.mediapipe.tasks.vision.core.ImageProcessingOptions.builder()
            .setRotationDegrees(rotation)
            .build()

        objectDetector?.detectAsync(mpImage, imageProcessingOptions, frameTime)
    }

    private fun returnLivestreamResult(
        result: ObjectDetectorResult,
        input: MPImage
    ) {
        val finishTimeMs = SystemClock.uptimeMillis()
        val inferenceTime = finishTimeMs - result.timestampMs()

        val imgWidth = input.width.toFloat()
        val imgHeight = input.height.toFloat()

        detectorListener?.onResults(
            result.detections().map { detection ->
                val box = detection.boundingBox()
                
                val normalizedBox = android.graphics.RectF(
                    box.left / imgWidth,
                    box.top / imgHeight,
                    box.right / imgWidth,
                    box.bottom / imgHeight
                )
                
                Log.d("ObjectDetector", "Label: ${detection.categories().first().categoryName()}, NormalizedCenterX: ${normalizedBox.centerX()}")

                DetectionResult(
                    label = detection.categories().first().categoryName(),
                    score = detection.categories().first().score(),
                    boundingBox = normalizedBox
                )
            },
            inferenceTime
        )
    }

    private fun returnLivestreamError(error: RuntimeException) {
        detectorListener?.onError(error.message ?: "An unknown error occurred")
    }

    fun clearObjectDetector() {
        objectDetector?.close()
        objectDetector = null
    }

    interface DetectorListener {
        fun onError(error: String)
        fun onResults(
            results: List<DetectionResult>,
            inferenceTime: Long
        )
    }

    data class DetectionResult(
        val label: String,
        val score: Float,
        val boundingBox: android.graphics.RectF
    )
}
