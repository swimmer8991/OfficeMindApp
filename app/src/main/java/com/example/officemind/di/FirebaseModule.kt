package com.example.officemind.di

import com.example.officemind.data.firebase.FirebaseAuthService
import com.example.officemind.data.firebase.FirebaseNotesService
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

    @Provides
    @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideNotesService(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth
    ) = FirebaseNotesService(firestore, auth)

}

