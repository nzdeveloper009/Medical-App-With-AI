package com.android.doctor.testing

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.android.doctor.domain.ml.XrayAnalyzer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object TestMuraModel {

    private const val TAG = "TestMuraModel"

    fun testModel(context: Context) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                Log.d(TAG, "Starting MURA model test...")

                val analyzer = XrayAnalyzer(context)

                // Create test image (random for testing)
                val testBitmap = Bitmap.createBitmap(224, 224, Bitmap.Config.ARGB_8888)

                withContext(Dispatchers.IO) {
                    val result = analyzer.analyze(testBitmap)

                    Log.d(TAG, "═══════════════════════════════════")
                    Log.d(TAG, "TEST RESULTS:")
                    Log.d(TAG, "Classification: ${result.classification}")
                    Log.d(TAG, "Confidence: ${result.confidence}%")
                    Log.d(TAG, "Confidence Level: ${result.confidenceLevel}")
                    Log.d(TAG, "Requires Review: ${result.requiresReview}")
                    Log.d(TAG, "Inference Time: ${result.inferenceTimeMs}ms")
                    Log.d(TAG, "═══════════════════════════════════")
                    Log.d(TAG, "\nFull Report:")
                    Log.d(TAG, result.details)
                    Log.d(TAG, "═══════════════════════════════════")
                }

                analyzer.close()
                Log.d(TAG, "✓ Test completed successfully")

            } catch (e: Exception) {
                Log.e(TAG, "✗ Test failed", e)
            }
        }
    }
}
