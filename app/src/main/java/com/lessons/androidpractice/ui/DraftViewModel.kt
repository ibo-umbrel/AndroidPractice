package com.lessons.androidpractice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lessons.androidpractice.data.NoteRepository
import com.lessons.androidpractice.logging.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// Shared by EditTitle and EditBody: it lives as long as the "edit" navigation graph
@HiltViewModel
class DraftViewModel @Inject constructor(
    private val repository: NoteRepository,
    private val logger: Logger
) : ViewModel()
{
    val title = MutableStateFlow("")
    val body = MutableStateFlow("")

    init
    {
        logger.log("DraftViewModel created")
    }

    fun save()
    {
        val trimmed = title.value.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch { repository.addNote(trimmed, body.value) }
    }

    override fun onCleared()
    {
        logger.log("DraftViewModel onCleared")
    }
}
