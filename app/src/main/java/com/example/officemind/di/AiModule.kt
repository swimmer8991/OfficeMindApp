package com.example.officemind.di

import com.example.officemind.data.repository.AiRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AiModule {

    @Provides
    @Singleton
    fun provideAiRepository(
        firestore: com.google.firebase.firestore.FirebaseFirestore,
        auth: com.google.firebase.auth.FirebaseAuth
    ): AiRepository = AiRepository(firestore, auth)
}
