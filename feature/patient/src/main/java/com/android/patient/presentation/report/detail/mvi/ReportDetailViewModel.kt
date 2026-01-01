package com.android.patient.presentation.report.detail.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.patient.domain.usecases.GetReportDetailUseCase
import com.android.shared.data.model.Report
import com.android.shared.presentation.base.BaseViewModel
import com.android.shared.util.Resource
import kotlinx.coroutines.launch

class ReportDetailViewModel(
    private val getReportDetailUseCase: GetReportDetailUseCase
) : BaseViewModel() {

    private val _reportState = MutableLiveData<Resource<Report>>()
    val reportState: LiveData<Resource<Report>> = _reportState

    fun loadReport(reportId: String) {
        viewModelScope.launch {
            _reportState.value = Resource.Loading()

            val result = getReportDetailUseCase(reportId)
            if (result.isSuccess) {
                _reportState.value = Resource.Success(result.getOrNull()!!)
            } else {
                _reportState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Failed to load report"
                )
            }
        }
    }
}

