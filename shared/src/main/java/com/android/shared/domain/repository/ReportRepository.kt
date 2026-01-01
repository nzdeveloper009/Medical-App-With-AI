package com.android.shared.domain.repository

import com.android.shared.data.model.Report
import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    suspend fun createReport(report: Report): Result<String>
    suspend fun getReport(reportId: String): Report?
    fun observePatientReports(patientId: String): Flow<List<Report>>
}
