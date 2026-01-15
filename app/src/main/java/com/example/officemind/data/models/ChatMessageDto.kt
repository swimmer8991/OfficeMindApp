package com.example.officemind.data.models

data class ChatMessageDto(
    val id: String = "",
    val text: String = "",
    val role: String = "", // "user" or "model"
    val timestamp: Long = System.currentTimeMillis()
)
