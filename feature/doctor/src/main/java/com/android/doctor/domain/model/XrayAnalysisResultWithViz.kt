package com.android.doctor.domain.model

import android.graphics.Bitmap


data class XrayAnalysisResultWithViz(
    val classification: String,
    val confidence: Float,
    val details: String,
    val allPredictions: Map<String, Float>,
    val inferenceTimeMs: Long,
    val confidenceLevel: String,
    val requiresReview: Boolean,
    val heatmapImage: Bitmap,      // Heatmap overlay
    val originalImage: Bitmap       // Original X-ray
)