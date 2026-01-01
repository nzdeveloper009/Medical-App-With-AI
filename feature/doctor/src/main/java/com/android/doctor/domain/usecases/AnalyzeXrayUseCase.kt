package com.android.doctor.domain.usecases

import android.graphics.Bitmap
import com.android.doctor.domain.ml.XrayAnalyzer
import com.android.doctor.domain.model.XrayAnalysisResult
import com.android.doctor.domain.model.XrayAnalysisResultWithViz

class AnalyzeXrayUseCase(
    private val xrayAnalyzer: XrayAnalyzer
) {
    suspend operator fun invoke(bitmap: Bitmap): Result<XrayAnalysisResult> {
        return try {
            val result = xrayAnalyzer.analyze(bitmap)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun invokeWithVisualization(bitmap: Bitmap): Result<XrayAnalysisResultWithViz> {
        return try {
            val result = xrayAnalyzer.analyzeWithVisualization(bitmap)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}