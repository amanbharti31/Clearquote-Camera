package com.camera.cleaarquote.detection

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import com.google.mediapipe.tasks.vision.objectdetector.ObjectDetectorResult
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

object DetectionOverlayRenderer {

    fun renderAnnotatedCopy(original: Bitmap, result: ObjectDetectorResult): Bitmap {
        val output = original.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(output)
        val stroke = max(3f, original.width * 0.0035f)
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = stroke
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = max(22f, original.width * 0.018f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }
        val bounds = Rect()

        for (detection in result.detections()) {
            val rect = detection.boundingBox()
            val category = detection.categories().maxByOrNull { it.score() } ?: continue
            val label = category.categoryName().orEmpty().ifBlank { "object" }
            val confidence = category.score()
            val color = colorForLabel(label)
            boxPaint.color = color
            labelBg.color = Color.argb(200, Color.red(color), Color.green(color), Color.blue(color))

            val clamped = clampRect(rect, output.width, output.height)
            canvas.drawRoundRect(clamped, 6f, 6f, boxPaint)

            val text = "${prettifyLabel(label)} ${formatConfidence(confidence)}"
            textPaint.getTextBounds(text, 0, text.length, bounds)
            val pad = stroke * 1.2f
            val labelTop = (clamped.top - bounds.height() - pad * 2).coerceAtLeast(0f)
            val labelRect = RectF(
                clamped.left,
                labelTop,
                clamped.left + bounds.width() + pad * 2,
                labelTop + bounds.height() + pad * 2,
            )
            canvas.drawRoundRect(labelRect, 4f, 4f, labelBg)
            canvas.drawText(
                text,
                labelRect.left + pad,
                labelRect.bottom - pad,
                textPaint,
            )
        }
        return output
    }

    private fun prettifyLabel(raw: String): String {
        val t = raw.trim()
        if (t.isEmpty()) return "Object"
        return t.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.uppercaseChar() else ch }
    }

    private fun formatConfidence(score: Float): String {
        val pct = (score * 100f).roundToInt().coerceIn(0, 100)
        return "$pct%"
    }

    private fun clampRect(rect: RectF, imageWidth: Int, imageHeight: Int): RectF {
        val r = RectF(rect)
        r.left = r.left.coerceIn(0f, imageWidth.toFloat())
        r.right = r.right.coerceIn(0f, imageWidth.toFloat())
        r.top = r.top.coerceIn(0f, imageHeight.toFloat())
        r.bottom = r.bottom.coerceIn(0f, imageHeight.toFloat())
        return r
    }

    private fun colorForLabel(label: String): Int {
        val hue = abs(label.hashCode() % 360).toFloat()
        val hsv = floatArrayOf(hue, 0.72f, 0.95f)
        return Color.HSVToColor(hsv)
    }
}
