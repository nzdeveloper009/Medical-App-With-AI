package com.android.patient.di

import com.android.patient.domain.usecases.GetReportDetailUseCase
import com.android.patient.domain.usecases.GetReportsUseCase
import com.android.patient.presentation.dashboard.mvi.PatientDashboardViewModel
import com.android.patient.presentation.report.detail.mvi.ReportDetailViewModel
import com.android.patient.presentation.report.list.mvi.ReportListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val patientModule = module {

    // Use Cases
    factory { GetReportsUseCase(get()) }
    factory { GetReportDetailUseCase(get()) }

    // ViewModels
    viewModelOf(::PatientDashboardViewModel)
    viewModelOf(::ReportListViewModel)
    viewModelOf(::ReportDetailViewModel)
}