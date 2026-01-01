package com.android.admin.domain.usecases

import com.android.shared.data.model.Patient
import com.android.shared.data.model.User
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.domain.repository.UserRepository
import com.android.shared.domain.validator.InputValidator
import com.android.shared.util.Constants


class AddPatientUseCase(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        name: String,
        age: Int,
        gender: String,
        bloodGroup: String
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
            if (age < 0 || age > 150) {
                return Result.failure(Exception("Invalid age"))
            }

            val firebaseUser = authRepository.register(email, password)

            val user = User(
                id = firebaseUser.uid,
                email = email,
                name = name,
                role = Constants.ROLE_PATIENT
            )
            userRepository.createUser(user)

            val patient = Patient(
                id = firebaseUser.uid,
                userId = firebaseUser.uid,
                age = age,
                gender = gender,
                bloodGroup = bloodGroup
            )
            userRepository.createPatient(patient)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}