package com.example.officemind.domain.usecases.notes

import com.example.officemind.domain.repository.NoteRepository
import javax.inject.Inject

class AddNoteUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(title: String, text: String, color: Long, isPinned: Boolean) =
        repository.addNote(title, text, color, isPinned)
}
