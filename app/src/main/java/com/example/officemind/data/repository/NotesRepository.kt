package com.example.officemind.data.repository

import com.example.officemind.data.firebase.FirebaseNotesService
import com.example.officemind.domain.models.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NotesRepository @Inject constructor(
    private val service: FirebaseNotesService
) {

    fun getNotes(): Flow<List<Note>> =
        service.observeNotes()

    suspend fun addNote(title: String, text: String) {
        val note = Note(
            title = title,
            text = text
        )
        service.addNote(note)
    }

    suspend fun deleteNote(id: String) {
        service.deleteNote(id)
    }
}
