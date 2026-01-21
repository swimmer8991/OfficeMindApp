package com.example.officemind.ui.aichat

import com.example.officemind.domain.usecases.ai.ClearChatHistoryUseCase
import com.example.officemind.domain.usecases.ai.GetChatHistoryUseCase
import com.example.officemind.domain.usecases.ai.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.utils.Strings

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val getChatHistoryUseCase: GetChatHistoryUseCase,
    private val clearChatHistoryUseCase: ClearChatHistoryUseCase
) : ViewModel() {

    /** Firestore History */
    private val chatHistory = getChatHistoryUseCase()

    /** Local State for Streaming Response */
    private val _streamingResponse = MutableStateFlow<String?>(null)
    private val _isTyping = MutableStateFlow(false)

    /** UI State (Combined) */
    val messages: StateFlow<List<ChatUiMessage>> = combine(chatHistory, _streamingResponse, _isTyping) { history, streaming, typing ->
        val uiMessages = history.map { dto ->
            if (dto.role == "user") ChatUiMessage.User(dto.text) else ChatUiMessage.Ai(dto.text)
        }.toMutableList()

        if (streaming != null) {
            uiMessages.add(ChatUiMessage.Ai(streaming))
        } else if (typing) {
            uiMessages.add(ChatUiMessage.Typing)
        }
        uiMessages
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun sendMessage(text: String) = viewModelScope.launch {
        if (text.isBlank()) return@launch

        _isTyping.value = true

        try {
            // 1. Get current history for context
            val currentHistory = getChatHistoryUseCase.getCurrentHistory()

            // 2. Start Streaming via Use Case
            val sb = StringBuilder()
            _isTyping.value = false
            _streamingResponse.value = "" // Start showing empty AI bubble

            sendMessageUseCase(currentHistory, text).collect { chunk ->
                sb.append(chunk)
                _streamingResponse.value = sb.toString()
            }

            // 3. Save Final AI Response
            sendMessageUseCase.saveAiResponse(sb.toString())
            
        } catch (e: Exception) {
             val errorMsg = String.format(Strings.AI_CHAT_ERROR_PREFIX, e.message)
             _streamingResponse.value = errorMsg
             sendMessageUseCase.saveAiResponse(errorMsg)
        } finally {
            _streamingResponse.value = null
            _isTyping.value = false
        }
    }

    fun clearChat() = viewModelScope.launch {
        clearChatHistoryUseCase()
    }
}
