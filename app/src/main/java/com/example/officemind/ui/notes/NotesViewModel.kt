package com.example.officemind.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.domain.repository.NoteRepository
import com.example.officemind.domain.models.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.onStart

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repo: NoteRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _allNotes = repo.getNotes()

    // Filter and Sort: Pinned first, then by date (implied by repo order or explicit?)
    // Let's assume repo returns random order or created order.
    // We sort: Pinned (desc), Timestamp (desc)
    val notes = combine(_searchQuery, _allNotes) { query, notesList ->
        val filtered = if (query.isBlank()) {
            notesList
        } else {
            notesList.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.text.contains(query, ignoreCase = true)
            }
        }
        filtered.sortedWith(
            compareByDescending<Note> { it.isPinned }
                .thenByDescending { it.timestamp }
        )
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    // Updated addNote (although typically used in AddNoteViewModel, but good to have here if reused)
    fun addNote(title: String, text: String, color: Long, isPinned: Boolean) = viewModelScope.launch {
        repo.addNote(title, text, color, isPinned)
    }

    fun deleteNote(id: String) = viewModelScope.launch {
        repo.deleteNote(id)
    }
}
