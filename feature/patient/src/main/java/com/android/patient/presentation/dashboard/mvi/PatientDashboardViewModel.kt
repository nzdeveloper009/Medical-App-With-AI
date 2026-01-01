package com.android.patient.presentation.dashboard.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.presentation.base.BaseViewModel

class PatientDashboardViewModel(
    private val authRepository: AuthRepository
) : BaseViewModel() {

    private val _logoutEvent = MutableLiveData<Unit>()
    val logoutEvent: LiveData<Unit> = _logoutEvent

    fun logout() {
        authRepository.logout()
        _logoutEvent.value = Unit
    }
}