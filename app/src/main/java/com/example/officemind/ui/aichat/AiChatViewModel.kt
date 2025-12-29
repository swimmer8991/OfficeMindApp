package com.example.officemind.ui.aichat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.BuildConfig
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
class AiChatViewModel @Inject constructor() : ViewModel() {

    private val model = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    /** UI messages */
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages = _messages.asStateFlow()

    /** Gemini history */
    private val history = mutableListOf<Content>()

    fun sendMessage(text: String) {
        if (text.isBlank()) return

        // 1️⃣ UI: добавляем сообщение пользователя
        _messages.value += ChatMessage.User(text)

        // 2️⃣ Gemini history
        history += content(role = "user") { text(text) }

        // 3️⃣ UI: показываем "Typing..."
        _messages.value += ChatMessage.Typing

        viewModelScope.launch {
            try {
                val chat = model.startChat(history)

                val response = chat.sendMessage(text)
                val reply = response.text ?: "No response"

                // 4️⃣ Убираем Typing
                _messages.value = _messages.value.dropLast(1)

                // 5️⃣ UI: добавляем ответ AI
                _messages.value += ChatMessage.Ai(reply)

                // 6️⃣ Gemini history
                history += content(role = "model") { text(reply) }

            } catch (e: Exception) {
                _messages.value = _messages.value.dropLast(1)
                _messages.value += ChatMessage.Ai("Error: ${e.message}")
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
