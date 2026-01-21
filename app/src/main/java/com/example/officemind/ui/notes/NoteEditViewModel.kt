package com.example.officemind.ui.notes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.domain.repository.NoteRepository
import com.example.officemind.domain.models.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NoteEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: NoteRepository
) : ViewModel() {

    private val noteId: String = savedStateHandle["noteId"]!!

    private val _note = MutableStateFlow<Note?>(null)
    val note = _note.asStateFlow()

    init {
        viewModelScope.launch {
            _note.value = repo.getNote(noteId)
        }
    }

    fun update(title: String, text: String, color: Long, isPinned: Boolean) {
        val current = _note.value ?: return

        val updatedNote = current.copy(
            title = title,
            text = text,
            color = color,
            isPinned = isPinned
        )
        _note.value = updatedNote

        viewModelScope.launch {
            repo.updateNote(updatedNote)
        }
    }
}
