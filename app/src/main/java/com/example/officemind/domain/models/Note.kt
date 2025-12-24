package com.example.officemind.domain.models

import java.util.UUID

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
