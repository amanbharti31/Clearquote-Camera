package com.camera.cleaarquote.imaging

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlin.math.max
import kotlin.math.roundToInt

object BitmapLoader {

    fun loadAndPrepare(context: Context, uri: Uri, maxSide: Int = 1280): Bitmap {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val sample = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxSide)
        val decoded = resolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(
                stream,
                null,
                BitmapFactory.Options().apply { inSampleSize = sample },
            )
        } ?: error("Unable to open image")
        val rotation = readExifRotationDegrees(resolver, uri)
        return orientBitmap(decoded, rotation)
    }

    private fun computeInSampleSize(width: Int, height: Int, maxSide: Int): Int {
        if (width <= 0 || height <= 0) return 1
        var longest = max(width, height)
        var sample = 1
        while (longest / sample > maxSide) {
            sample *= 2
        }
        return sample
    }

    private fun readExifRotationDegrees(resolver: android.content.ContentResolver, uri: Uri): Int {
        return resolver.openFileDescriptor(uri, "r")?.use { pfd ->
            ExifInterface(pfd.fileDescriptor).rotationDegrees
        } ?: 0
    }

    private fun orientBitmap(bitmap: Bitmap, rotationDegrees: Int): Bitmap {
        if (rotationDegrees == 0) return bitmap.toArgb8888()
        val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated != bitmap) {
            bitmap.recycle()
        }
        return rotated.toArgb8888()
    }

    private fun Bitmap.toArgb8888(): Bitmap {
        if (config == Bitmap.Config.ARGB_8888) return this
        val copy = copy(Bitmap.Config.ARGB_8888, false)
        recycle()
        return copy
    }

    fun downscaleForThumbnail(source: Bitmap, maxSide: Int = 480): Bitmap {
        val w = source.width
        val h = source.height
        val longest = max(w, h)
        if (longest <= maxSide) {
            return source.copy(Bitmap.Config.ARGB_8888, false)
        }
        val scale = maxSide.toFloat() / longest
        val tw = (w * scale).roundToInt().coerceAtLeast(1)
        val th = (h * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, tw, th, true)
    }
}
