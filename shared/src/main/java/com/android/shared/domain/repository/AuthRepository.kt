package com.android.shared.domain.repository

import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun login(email: String, password: String): FirebaseUser
    suspend fun register(email: String, password: String): FirebaseUser
    fun logout()
    fun getCurrentUser(): FirebaseUser?
}