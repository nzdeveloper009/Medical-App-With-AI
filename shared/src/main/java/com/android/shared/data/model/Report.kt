package com.android.shared.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Report(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",

    // Images stored as Base64
    val xrayImageBase64: String = "",      // Original X-ray
    val heatmapImageBase64: String = "",   // AI heatmap overlay

    // AI Results
    val aiClassification: String = "",      // "Normal" or "Abnormal"
    val aiConfidence: Float = 0f,           // 0-100
    val aiDetails: String = "",             // Full AI analysis text

    // Doctor's Input
    val doctorSummary: String = "",

    // Metadata
    val uploadedAt: Long = System.currentTimeMillis()
) : Parcelable