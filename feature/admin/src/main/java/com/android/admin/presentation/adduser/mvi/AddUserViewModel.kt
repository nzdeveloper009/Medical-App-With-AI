package com.android.admin.presentation.adduser.mvi
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.admin.domain.usecases.AddDoctorUseCase
import com.android.admin.domain.usecases.AddPatientUseCase
import com.android.shared.presentation.base.BaseViewModel
import com.android.shared.util.Resource
import kotlinx.coroutines.launch

class AddUserViewModel(
    private val addDoctorUseCase: AddDoctorUseCase,
    private val addPatientUseCase: AddPatientUseCase
) : BaseViewModel() {

    private val _addUserState = MutableLiveData<Resource<Unit>>()
    val addUserState: LiveData<Resource<Unit>> = _addUserState

    fun addDoctor(
        email: String,
        password: String,
        name: String,
        specialization: String,
        licenseNumber: String
    ) {
        viewModelScope.launch {
            _addUserState.value = Resource.Loading()

            val result = addDoctorUseCase(email, password, name, specialization, licenseNumber)
            if (result.isSuccess) {
                _addUserState.value = Resource.Success(Unit)
            } else {
                _addUserState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Failed to add doctor"
                )
            }
        }
    }

    fun addPatient(
        email: String,
        password: String,
        name: String,
        age: Int,
        gender: String,
        bloodGroup: String
    ) {
        viewModelScope.launch {
            _addUserState.value = Resource.Loading()

            val result = addPatientUseCase(email, password, name, age, gender, bloodGroup)
            if (result.isSuccess) {
                _addUserState.value = Resource.Success(Unit)
            } else {
                _addUserState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Failed to add patient"
                )
            }
        }
    }
}