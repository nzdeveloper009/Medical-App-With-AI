package com.android.doctor.presentation.patient.list.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import com.android.doctor.domain.model.PatientWithUser
import com.android.doctor.domain.usecases.GetPatientsUseCase
import com.android.shared.presentation.base.BaseViewModel

/*class PatientListViewModel(
    private val getPatientsUseCase: GetPatientsUseCase
) : BaseViewModel() {

    val patients: LiveData<List<PatientWithUser>> =
        getPatientsUseCase().asLiveData()
}*/

class PatientListViewModel(
    private val getPatientsUseCase: GetPatientsUseCase
) : BaseViewModel() {

    val patients: LiveData<List<PatientWithUser>> =
        getPatientsUseCase().asLiveData()
}