package com.lessons.androidpractice.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lessons.androidpractice.data.Note
import com.lessons.androidpractice.data.NoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Hilt passes the SavedStateHandle that holds the navigation arguments
@HiltViewModel
class NoteDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NoteRepository
) : ViewModel()
{
    // Route argument from "note/{noteId}"
    val noteId: Long = checkNotNull(savedStateHandle["noteId"])

    private val _note = MutableStateFlow<Note?>(null)
    val note: StateFlow<Note?> = _note

    init
    {
        println("created NoteDetailViewModel")
        viewModelScope.launch { _note.value = repository.getNote(noteId) }
    }
}
