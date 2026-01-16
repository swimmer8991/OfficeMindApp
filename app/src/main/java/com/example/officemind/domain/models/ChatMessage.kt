package com.example.officemind.domain.models

data class ChatMessage(
    val id: String,
    val text: String,
    val role: String, // "user" or "model"
    val timestamp: Long
)
