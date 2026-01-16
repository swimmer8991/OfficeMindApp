package com.example.officemind.domain.usecases.notes

import com.example.officemind.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(id: String) = repository.deleteNote(id)
}
