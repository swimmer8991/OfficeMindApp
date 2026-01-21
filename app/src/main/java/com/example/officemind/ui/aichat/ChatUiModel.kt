package com.example.officemind.ui.aichat

sealed class ChatUiMessage {
    data class User(val text: String) : ChatUiMessage()
    data class Ai(val text: String) : ChatUiMessage()
    object Typing : ChatUiMessage()
}
