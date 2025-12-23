package com.example.officemind.di

import com.example.officemind.data.firebase.FirebaseAuthService
import com.example.officemind.data.firebase.FirebaseNotesService
import com.example.officemind.data.repository.AuthRepository
import com.example.officemind.data.repository.NotesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideAuth() = FirebaseAuth.getInstance()

    // ---------------------------------
    // Services
    // ---------------------------------
    @Provides
    @Singleton
    fun provideFirebaseAuthService(
        auth: FirebaseAuth
    ): FirebaseAuthService =
        FirebaseAuthService(auth)

    // ---------------------------------
    // Repositories
    // ---------------------------------
    @Provides
    @Singleton
    fun provideAuthRepository(
        service: FirebaseAuthService
    ): AuthRepository =
        AuthRepository(service)

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideNotesService(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ) = FirebaseNotesService(firestore, auth)

    @Provides
    @Singleton
    fun provideNotesRepository(
        service: FirebaseNotesService
    ) = NotesRepository(service)
}

