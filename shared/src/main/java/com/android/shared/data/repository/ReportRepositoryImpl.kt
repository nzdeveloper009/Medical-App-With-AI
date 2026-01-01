package com.android.shared.data.repository

import android.util.Log
import com.android.shared.data.model.Report
import com.android.shared.data.remote.FirebaseDatabaseService
import com.android.shared.domain.repository.ReportRepository
import com.android.shared.util.Constants
import kotlinx.coroutines.flow.Flow


class ReportRepositoryImpl(
    private val databaseService: FirebaseDatabaseService
) : ReportRepository {

    companion object {
        private const val TAG = "ReportRepository"
    }

    override suspend fun createReport(report: Report): Result<String> {
        return try {
            Log.d(TAG, "Creating report: ${report.id}")

            // Save to Firebase Realtime Database
            databaseService.writeData(
                "${Constants.REPORTS_PATH}/${report.id}",
                report
            )

            Log.d(TAG, "✓ Report created successfully")
            Result.success(report.id)

        } catch (e: Exception) {
            Log.e(TAG, "✗ Failed to create report", e)
            Result.failure(e)
        }
    }

    override suspend fun getReport(reportId: String): Report? {
        return try {
            databaseService.readData(
                "${Constants.REPORTS_PATH}/$reportId",
                Report::class.java
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting report", e)
            null
        }
    }

    override fun observePatientReports(patientId: String): Flow<List<Report>> {
        return databaseService.observeDataWithQuery(
            Constants.REPORTS_PATH,
            Report::class.java
        ) { query ->
            query.orderByChild("patientId").equalTo(patientId)
        }
    }
}
