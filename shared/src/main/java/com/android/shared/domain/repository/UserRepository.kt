package com.android.shared.domain.repository

import com.android.shared.data.model.Doctor
import com.android.shared.data.model.Patient
import com.android.shared.data.model.User
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun createUser(user: User)
    suspend fun getUser(userId: String): User?
    suspend fun deleteUser(userId: String)
    fun observeDoctors(): Flow<List<User>>
    fun observePatients(): Flow<List<User>>
    suspend fun createDoctor(doctor: Doctor)
    suspend fun createPatient(patient: Patient)
}