package com.example.officemind.domain.repository

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signUp(email: String, password: String): Result<Unit>
    fun isLoggedIn(): Boolean
    fun logout()
}
