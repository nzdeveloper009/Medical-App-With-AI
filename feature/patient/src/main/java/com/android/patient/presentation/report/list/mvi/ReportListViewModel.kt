package com.android.patient.presentation.report.list.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.android.patient.domain.usecases.GetReportsUseCase
import com.android.shared.data.model.Report
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.presentation.base.BaseViewModel

class ReportListViewModel(
    private val getReportsUseCase: GetReportsUseCase,
    private val authRepository: AuthRepository
) : BaseViewModel() {

    val reports: LiveData<List<Report>> = run {
        val userId = authRepository.getCurrentUser()?.uid ?: ""
        getReportsUseCase(userId).asLiveData()
    }
}