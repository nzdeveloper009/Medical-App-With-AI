package com.android.login.domain.usecases

import com.android.shared.data.model.User
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.domain.repository.UserRepository

class GetCurrentUserUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(): Result<User> {
        return try {
            val firebaseUser = authRepository.getCurrentUser()
                ?: return Result.failure(Exception("No user logged in"))

            val user = userRepository.getUser(firebaseUser.uid)
                ?: return Result.failure(Exception("User data not found"))

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}