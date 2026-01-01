package com.android.shared.data.repository

import com.android.shared.data.model.Doctor
import com.android.shared.data.model.Patient
import com.android.shared.data.model.User
import com.android.shared.data.remote.FirebaseDatabaseService
import com.android.shared.domain.repository.UserRepository
import com.android.shared.util.Constants.DOCTORS_PATH
import com.android.shared.util.Constants.PATIENTS_PATH
import com.android.shared.util.Constants.ROLE_DOCTOR
import com.android.shared.util.Constants.ROLE_PATIENT
import com.android.shared.util.Constants.USERS_PATH
import kotlinx.coroutines.flow.Flow

class UserRepositoryImpl(
    private val databaseService: FirebaseDatabaseService
) : UserRepository {

    override suspend fun createUser(user: User) {
        databaseService.writeData("${USERS_PATH}/${user.id}", user)
    }

    override suspend fun getUser(userId: String): User? {
        return databaseService.readData("${USERS_PATH}/$userId", User::class.java)
    }

    override suspend fun deleteUser(userId: String) {
        val user = getUser(userId)
        databaseService.deleteData("${USERS_PATH}/$userId")

        user?.let {
            when (it.role) {
                ROLE_DOCTOR -> databaseService.deleteData("${DOCTORS_PATH}/$userId")
                ROLE_PATIENT -> databaseService.deleteData("${PATIENTS_PATH}/$userId")
            }
        }
    }

    override fun observeDoctors(): Flow<List<User>> {
        return databaseService.observeDataWithQuery(USERS_PATH, User::class.java) { query ->
            query.orderByChild("role").equalTo(ROLE_DOCTOR)
        }
    }

    override fun observePatients(): Flow<List<User>> {
        return databaseService.observeDataWithQuery(USERS_PATH, User::class.java) { query ->
            query.orderByChild("role").equalTo(ROLE_PATIENT)
        }
    }

    override suspend fun createDoctor(doctor: Doctor) {
        databaseService.writeData("${DOCTORS_PATH}/${doctor.id}", doctor)
    }

    override suspend fun createPatient(patient: Patient) {
        databaseService.writeData("${PATIENTS_PATH}/${patient.id}", patient)
    }
}