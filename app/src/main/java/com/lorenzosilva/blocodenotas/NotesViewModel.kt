package com.lorenzosilva.blocodenotas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lorenzosilva.blocodenotas.data.Note
import com.lorenzosilva.blocodenotas.data.NotesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {
    val notes = repository.observeNotes().stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )

    fun save(note: Note, onSaved: (Long) -> Unit = {}) {
        viewModelScope.launch {
            onSaved(repository.save(note))
        }
    }

    fun delete(note: Note) {
        viewModelScope.launch { repository.delete(note) }
    }
}
