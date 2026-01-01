package com.android.patient.domain.usecases

import com.android.shared.data.model.Report
import com.android.shared.domain.repository.ReportRepository

class GetReportDetailUseCase(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(reportId: String): Result<Report> {
        return try {
            val report = reportRepository.getReport(reportId)
            if (report != null) {
                Result.success(report)
            } else {
                Result.failure(Exception("Report not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}