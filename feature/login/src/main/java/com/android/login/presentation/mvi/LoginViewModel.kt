package com.android.login.presentation.mvi

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.login.domain.usecases.GetCurrentUserUseCase
import com.android.login.domain.usecases.LoginUseCase
import com.android.shared.data.model.User
import com.android.shared.presentation.base.BaseViewModel
import com.android.shared.util.Resource
import kotlinx.coroutines.launch

class LoginViewModel(
    private val loginUseCase: LoginUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : BaseViewModel() {

    private val _loginState = MutableLiveData<Resource<User>>()
    val loginState: LiveData<Resource<User>> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = Resource.Loading()

            val result = loginUseCase(email, password)
            if (result.isSuccess) {
                val userResult = getCurrentUserUseCase()
                if (userResult.isSuccess) {
                    _loginState.value = Resource.Success(userResult.getOrNull()!!)
                } else {
                    _loginState.value = Resource.Error(
                        userResult.exceptionOrNull()?.message ?: "Failed to get user data"
                    )
                }
            } else {
                _loginState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Login failed"
                )
            }
        }
    }
}