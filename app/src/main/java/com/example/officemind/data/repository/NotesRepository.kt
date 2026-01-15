package com.example.officemind.data.repository

import com.example.officemind.data.firebase.FirebaseNotesService
import com.example.officemind.domain.models.Note
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class NotesRepository @Inject constructor(
    private val service: FirebaseNotesService
) {

    fun getNotes(): Flow<List<Note>> =
        service.observeNotes()

    suspend fun addNote(title: String, text: String, color: Long, isPinned: Boolean) {
        val note = Note(
            id = UUID.randomUUID().toString(),
            title = title,
            text = text,
            color = color,
            isPinned = isPinned
        )
        service.addNote(note)
    }

    suspend fun deleteNote(id: String) {
        service.deleteNote(id)
    }

    suspend fun getNote(id: String): Note? =
        service.getNote(id)

    suspend fun update(note: Note) {
        service.update(note)
    }
}
