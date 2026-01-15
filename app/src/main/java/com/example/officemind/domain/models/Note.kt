package com.example.officemind.domain.models

import java.util.UUID

data class Note(
    val id: String = "",
    val title: String = "",
    val text: String = "",
    val isPinned: Boolean = false,
    val color: Long = 0xFFFFFFFF,
    val timestamp: Long = System.currentTimeMillis()
)
