package com.example.officemind.di

import com.example.officemind.data.repository.AuthRepositoryImpl
import com.example.officemind.data.repository.NotesRepositoryImpl
import com.example.officemind.domain.repository.AuthRepository
import com.example.officemind.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        impl: NotesRepositoryImpl
    ): NoteRepository
}
