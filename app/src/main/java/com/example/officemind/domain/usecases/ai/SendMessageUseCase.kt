package com.example.officemind.domain.usecases.ai

import com.example.officemind.domain.models.ChatMessage
import com.example.officemind.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val repository: AiRepository
) {
    // Saves user message and gets AI response stream
    suspend operator fun invoke(history: List<ChatMessage>, userMessage: String): Flow<String> {
        repository.saveMessage(userMessage, "user")
        return repository.sendMessageStream(history, userMessage)
    }

    suspend fun saveAiResponse(text: String) {
        repository.saveMessage(text, "model")
    }
}
