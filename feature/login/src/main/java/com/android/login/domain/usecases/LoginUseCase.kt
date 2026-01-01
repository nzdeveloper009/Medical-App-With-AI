package com.android.login.domain.usecases

import com.android.shared.domain.repository.AuthRepository
import com.android.shared.domain.validator.InputValidator
import com.google.firebase.auth.FirebaseUser

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<FirebaseUser> {
        return try {
            if (!InputValidator.validateEmail(email)) {
                return Result.failure(Exception("Invalid email format"))
            }
            if (!InputValidator.validatePassword(password)) {
                return Result.failure(Exception("Password must be at least 6 characters"))
            }

            val user = authRepository.login(email, password)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}