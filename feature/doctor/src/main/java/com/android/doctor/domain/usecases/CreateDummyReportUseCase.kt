package com.android.doctor.domain.usecases

import android.net.Uri
import com.android.shared.data.model.Report
import kotlinx.coroutines.delay

/*
class CreateDummyReportUseCase {
    suspend operator fun invoke(
        patientId: String,
        patientName: String,
        doctorId: String,
        doctorName: String,
        imageUri: Uri,
        doctorSummary: String
    ): Result<Report> {
        return try {
            // Simulate network delay
            delay(2000)

            // Create dummy report with mock AI analysis
            val report = Report(
                id = "report_${System.currentTimeMillis()}",
                patientId = patientId,
                patientName = patientName,
                doctorId = doctorId,
                doctorName = doctorName,
                xrayImageUrl = imageUri.toString(), // Use local URI for now
                aiResult = """
                    Classification: Normal
                    Confidence: 94.2%
                    
                    Analysis Details (Mock):
                    - Image successfully processed
                    - No immediate concerns detected
                    - Recommended for doctor review
                    - This is a simulated AI result
                """.trimIndent(),
                aiConfidence = 94.2f,
                aiClassification = "Normal",
                doctorSummary = doctorSummary,
                uploadedAt = System.currentTimeMillis()
            )

            Result.success(report)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}*/
