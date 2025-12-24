package com.example.officemind.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.data.repository.NotesRepository
import com.example.officemind.domain.models.Note
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repo: NotesRepository
) : ViewModel() {

    val notes = repo.getNotes() // Flow<List<Note>>

    fun addNote(title: String, text: String) = viewModelScope.launch {
        repo.addNote(
            title = title,
            text = text
        )
    }

    fun deleteNote(id: String) = viewModelScope.launch {
        repo.deleteNote(id)
    }
}
