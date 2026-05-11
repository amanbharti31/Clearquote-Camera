package com.camera.cleaarquote.detection

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetector
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetectorResult

class MediaPipeObjectDetector(context: Context) : AutoCloseable {

    private val applicationContext = context.applicationContext
    private val detector: ObjectDetector

    init {
        val options = ObjectDetector.ObjectDetectorOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath(MODEL_ASSET)
                    .build(),
            )
            .setRunningMode(RunningMode.IMAGE)
            .setScoreThreshold(SCORE_THRESHOLD)
            .setMaxResults(MAX_RESULTS)
            .build()
        detector = ObjectDetector.createFromOptions(applicationContext, options)
    }

    fun detect(bitmap: Bitmap): ObjectDetectorResult {
        val image = BitmapImageBuilder(bitmap).build()
        return detector.detect(image)
    }

    override fun close() {
        detector.close()
    }

    companion object {
        private const val MODEL_ASSET = "efficientdet-lite0.tflite"
        private const val SCORE_THRESHOLD = 0.2f
        private const val MAX_RESULTS = 50
    }
}
