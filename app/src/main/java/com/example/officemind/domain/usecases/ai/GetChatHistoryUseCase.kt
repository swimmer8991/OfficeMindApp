package com.example.officemind.domain.usecases.ai

import com.example.officemind.domain.models.ChatMessage
import com.example.officemind.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetChatHistoryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    operator fun invoke(): Flow<List<ChatMessage>> = repository.getChatHistory()
}
