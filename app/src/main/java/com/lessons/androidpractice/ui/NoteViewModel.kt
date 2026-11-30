package com.lessons.androidpractice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lessons.androidpractice.data.AppDatabase
import com.lessons.androidpractice.data.Note
import com.lessons.androidpractice.data.NoteDao
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val MAX_TITLE_LENGTH = 100

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class NoteViewModel(private val noteDao: NoteDao) : ViewModel() {

    val searchQuery = MutableStateFlow("")

    val error = MutableStateFlow<String?>(null)

    // Waits 300 ms after typing stops, then runs one query
    val notes: StateFlow<List<Note>> = searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) noteDao.observeAll() else noteDao.search(query.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onSearchChange(query: String) {
        searchQuery.value = query
    }

    // Returns true when the note was accepted
    fun addNote(title: String): Boolean {
        val trimmed = title.trim()
        error.value = when {
            trimmed.isEmpty() -> "Title cannot be empty"
            trimmed.length > MAX_TITLE_LENGTH -> "Title is too long (max $MAX_TITLE_LENGTH)"
            else -> null
        }
        if (error.value != null) return false

        viewModelScope.launch { noteDao.insert(Note(title = trimmed)) }
        return true
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch { noteDao.delete(note) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY]!!
                NoteViewModel(AppDatabase.getInstance(application).noteDao())
            }
        }
    }
}
