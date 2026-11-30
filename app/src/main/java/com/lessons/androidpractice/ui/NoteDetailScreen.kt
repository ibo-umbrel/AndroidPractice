package com.lessons.androidpractice.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun NoteDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: NoteDetailViewModel = hiltViewModel()
)
{
    val note by viewModel.note.collectAsStateWithLifecycle()

    Column(modifier = modifier.padding(16.dp)) {
        Text("Note #${viewModel.noteId}", style = MaterialTheme.typography.labelMedium)
        Text(note?.title ?: "Loading...", style = MaterialTheme.typography.headlineSmall)
        Text(note?.body ?: "")
    }
}
