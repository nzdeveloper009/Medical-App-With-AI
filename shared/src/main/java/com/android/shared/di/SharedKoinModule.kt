package com.android.shared.di

import android.content.Context
import android.content.SharedPreferences
import com.android.shared.data.remote.FirebaseAuthService
import com.android.shared.data.remote.FirebaseDatabaseService
import com.android.shared.data.remote.FirebaseStorageService
import com.android.shared.data.repository.AuthRepositoryImpl
import com.android.shared.data.repository.ReportRepositoryImpl
import com.android.shared.data.repository.UserRepositoryImpl
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.domain.repository.ReportRepository
import com.android.shared.domain.repository.UserRepository
import com.android.shared.util.Constants.PREF_NAME
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module


val sharedModule = module {

    single<SharedPreferences> {
        androidApplication().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // Firebase Services
    singleOf(::FirebaseAuthService)
    singleOf(::FirebaseDatabaseService)
    singleOf(::FirebaseStorageService)

    // Repositories
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<ReportRepository> { ReportRepositoryImpl(get()) }
}