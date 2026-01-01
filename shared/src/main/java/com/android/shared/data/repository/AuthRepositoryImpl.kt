package com.android.shared.data.repository

import com.android.shared.data.remote.FirebaseAuthService
import com.android.shared.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val authService: FirebaseAuthService
) : AuthRepository {

    override suspend fun login(email: String, password: String) =
        authService.login(email, password)

    override suspend fun register(email: String, password: String) =
        authService.register(email, password)

    override fun logout() = authService.logout()

    override fun getCurrentUser() = authService.getCurrentUser()
}