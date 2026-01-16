package com.example.officemind.domain.repository

import com.example.officemind.domain.models.ChatMessage
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    fun getChatHistory(): Flow<List<ChatMessage>>
    suspend fun saveMessage(text: String, role: String)
    suspend fun clearChatHistory()
    fun sendMessageStream(history: List<ChatMessage>, userMessage: String): Flow<String>
}
