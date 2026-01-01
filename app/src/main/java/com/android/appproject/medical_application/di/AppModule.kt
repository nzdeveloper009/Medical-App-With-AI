package com.android.appproject.medical_application.di

import com.android.admin.di.adminModule
import com.android.appproject.initializer.CrashTrackerService
import com.android.doctor.di.doctorModule
import com.android.login.di.loginModule
import com.android.patient.di.patientModule
import com.android.shared.di.sharedModule
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    singleOf(::CrashTrackerService)
    includes(sharedModule, loginModule, adminModule, doctorModule, patientModule)
}