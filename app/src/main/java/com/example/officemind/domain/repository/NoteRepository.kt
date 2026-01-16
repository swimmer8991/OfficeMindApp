package com.example.officemind.domain.repository

import com.example.officemind.domain.models.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun getNotes(): Flow<List<Note>>
    suspend fun getNote(id: String): Note?
    suspend fun addNote(title: String, text: String, color: Long, isPinned: Boolean)
    suspend fun deleteNote(id: String)
    suspend fun updateNote(note: Note)
}
