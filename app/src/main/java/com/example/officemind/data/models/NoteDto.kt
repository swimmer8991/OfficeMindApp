package com.example.officemind.data.models

data class NoteDto(
    val id: String = "",
    val title: String = "",
    val text: String = "",
    val isPinned: Boolean = false,
    val color: Long = 0xFFFFFFFF,
    val timestamp: Long = System.currentTimeMillis()
)
