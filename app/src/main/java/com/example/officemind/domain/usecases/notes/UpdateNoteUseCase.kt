package com.example.officemind.domain.usecases.notes

import com.example.officemind.domain.models.Note
import com.example.officemind.domain.repository.NoteRepository
import javax.inject.Inject

class UpdateNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(note: Note) = repository.updateNote(note)
}
