package com.android.admin.di

import com.android.admin.domain.usecases.AddDoctorUseCase
import com.android.admin.domain.usecases.AddPatientUseCase
import com.android.admin.domain.usecases.DeleteUserUseCase
import com.android.admin.domain.usecases.GetUsersListUseCase
import com.android.admin.presentation.adduser.mvi.AddUserViewModel
import com.android.admin.presentation.dashboard.mvi.AdminDashboardViewModel
import com.android.admin.presentation.userlist.mvi.UserListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val adminModule = module {

    // Use Cases
    factoryOf(::AddDoctorUseCase)
    factoryOf(::AddPatientUseCase)
    factoryOf(::DeleteUserUseCase)
    factoryOf(::GetUsersListUseCase)

    // ViewModels
    viewModelOf(::AdminDashboardViewModel)
    viewModelOf(::AddUserViewModel)
    viewModelOf(::UserListViewModel)
}

