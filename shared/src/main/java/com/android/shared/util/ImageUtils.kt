package com.android.shared.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

object ImageUtils {

    /**
     * Convert Bitmap to Base64 string
     * @param bitmap Image to convert
     * @param quality Compression quality (0-100)
     * @return Base64 encoded string
     */
    fun bitmapToBase64(bitmap: Bitmap, quality: Int = 70): String {
        val byteArrayOutputStream = ByteArrayOutputStream()

        // Compress to JPEG
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteArrayOutputStream)

        val byteArray = byteArrayOutputStream.toByteArray()

        // Encode to Base64
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    /**
     * Convert Base64 string to Bitmap
     * @param base64String Base64 encoded image
     * @return Decoded Bitmap
     */
    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Compress and resize bitmap to reduce size
     * @param bitmap Original bitmap
     * @param maxWidth Maximum width
     * @param maxHeight Maximum height
     * @return Compressed bitmap
     */
    fun compressBitmap(
        bitmap: Bitmap,
        maxWidth: Int = 800,
        maxHeight: Int = 800
    ): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        // Calculate scale
        val scale = minOf(
            maxWidth.toFloat() / width,
            maxHeight.toFloat() / height,
            1.0f
        )

        if (scale >= 1.0f) return bitmap

        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Get image size in KB
     */
    fun getImageSizeKB(base64String: String): Int {
        return base64String.length / 1024
    }
}
