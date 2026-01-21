package com.example.officemind.domain.usecases.ai

import com.example.officemind.domain.models.ChatMessage
import com.example.officemind.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class GetChatHistoryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    operator fun invoke(): Flow<List<ChatMessage>> = repository.getChatHistory()

    suspend fun getCurrentHistory(): List<ChatMessage> {
        return repository.getChatHistory().first()
    }
}
