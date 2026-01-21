package com.example.officemind.di

import com.example.officemind.BuildConfig
import com.example.officemind.data.repository.AiRepositoryImpl
import com.example.officemind.domain.repository.AiRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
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
    fun provideGenerativeModel(): GenerativeModel {
        return GenerativeModel(
            modelName = "gemini-2.5-flash",
            apiKey = BuildConfig.GEMINI_API_KEY,
            systemInstruction = content {
                text("You are OfficeMind, a helpful and professional corporate assistant.")
                text("You help employees with their daily tasks, notes, and general questions.")
                text("Keep your answers concise, professional, and friendly.")
            }
        )
    }

    @Provides
    @Singleton
    fun provideAiRepository(
        impl: AiRepositoryImpl
    ): AiRepository = impl
}
