package com.android.appproject.medical_application

import android.app.Application
import android.util.Log
import com.android.appproject.medical_application.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.androix.startup.KoinStartup
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.dsl.KoinConfiguration
import org.koin.dsl.koinConfiguration

@OptIn(KoinExperimentalAPI::class)
class MedicalApplication: Application(), KoinStartup {

    override fun onKoinStartup(): KoinConfiguration  = koinConfiguration{
        androidContext(this@MedicalApplication)
        modules(appModule)
    }

    override fun onCreate() {
        super.onCreate()
        Log.i(this::class.simpleName, "onCreate: application created")
    }



}