package com.android.login.di

import com.android.login.domain.usecases.GetCurrentUserUseCase
import com.android.login.domain.usecases.LoginUseCase
import com.android.login.presentation.mvi.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val loginModule = module {
    // Use Cases
    factory {
        LoginUseCase(get())
    }
    factory {
        GetCurrentUserUseCase(get(), get())
    }

    // ViewModel
    viewModel {
        LoginViewModel(get(), get())
    }

}