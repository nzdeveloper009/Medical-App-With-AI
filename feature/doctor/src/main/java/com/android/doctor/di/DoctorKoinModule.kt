package com.android.doctor.di

import com.android.doctor.domain.usecases.AnalyzeXrayUseCase
import com.android.doctor.domain.usecases.GetPatientsUseCase
import com.android.doctor.domain.usecases.UploadReportUseCase
import com.android.doctor.domain.ml.XrayAnalyzer
import com.android.doctor.presentation.dashboard.mvi.DoctorDashboardViewModel
import com.android.doctor.presentation.patient.list.mvi.PatientListViewModel
import com.android.doctor.presentation.report.mvi.UploadReportViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val doctorModule = module {

    // XrayAnalyzer (Singleton - holds TFLite interpreter)
    single { XrayAnalyzer(androidContext()) }
    // Use Cases
    factory { GetPatientsUseCase(get()) }
    factory { AnalyzeXrayUseCase(get()) }
    factory { UploadReportUseCase(get()) }

    // ViewModels
    viewModelOf(::DoctorDashboardViewModel)
    viewModelOf(::PatientListViewModel)
    viewModelOf(::UploadReportViewModel)
}

/*
val doctorModule = module {

    // Use Cases (No AI, using dummy data)
    factory { GetPatientsUseCase() }
    factory { CreateDummyReportUseCase() }

    // ViewModels
    viewModelOf(::DoctorDashboardViewModel)
    viewModelOf(::PatientListViewModel)
    viewModelOf(::UploadReportViewModel)
}
*/
