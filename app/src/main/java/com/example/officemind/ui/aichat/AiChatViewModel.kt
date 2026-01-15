package com.example.officemind.ui.aichat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.BuildConfig
import com.example.officemind.data.repository.AiRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.content
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val repository: AiRepository
) : ViewModel() {

    /** Firestore History */
    private val chatHistory = repository.getChatHistory()

    /** Local State for Streaming Response */
    private val _streamingResponse = MutableStateFlow<String?>(null)
    private val _isTyping = MutableStateFlow(false)

    /** UI State (Combined) */
    val messages: StateFlow<List<ChatMessage>> = combine(chatHistory, _streamingResponse, _isTyping) { history, streaming, typing ->
        val uiMessages = history.map { dto ->
            if (dto.role == "user") ChatMessage.User(dto.text) else ChatMessage.Ai(dto.text)
        }.toMutableList()

        if (streaming != null) {
            uiMessages.add(ChatMessage.Ai(streaming))
        } else if (typing) {
            uiMessages.add(ChatMessage.Typing)
        }
        uiMessages
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sendMessage(text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch

        // 1. Save User Message
        repository.saveMessage(text, "user")
        _isTyping.value = true

        try {
            // 2. Prepare History for Gemini
            // We use the current Firestore history as context
            val currentHistory = chatHistory.first().map { dto ->
                content(role = dto.role) { text(dto.text) }
            }

            // 3. Start Streaming
            val sb = StringBuilder()
            _isTyping.value = false
            _streamingResponse.value = "" // Start showing empty AI bubble

            repository.sendMessageStream(currentHistory, text).collect { chunk ->
                sb.append(chunk)
                _streamingResponse.value = sb.toString()
            }

            // 4. Save Final AI Response
            repository.saveMessage(sb.toString(), "model")
            
        } catch (e: Exception) {
            // Handle error (maybe save error message or show snackbar)
             _streamingResponse.value = "Error: ${e.message}"
             repository.saveMessage("Error: ${e.message}", "model")
        } finally {
            _streamingResponse.value = null
            _isTyping.value = false
        }
    }

    fun clearChat() = viewModelScope.launch {
        repository.clearChatHistory()
    }
}

sealed class ChatMessage {
    data class User(val text: String) : ChatMessage()
    data class Ai(val text: String) : ChatMessage()
    object Typing : ChatMessage()
}
