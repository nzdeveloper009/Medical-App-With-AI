// ============================================
// GRAD-CAM & INTEGRATED GRADIENTS IMPLEMENTATION
// ============================================

/*
FEATURES:
1. Grad-CAM heatmap overlay on X-ray
2. Integrated Gradients attribution map
3. Visual explanation of AI decision
4. Color-coded abnormality detection
5. Interactive visualization

VISUAL OUTPUT:
- Red areas = High abnormality focus
- Yellow areas = Medium focus
- Green areas = Low focus
- Blue areas = Normal regions
*/
package com.android.doctor.domain.ml

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.util.Log
import kotlin.math.max
import kotlin.math.min
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set

/**
 * Generate visualization heatmaps for AI explanations
 */
class HeatmapGenerator {

    companion object {
        private const val TAG = "HeatmapGenerator"

        /**
         * Generate Grad-CAM style heatmap overlay
         *
         * @param originalImage Original X-ray image
         * @param attentionMap 2D array of attention scores (0-1)
         * @param alpha Transparency of overlay (0-1)
         * @return Bitmap with heatmap overlay
         */
        fun generateGradCAM(
            originalImage: Bitmap,
            attentionMap: Array<FloatArray>,
            alpha: Float = 0.5f
        ): Bitmap {
            Log.d(TAG, "Generating Grad-CAM heatmap...")

            val width = originalImage.width
            val height = originalImage.height

            // Resize attention map to match image size
            val resizedMap = resizeAttentionMap(attentionMap, width, height)

            // Create heatmap bitmap
            val heatmap = createHeatmapBitmap(resizedMap, width, height)

            // Overlay on original image
            val result = overlayHeatmap(originalImage, heatmap, alpha)

            Log.d(TAG, "✓ Grad-CAM generated")
            return result
        }

        /**
         * Generate Integrated Gradients visualization
         */
        fun generateIntegratedGradients(
            originalImage: Bitmap,
            gradients: Array<Array<FloatArray>>,
            alpha: Float = 0.5f
        ): Bitmap {
            Log.d(TAG, "Generating Integrated Gradients visualization...")

            val width = originalImage.width
            val height = originalImage.height

            // Convert gradients to attention map
            val attentionMap = gradientsToAttentionMap(gradients)

            // Generate heatmap
            val heatmap = createHeatmapBitmap(attentionMap, width, height)

            // Overlay
            val result = overlayHeatmap(originalImage, heatmap, alpha)

            Log.d(TAG, "✓ Integrated Gradients generated")
            return result
        }

        /**
         * Create simple attention-based heatmap (fallback for TFLite)
         * This uses a grid-based approximation
         */
        fun generateSimpleAttentionMap(
            originalImage: Bitmap,
            gridSize: Int = 14
        ): Bitmap {
            Log.d(TAG, "Generating simple attention heatmap...")

            val width = originalImage.width
            val height = originalImage.height

            // Create grid-based attention map
            val attentionMap = createGridAttentionMap(originalImage, gridSize)

            // Create heatmap
            val heatmap = createHeatmapBitmap(attentionMap, width, height)

            // Overlay
            val result = overlayHeatmap(originalImage, heatmap, 0.4f)

            Log.d(TAG, "✓ Simple attention map generated")
            return result
        }

        /**
         * Resize attention map using bilinear interpolation
         */
        private fun resizeAttentionMap(
            map: Array<FloatArray>,
            targetWidth: Int,
            targetHeight: Int
        ): Array<FloatArray> {
            val sourceHeight = map.size
            val sourceWidth = map[0].size

            val result = Array(targetHeight) { FloatArray(targetWidth) }

            for (y in 0 until targetHeight) {
                for (x in 0 until targetWidth) {
                    val srcX = x * sourceWidth.toFloat() / targetWidth
                    val srcY = y * sourceHeight.toFloat() / targetHeight

                    result[y][x] = bilinearInterpolate(map, srcX, srcY)
                }
            }

            return result
        }

        /**
         * Bilinear interpolation
         */
        private fun bilinearInterpolate(
            map: Array<FloatArray>,
            x: Float,
            y: Float
        ): Float {
            val x1 = x.toInt().coerceIn(0, map[0].size - 2)
            val y1 = y.toInt().coerceIn(0, map.size - 2)
            val x2 = x1 + 1
            val y2 = y1 + 1

            val dx = x - x1
            val dy = y - y1

            val v1 = map[y1][x1] * (1 - dx) + map[y1][x2] * dx
            val v2 = map[y2][x1] * (1 - dx) + map[y2][x2] * dx

            return v1 * (1 - dy) + v2 * dy
        }

        /**
         * Create heatmap bitmap from attention map
         */
        private fun createHeatmapBitmap(
            attentionMap: Array<FloatArray>,
            width: Int,
            height: Int
        ): Bitmap {
            val bitmap = createBitmap(width, height)

            // Normalize attention values
            var maxVal = 0f
            var minVal = Float.MAX_VALUE

            attentionMap.forEach { row ->
                row.forEach { value ->
                    maxVal = max(maxVal, value)
                    minVal = min(minVal, value)
                }
            }

            val range = maxVal - minVal

            // Generate colored heatmap
            for (y in 0 until height) {
                for (x in 0 until width) {
                    val normalizedValue = if (range > 0) {
                        (attentionMap[y][x] - minVal) / range
                    } else {
                        0.5f
                    }

                    val color = getHeatmapColor(normalizedValue)
                    bitmap[x, y] = color
                }
            }

            return bitmap
        }

        /**
         * Get color for heatmap value (0-1)
         * Red (high) -> Yellow -> Green -> Blue (low)
         */
        private fun getHeatmapColor(value: Float): Int {
            return when {
                value > 0.75f -> {
                    // Red (high attention)
                    val intensity = ((value - 0.75f) * 4 * 255).toInt()
                    Color.argb(200, 255, 255 - intensity, 0)
                }
                value > 0.5f -> {
                    // Yellow
                    val intensity = ((value - 0.5f) * 4 * 255).toInt()
                    Color.argb(180, 255, 255, 255 - intensity)
                }
                value > 0.25f -> {
                    // Green
                    val intensity = ((value - 0.25f) * 4 * 255).toInt()
                    Color.argb(160, 255 - intensity, 255, 0)
                }
                else -> {
                    // Blue (low attention)
                    val intensity = (value * 4 * 255).toInt()
                    Color.argb(140, 0, intensity, 255)
                }
            }
        }

        /**
         * Overlay heatmap on original image
         */
        private fun overlayHeatmap(
            original: Bitmap,
            heatmap: Bitmap,
            alpha: Float
        ): Bitmap {
            val result = original.copy(Bitmap.Config.ARGB_8888, true)
            val canvas = Canvas(result)

            val paint = Paint().apply {
                this.alpha = (alpha * 255).toInt()
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_OVER)
            }

            canvas.drawBitmap(heatmap, 0f, 0f, paint)

            return result
        }

        /**
         * Create grid-based attention map from image brightness
         * This is a fallback when actual gradients aren't available
         */
        private fun createGridAttentionMap(
            image: Bitmap,
            gridSize: Int
        ): Array<FloatArray> {
            val width = image.width
            val height = image.height
            val cellWidth = width / gridSize
            val cellHeight = height / gridSize

            val attentionMap = Array(height) { FloatArray(width) }

            // Calculate attention based on brightness variance
            for (gridY in 0 until gridSize) {
                for (gridX in 0 until gridSize) {
                    val startX = gridX * cellWidth
                    val startY = gridY * cellHeight
                    val endX = min(startX + cellWidth, width)
                    val endY = min(startY + cellHeight, height)

                    var sum = 0f
                    var count = 0
                    var variance = 0f

                    // Calculate mean brightness
                    for (y in startY until endY) {
                        for (x in startX until endX) {
                            val pixel = image.getPixel(x, y)
                            val brightness = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3f
                            sum += brightness
                            count++
                        }
                    }

                    val mean = sum / count

                    // Calculate variance (higher variance = more attention)
                    for (y in startY until endY) {
                        for (x in startX until endX) {
                            val pixel = image.getPixel(x, y)
                            val brightness = (Color.red(pixel) + Color.green(pixel) + Color.blue(pixel)) / 3f
                            variance += (brightness - mean) * (brightness - mean)
                        }
                    }

                    val attention = (variance / count) / 255f

                    // Fill grid cell
                    for (y in startY until endY) {
                        for (x in startX until endX) {
                            attentionMap[y][x] = attention
                        }
                    }
                }
            }

            return attentionMap
        }

        /**
         * Convert gradients to attention map
         */
        private fun gradientsToAttentionMap(
            gradients: Array<Array<FloatArray>>
        ): Array<FloatArray> {
            val height = gradients.size
            val width = gradients[0].size

            val attentionMap = Array(height) { FloatArray(width) }

            for (y in 0 until height) {
                for (x in 0 until width) {
                    // L2 norm of gradients across RGB channels
                    val r = gradients[y][x][0]
                    val g = gradients[y][x][1]
                    val b = gradients[y][x][2]

                    attentionMap[y][x] = kotlin.math.sqrt(r * r + g * g + b * b)
                }
            }

            return attentionMap
        }
    }
}