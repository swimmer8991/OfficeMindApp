package com.example.officemind.data.mappers

import com.example.officemind.data.models.NoteDto
import com.example.officemind.domain.models.Note

fun Note.toDto(): NoteDto = NoteDto(
    id = id,
    title = title,
    text = text,
    isPinned = isPinned,
    color = color,
    timestamp = timestamp
)

fun NoteDto.toDomain(): Note = Note(
    id = id,
    title = title,
    text = text,
    isPinned = isPinned,
    color = color,
    timestamp = timestamp
)
