package com.example.officemind.data.mappers

import com.example.officemind.data.models.ChatMessageDto
import com.example.officemind.domain.models.ChatMessage

fun ChatMessage.toDto(): ChatMessageDto = ChatMessageDto(
    id = id,
    text = text,
    role = role,
    timestamp = timestamp
)

fun ChatMessageDto.toDomain(): ChatMessage = ChatMessage(
    id = id,
    text = text,
    role = role,
    timestamp = timestamp
)
