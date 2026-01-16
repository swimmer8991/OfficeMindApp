package com.example.officemind.data.repository

import com.example.officemind.data.firebase.FirebaseAuthService
import com.example.officemind.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val service: FirebaseAuthService
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): Result<Unit> = try {
        service.signIn(email, password)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun signUp(email: String, password: String): Result<Unit> = try {
        service.signUp(email, password)
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun isLoggedIn(): Boolean =
        service.isLoggedIn()

    override fun logout() =
        service.logout()
}
