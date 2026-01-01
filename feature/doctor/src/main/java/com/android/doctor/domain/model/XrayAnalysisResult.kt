package com.android.doctor.domain.model

/**
 * Analysis result data class
 */
data class XrayAnalysisResult(
    val classification: String,           // "Normal" or "Abnormal"
    val confidence: Float,                 // 0-100%
    val details: String,                   // Full report text
    val allPredictions: Map<String, Float>, // All class probabilities
    val inferenceTimeMs: Long,             // Processing time
    val confidenceLevel: String,           // "High", "Medium", "Low"
    val requiresReview: Boolean            // Flag for manual review
)