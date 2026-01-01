/*
MODEL DETAILS FROM TRAINING:
- Dataset: MURA v1.1 (Musculoskeletal Radiographs)
- Architecture: DenseNet121
- Task: Binary Classification (Normal / Abnormal)
- Best Validation AUC: 0.7508 (75.08%)
- Best Validation Loss: 0.6960
- Input: 224x224 RGB images (typical for DenseNet121)
- Output: 2 classes (Normal, Abnormal)
*/

package com.android.doctor.domain.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.android.doctor.domain.model.XrayAnalysisResult
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import kotlin.math.exp
import androidx.core.graphics.scale
import com.android.doctor.domain.model.XrayAnalysisResultWithViz

/**
 * MURA X-Ray Analyzer using DenseNet121
 *
 * Model: model_densenet121_best.tflite
 * Task: Binary classification - Normal vs Abnormal
 * Architecture: DenseNet121
 * Input: 224x224 RGB
 * Output: 1 value (sigmoid probability for Abnormal class)
 */
class XrayAnalyzer(private val context: Context) {

    private var interpreter: Interpreter? = null

    // DenseNet121 standard input size
    private val inputSize = 224
    private val pixelSize = 3 // RGB

    // MURA model predicts binary classification
    private val labels = listOf(
        "Normal",      // Class 0: No abnormality detected
        "Abnormal"     // Class 1: Abnormality detected
    )

    companion object {
        private const val TAG = "XrayAnalyzer"
        private const val MODEL_FILENAME = "model_densenet121_best.tflite"

        // Confidence thresholds
        private const val HIGH_CONFIDENCE = 0.80f  // 80%+
        private const val MEDIUM_CONFIDENCE = 0.60f // 60-80%
        private const val LOW_CONFIDENCE = 0.50f    // 50-60%
    }

    init {
        loadModel()
    }

    /**
     * Load TFLite model from assets
     */
    private fun loadModel() {
        try {
            Log.d(TAG, "Loading MURA DenseNet121 model...")
            val modelBuffer = loadModelFile()

            val options = Interpreter.Options().apply {
                setNumThreads(4) // Optimize for performance
            }

            interpreter = Interpreter(modelBuffer, options)
            logModelInfo()

            Log.d(TAG, "✓ Model loaded successfully")
            Log.d(TAG, "  Model: MURA DenseNet121")
            Log.d(TAG, "  Task: Binary Classification")
            Log.d(TAG, "  Classes: Normal / Abnormal")

        } catch (e: Exception) {
            Log.e(TAG, "✗ Error loading model", e)
        }
    }

    private fun loadModelFile(): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(MODEL_FILENAME)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun logModelInfo() {
        interpreter?.let {
            val inputTensor = it.getInputTensor(0)
            val outputTensor = it.getOutputTensor(0)

            Log.d(TAG, "Model Configuration:")
            Log.d(TAG, "  Input: ${inputTensor.shape().contentToString()}")
            Log.d(TAG, "  Output: ${outputTensor.shape().contentToString()}")
            Log.d(TAG, "  Output Type: Sigmoid (0-1 for Abnormal probability)")
        }
    }

    /**
     * Analyze musculoskeletal X-ray image
     *
     * @param bitmap X-ray image (any size, will be resized)
     * @return Analysis result with confidence and recommendations
     */
    suspend fun analyze(bitmap: Bitmap): XrayAnalysisResult {
        return try {
            val startTime = System.currentTimeMillis()
            Log.d(TAG, "Starting MURA analysis...")

            // Preprocess
            val resizedBitmap = bitmap.scale(inputSize, inputSize)
            val inputBuffer = preprocessImage(resizedBitmap)

            // Inference - Model outputs [1, 1] shape (single sigmoid value)
            val outputBuffer = Array(1) { FloatArray(1) }  // ← FIXED: Changed from [2] to [1]
            interpreter?.run(inputBuffer, outputBuffer)

            val inferenceTime = System.currentTimeMillis() - startTime

            // Process results
            val abnormalProbability = outputBuffer[0][0]  // ← FIXED: Get single value
            val result = processResults(abnormalProbability, inferenceTime)

            Log.d(TAG, "✓ Analysis complete")
            Log.d(TAG, "  Result: ${result.classification}")
            Log.d(TAG, "  Confidence: ${"%.2f".format(result.confidence)}%")
            Log.d(TAG, "  Time: ${inferenceTime}ms")

            result

        } catch (e: Exception) {
            Log.e(TAG, "✗ Analysis failed", e)
            createErrorResult(e.message ?: "Unknown error")
        }
    }

    /**
     * Analyze X-ray with visualization
     *
     * @param bitmap Input X-ray image
     * @return Analysis result with heatmap visualization
     */
    suspend fun analyzeWithVisualization(bitmap: Bitmap): XrayAnalysisResultWithViz {
        val startTime = System.currentTimeMillis()

        try {
            Log.d(TAG, "Starting analysis with visualization...")

            // 1. Run standard analysis
            val resizedBitmap = bitmap.scale(inputSize, inputSize)
            val inputBuffer = preprocessImage(resizedBitmap)

            val outputBuffer = Array(1) { FloatArray(1) }
            interpreter?.run(inputBuffer, outputBuffer)

            val abnormalProbability = outputBuffer[0][0]

            // 2. Generate visualization
            val heatmapBitmap = HeatmapGenerator.generateSimpleAttentionMap(
                bitmap,
                gridSize = 14  // 14x14 grid for attention
            )

            // 3. Create result
            val inferenceTime = System.currentTimeMillis() - startTime
            val normalProbability = 1.0f - abnormalProbability

            val isAbnormal = abnormalProbability > 0.5f
            val classification = if (isAbnormal) "Abnormal" else "Normal"
            val confidence = if (isAbnormal) {
                abnormalProbability * 100
            } else {
                normalProbability * 100
            }

            val allPredictions = mapOf(
                "Normal" to (normalProbability * 100),
                "Abnormal" to (abnormalProbability * 100)
            )

            val confidenceLevel = when {
                confidence >= 80 -> "High"
                confidence >= 60 -> "Medium"
                else -> "Low"
            }

            val details = buildDetailedReportWithViz(
                classification, confidence, confidenceLevel,
                normalProbability * 100, abnormalProbability * 100,
                inferenceTime
            )

            Log.d(TAG, "✓ Analysis with visualization complete")

            return XrayAnalysisResultWithViz(
                classification = classification,
                confidence = confidence,
                details = details,
                allPredictions = allPredictions,
                inferenceTimeMs = inferenceTime,
                confidenceLevel = confidenceLevel,
                requiresReview = confidence < 60,
                heatmapImage = heatmapBitmap,
                originalImage = bitmap
            )

        } catch (e: Exception) {
            Log.e(TAG, "✗ Analysis with visualization failed", e)

            return XrayAnalysisResultWithViz(
                classification = "Error",
                confidence = 0f,
                details = "Analysis failed: ${e.message}",
                allPredictions = emptyMap(),
                inferenceTimeMs = 0,
                confidenceLevel = "N/A",
                requiresReview = true,
                heatmapImage = bitmap,
                originalImage = bitmap
            )
        }
    }

    private fun buildDetailedReportWithViz(
        classification: String,
        confidence: Float,
        confidenceLevel: String,
        normalProb: Float,
        abnormalProb: Float,
        inferenceTimeMs: Long
    ): String = buildString {
        appendLine("═══════════════════════════════════")
        appendLine("   AI-POWERED X-RAY ANALYSIS")
        appendLine("═══════════════════════════════════")
        appendLine()

        appendLine("🔍 CLASSIFICATION")
        appendLine("   Result: $classification")
        appendLine("   Confidence: ${"%.2f".format(confidence)}%")
        appendLine("   Level: $confidenceLevel")
        appendLine()

        appendLine("📊 PROBABILITIES")
        appendLine("   ✓ Normal:    ${"%.2f".format(normalProb)}%")
        appendLine("   ⚠ Abnormal:  ${"%.2f".format(abnormalProb)}%")
        appendLine()

        appendLine("🎨 VISUALIZATION")
        appendLine("   Heat map colors indicate areas of interest:")
        appendLine("   🔴 Red:    High attention (suspicious)")
        appendLine("   🟡 Yellow: Medium attention")
        appendLine("   🟢 Green:  Low attention")
        appendLine("   🔵 Blue:   Normal regions")
        appendLine()

        appendLine("⚙️ TECHNICAL")
        appendLine("   Model: DenseNet121")
        appendLine("   Dataset: MURA v1.1")
        appendLine("   Time: ${inferenceTimeMs}ms")
        appendLine()

        appendLine("💡 INTERPRETATION")
        when {
            classification == "Abnormal" && confidence >= 80 -> {
                appendLine("   ⚠ High confidence abnormality detected")
                appendLine("   → Red areas show suspicious regions")
                appendLine("   → Requires immediate review")
            }
            classification == "Abnormal" && confidence >= 60 -> {
                appendLine("   ⚠ Possible abnormality detected")
                appendLine("   → Review highlighted areas")
                appendLine("   → Clinical correlation recommended")
            }
            classification == "Normal" && confidence >= 80 -> {
                appendLine("   ✓ No significant abnormalities")
                appendLine("   → Uniform heat distribution expected")
                appendLine("   → Routine follow-up")
            }
            else -> {
                appendLine("   ⚠ Borderline result")
                appendLine("   → Manual review required")
            }
        }
        appendLine()

        appendLine("═══════════════════════════════════")
        appendLine("⚠️ AI-Assisted Analysis")
        appendLine("Final diagnosis by qualified physician")
        appendLine("═══════════════════════════════════")
    }



    /**
     * Preprocess image for DenseNet121
     * Standard ImageNet normalization
     */
    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val inputBuffer = ByteBuffer.allocateDirect(
            4 * inputSize * inputSize * pixelSize
        )
        inputBuffer.order(ByteOrder.nativeOrder())

        val intValues = IntArray(inputSize * inputSize)
        bitmap.getPixels(intValues, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)

        // ImageNet normalization (standard for DenseNet)
        val mean = floatArrayOf(0.485f, 0.456f, 0.406f)
        val std = floatArrayOf(0.229f, 0.224f, 0.225f)

        var pixel = 0
        for (i in 0 until inputSize) {
            for (j in 0 until inputSize) {
                val pixelValue = intValues[pixel++]

                // Extract and normalize RGB
                val r = (pixelValue shr 16 and 0xFF) / 255.0f
                val g = (pixelValue shr 8 and 0xFF) / 255.0f
                val b = (pixelValue and 0xFF) / 255.0f

                // Apply ImageNet normalization
                inputBuffer.putFloat((r - mean[0]) / std[0])
                inputBuffer.putFloat((g - mean[1]) / std[1])
                inputBuffer.putFloat((b - mean[2]) / std[2])
            }
        }

        return inputBuffer
    }

    /**
     * Process model prediction into readable results
     *
     * @param abnormalProbability Single sigmoid output (0-1) representing probability of Abnormal
     */
    private fun processResults(
        abnormalProbability: Float,
        inferenceTimeMs: Long
    ): XrayAnalysisResult {

        // Calculate both probabilities
        // Model outputs: probability of Abnormal (sigmoid output)
        // Normal probability = 1 - Abnormal probability
        val normalProbability = 1.0f - abnormalProbability

        // Determine classification
        val isAbnormal = abnormalProbability > 0.5f
        val classification = if (isAbnormal) "Abnormal" else "Normal"
        val confidence = if (isAbnormal) {
            abnormalProbability * 100
        } else {
            normalProbability * 100
        }

        // Create predictions map
        val allPredictions = mapOf(
            "Normal" to (normalProbability * 100),
            "Abnormal" to (abnormalProbability * 100)
        )

        // Determine confidence level
        val confidenceLevel = when {
            confidence >= HIGH_CONFIDENCE * 100 -> "High"
            confidence >= MEDIUM_CONFIDENCE * 100 -> "Medium"
            confidence >= LOW_CONFIDENCE * 100 -> "Low"
            else -> "Very Low"
        }

        // Build detailed report
        val details = buildDetailedReport(
            classification = classification,
            confidence = confidence,
            confidenceLevel = confidenceLevel,
            normalProb = normalProbability * 100,
            abnormalProb = abnormalProbability * 100,
            inferenceTimeMs = inferenceTimeMs
        )

        return XrayAnalysisResult(
            classification = classification,
            confidence = confidence,
            details = details,
            allPredictions = allPredictions,
            inferenceTimeMs = inferenceTimeMs,
            confidenceLevel = confidenceLevel,
            requiresReview = confidence < MEDIUM_CONFIDENCE * 100
        )
    }

    /**
     * Build detailed analysis report
     */
    private fun buildDetailedReport(
        classification: String,
        confidence: Float,
        confidenceLevel: String,
        normalProb: Float,
        abnormalProb: Float,
        inferenceTimeMs: Long
    ): String = buildString {
        appendLine("═══════════════════════════════════")
        appendLine("   MURA X-RAY ANALYSIS REPORT")
        appendLine("═══════════════════════════════════")
        appendLine()

        appendLine("📊 CLASSIFICATION RESULT")
        appendLine("   Status: $classification")
        appendLine("   Confidence: ${"%.2f".format(confidence)}%")
        appendLine("   Confidence Level: $confidenceLevel")
        appendLine()

        appendLine("📈 DETAILED PROBABILITIES")
        appendLine("   Normal:      ${"%.2f".format(normalProb)}%")
        appendLine("   Abnormal:    ${"%.2f".format(abnormalProb)}%")
        appendLine()

        appendLine("⚙️ TECHNICAL DETAILS")
        appendLine("   Model: DenseNet121")
        appendLine("   Dataset: MURA v1.1")
        appendLine("   Inference Time: ${inferenceTimeMs}ms")
        appendLine("   Input Size: 224×224")
        appendLine()

        appendLine("💡 INTERPRETATION")
        when {
            classification == "Normal" && confidence >= 80 -> {
                appendLine("   ✓ No significant abnormalities detected")
                appendLine("   ✓ High confidence in normal finding")
                appendLine("   → Routine follow-up recommended")
            }
            classification == "Normal" && confidence >= 60 -> {
                appendLine("   ✓ Likely normal X-ray")
                appendLine("   ⚠ Moderate confidence")
                appendLine("   → Consider clinical correlation")
            }
            classification == "Abnormal" && confidence >= 80 -> {
                appendLine("   ⚠ Abnormality detected with high confidence")
                appendLine("   ⚠ Possible musculoskeletal pathology")
                appendLine("   → Immediate physician review recommended")
            }
            classification == "Abnormal" && confidence >= 60 -> {
                appendLine("   ⚠ Possible abnormality detected")
                appendLine("   ⚠ Moderate confidence level")
                appendLine("   → Physician review strongly recommended")
            }
            else -> {
                appendLine("   ⚠ Low confidence prediction")
                appendLine("   ⚠ Borderline findings")
                appendLine("   → Manual review required")
                appendLine("   → Consider repeat imaging if needed")
            }
        }
        appendLine()

        appendLine("⚕️ CLINICAL RECOMMENDATION")
        appendLine(getRecommendation(classification, confidence))
        appendLine()

        appendLine("═══════════════════════════════════")
        appendLine("⚠️ NOTE: This is AI-assisted analysis.")
        appendLine("Final diagnosis must be made by a")
        appendLine("qualified healthcare professional.")
        appendLine("═══════════════════════════════════")
    }

    /**
     * Get clinical recommendation based on results
     */
    private fun getRecommendation(classification: String, confidence: Float): String {
        return when {
            classification == "Normal" && confidence >= 80 -> {
                "No immediate action required. Regular follow-up as clinically indicated."
            }
            classification == "Normal" && confidence >= 60 -> {
                "Likely normal, but correlate with clinical findings. Consider repeat imaging if symptoms persist."
            }
            classification == "Abnormal" && confidence >= 80 -> {
                "High probability of musculoskeletal abnormality. Recommend immediate physician review and appropriate imaging follow-up."
            }
            classification == "Abnormal" && confidence >= 60 -> {
                "Possible abnormality detected. Physician review recommended. May require additional imaging or clinical correlation."
            }
            else -> {
                "Indeterminate findings. Manual review required. Consider clinical context and patient symptoms before final diagnosis."
            }
        }
    }

    /**
     * Create error result
     */
    private fun createErrorResult(errorMessage: String): XrayAnalysisResult {
        return XrayAnalysisResult(
            classification = "Error",
            confidence = 0f,
            details = "Analysis Error\n\n$errorMessage\n\nPlease try again or contact support.",
            allPredictions = emptyMap(),
            inferenceTimeMs = 0,
            confidenceLevel = "N/A",
            requiresReview = true
        )
    }

    /**
     * Release resources
     */
    fun close() {
        interpreter?.close()
        interpreter = null
        Log.d(TAG, "✓ Model resources released")
    }
}