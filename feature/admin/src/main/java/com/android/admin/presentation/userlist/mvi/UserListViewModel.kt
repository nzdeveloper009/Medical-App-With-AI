package com.android.admin.presentation.userlist.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.android.admin.domain.usecases.DeleteUserUseCase
import com.android.admin.domain.usecases.GetUsersListUseCase
import com.android.shared.data.model.User
import com.android.shared.presentation.base.BaseViewModel
import com.android.shared.util.Resource
import kotlinx.coroutines.launch

class UserListViewModel(
    private val getUsersListUseCase: GetUsersListUseCase,
    private val deleteUserUseCase: DeleteUserUseCase
) : BaseViewModel() {

    private val _deleteState = MutableLiveData<Resource<Unit>>()
    val deleteState: LiveData<Resource<Unit>> = _deleteState

    fun getUsersList(userType: String): LiveData<List<User>> {
        return getUsersListUseCase(userType).asLiveData()
    }

    fun deleteUser(userId: String) {
        viewModelScope.launch {
            _deleteState.value = Resource.Loading()

            val result = deleteUserUseCase(userId)
            if (result.isSuccess) {
                _deleteState.value = Resource.Success(Unit)
            } else {
                _deleteState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Failed to delete user"
                )
            }
        }
    }
}