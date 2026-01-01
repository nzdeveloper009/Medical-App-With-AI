package com.android.admin.domain.usecases

import com.android.shared.data.model.Doctor
import com.android.shared.data.model.User
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.domain.repository.UserRepository
import com.android.shared.domain.validator.InputValidator
import com.android.shared.util.Constants

class AddDoctorUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        name: String,
        specialization: String,
        licenseNumber: String
    ): Result<Unit> {
        return try {
            if (!InputValidator.validateEmail(email)) {
                return Result.failure(Exception("Invalid email format"))
            }
            if (!InputValidator.validatePassword(password)) {
                return Result.failure(Exception("Password must be at least 6 characters"))
            }
            if (!InputValidator.validateName(name)) {
                return Result.failure(Exception("Invalid name"))
            }

            val firebaseUser = authRepository.register(email, password)

            val user = User(
                id = firebaseUser.uid,
                email = email,
                name = name,
                role = Constants.ROLE_DOCTOR
            )
            userRepository.createUser(user)

            val doctor = Doctor(
                id = firebaseUser.uid,
                userId = firebaseUser.uid,
                specialization = specialization,
                licenseNumber = licenseNumber
            )
            userRepository.createDoctor(doctor)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}