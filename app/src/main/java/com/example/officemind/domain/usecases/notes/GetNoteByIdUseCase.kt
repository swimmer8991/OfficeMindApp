package com.example.officemind.domain.usecases.notes

import com.example.officemind.domain.models.Note
import com.example.officemind.domain.repository.NoteRepository
import javax.inject.Inject

class GetNoteByIdUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(id: String): Note? = repository.getNote(id)
}
