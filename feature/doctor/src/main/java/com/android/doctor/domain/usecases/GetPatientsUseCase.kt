package com.android.doctor.domain.usecases

import com.android.doctor.domain.model.PatientWithUser
import com.android.shared.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetPatientsUseCase(
    private val userRepository: UserRepository
) {
    operator fun invoke(): Flow<List<PatientWithUser>> {
        return userRepository.observePatients().map { users ->
            users.map { user ->
                PatientWithUser(user = user, reportsCount = 0)
            }
        }
    }
}

