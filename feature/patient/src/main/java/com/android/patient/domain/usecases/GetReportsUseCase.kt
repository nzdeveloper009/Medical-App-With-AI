package com.android.patient.domain.usecases

import com.android.shared.data.model.Report
import com.android.shared.domain.repository.ReportRepository
import kotlinx.coroutines.flow.Flow

class GetReportsUseCase(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(patientId: String): Flow<List<Report>> {
        return reportRepository.observePatientReports(patientId)
    }
}