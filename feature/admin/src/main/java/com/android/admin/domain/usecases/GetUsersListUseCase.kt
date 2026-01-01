package com.android.admin.domain.usecases

import com.android.shared.data.model.User
import com.android.shared.domain.repository.UserRepository
import com.android.shared.util.Constants
import kotlinx.coroutines.flow.Flow

class GetUsersListUseCase(
    private val userRepository: UserRepository
) {
    operator fun invoke(userType: String): Flow<List<User>> {
        return when (userType) {
            Constants.ROLE_DOCTOR -> userRepository.observeDoctors()
            Constants.ROLE_PATIENT -> userRepository.observePatients()
            else -> throw IllegalArgumentException("Invalid user type")
        }
    }
}