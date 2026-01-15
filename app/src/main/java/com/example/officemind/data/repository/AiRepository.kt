package com.example.officemind.data.repository

import com.example.officemind.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepository @Inject constructor() {

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY,
        systemInstruction = content {
            text("You are OfficeMind, a helpful and professional corporate assistant.")
            text("You help employees with their daily tasks, notes, and general questions.")
            text("Keep your answers concise, professional, and friendly.")
        }
    )

    fun sendMessageStream(history: List<Content>, userMessage: String): Flow<String> {
        val chat = model.startChat(history)
        return chat.sendMessageStream(userMessage).map { response ->
            response.text ?: ""
        }
    }
}
