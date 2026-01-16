package com.example.officemind.domain.usecases.ai

import com.example.officemind.domain.repository.AiRepository
import javax.inject.Inject

class ClearChatHistoryUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke() = repository.clearChatHistory()
}
