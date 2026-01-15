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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val repository: AiRepository
) : ViewModel() {

    /** UI messages */
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    /** Gemini history */
    private val history = mutableListOf<Content>()

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 1️⃣ UI: добавляем сообщение пользователя
        _messages.value += ChatMessage.User(text)

        // 2️⃣ Gemini history (temp for startChat)
        // Note: In a real app we might want to sync this with the Repo's internal history if stateful
        // But for this simplified flow, we pass current accumulated history + user msg to Repo?
        // Actually, startChat(history) requires us to manage it or Repo to manage it.
        // Let's keep managing history locally for now to pass to repo.
        
        // 3️⃣ UI: добавляем placeholder для ответа AI
        _messages.value += ChatMessage.Ai("") 

        viewModelScope.launch {
            try {
                // Prepare history for API (excluding the current user message which is passed strictly as prompt?)
                // Actually startChat takes previous history. 
                // So we add User message to history AFTER success? 
                // Or standard pattern: startChat(history) -> chat.sendMessage(text).
                
                val currentHistory = history.toList()
                
                // Update history with User message
                history += content(role = "user") { text(text) }

                val sb = StringBuilder()
                
                repository.sendMessageStream(currentHistory, text).collect { chunk ->
                    sb.append(chunk)
                    // Update the last message (AI response) with new content
                    val currentList = _messages.value.toMutableList()
                    if (currentList.isNotEmpty() && currentList.last() is ChatMessage.Ai) {
                        currentList[currentList.lastIndex] = ChatMessage.Ai(sb.toString())
                    }
                    _messages.value = currentList
                }

                // Update history with complete Ai response
                history += content(role = "model") { text(sb.toString()) }

            } catch (e: Exception) {
                // Error handling: replace empty processing message with error
                 val currentList = _messages.value.toMutableList()
                 if (currentList.isNotEmpty() && currentList.last() is ChatMessage.Ai) {
                     currentList[currentList.lastIndex] = ChatMessage.Ai("Error: ${e.message}")
                 } else {
                     _messages.value += ChatMessage.Ai("Error: ${e.message}")
                 }
                _messages.value = currentList
            }
        }
    }

    fun clearChat() {
        history.clear()
        _messages.value = emptyList()
    }
}

sealed class ChatMessage {
    data class User(val text: String) : ChatMessage()
    data class Ai(val text: String) : ChatMessage()
    object Typing : ChatMessage()
}
