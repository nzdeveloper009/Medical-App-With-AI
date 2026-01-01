package com.android.doctor.domain.usecases

import android.net.Uri
import android.util.Log
import com.android.doctor.domain.model.XrayAnalysisResult
import com.android.doctor.domain.model.XrayAnalysisResultWithViz
import com.android.shared.data.model.Report
import com.android.shared.domain.repository.ReportRepository
import com.android.shared.util.ImageUtils

class UploadReportUseCase(
    private val reportRepository: ReportRepository
) {

    companion object {
        private const val TAG = "UploadReportUseCase"
    }

    suspend operator fun invoke(
        patientId: String,
        patientName: String,
        doctorId: String,
        doctorName: String,
        analysisResult: XrayAnalysisResultWithViz,
        doctorSummary: String
    ): Result<String> {

        return try {
            Log.d(TAG, "Starting report upload...")

            // 1. Compress images
            val compressedXray = ImageUtils.compressBitmap(
                analysisResult.originalImage,
                maxWidth = 800,
                maxHeight = 800
            )

            val compressedHeatmap = ImageUtils.compressBitmap(
                analysisResult.heatmapImage,
                maxWidth = 800,
                maxHeight = 800
            )

            // 2. Convert to Base64
            Log.d(TAG, "Converting images to Base64...")
            val xrayBase64 = ImageUtils.bitmapToBase64(compressedXray, quality = 70)
            val heatmapBase64 = ImageUtils.bitmapToBase64(compressedHeatmap, quality = 70)

            // Log sizes
            val xraySize = ImageUtils.getImageSizeKB(xrayBase64)
            val heatmapSize = ImageUtils.getImageSizeKB(heatmapBase64)
            Log.d(TAG, "X-ray size: ${xraySize}KB")
            Log.d(TAG, "Heatmap size: ${heatmapSize}KB")

            // 3. Create report
            val reportId = System.currentTimeMillis().toString()

            val report = Report(
                id = reportId,
                patientId = patientId,
                patientName = patientName,
                doctorId = doctorId,
                doctorName = doctorName,
                xrayImageBase64 = xrayBase64,
                heatmapImageBase64 = heatmapBase64,
                aiClassification = analysisResult.classification,
                aiConfidence = analysisResult.confidence,
                aiDetails = analysisResult.details,
                doctorSummary = doctorSummary,
                uploadedAt = System.currentTimeMillis()
            )

            // 4. Upload to database
            Log.d(TAG, "Uploading to Firebase...")
            val result = reportRepository.createReport(report)

            if (result.isSuccess) {
                Log.d(TAG, "✓ Report uploaded successfully")
                Result.success(reportId)
            } else {
                Log.e(TAG, "✗ Upload failed")
                Result.failure(result.exceptionOrNull() ?: Exception("Upload failed"))
            }

        } catch (e: Exception) {
            Log.e(TAG, "✗ Upload error", e)
            Result.failure(e)
        }
    }
}
