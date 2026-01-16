package com.example.officemind.data.repository

import com.example.officemind.data.firebase.FirebaseNotesService
import com.example.officemind.domain.models.Note
import com.example.officemind.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject

class NotesRepositoryImpl @Inject constructor(
    private val service: FirebaseNotesService
) : NoteRepository {

    override fun getNotes(): Flow<List<Note>> =
        service.observeNotes()

    override suspend fun getNote(id: String): Note? =
        service.getNote(id)

    override suspend fun addNote(title: String, text: String, color: Long, isPinned: Boolean) {
        val note = Note(
            id = UUID.randomUUID().toString(),
            title = title,
            text = text,
            color = color,
            isPinned = isPinned
        )
        service.addNote(note)
    }

    override suspend fun deleteNote(id: String) {
        service.deleteNote(id)
    }

    override suspend fun updateNote(note: Note) {
        service.update(note)
    }
}
