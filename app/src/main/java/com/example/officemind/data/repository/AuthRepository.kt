package com.example.officemind.data.repository

import com.example.officemind.data.firebase.FirebaseAuthService

class AuthRepository(
    private val service: FirebaseAuthService
) {

    suspend fun signIn(email: String, password: String) =
        service.signIn(email, password)

    suspend fun signUp(email: String, password: String) =
        service.signUp(email, password)

    fun isLoggedIn(): Boolean =
        service.isLoggedIn()

    fun logout() =
        service.logout()
}
