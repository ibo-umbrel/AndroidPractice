package com.lessons.androidpractice.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun EditTitleScreen(viewModel: DraftViewModel, onNext: () -> Unit)
{
    val title by viewModel.title.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Step 1: title")
        OutlinedTextField(
            value = title,
            onValueChange = { viewModel.title.value = it },
            label = { Text("Draft title") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = onNext) { Text("Next") }
    }
}

@Composable
fun EditBodyScreen(viewModel: DraftViewModel, onDone: () -> Unit)
{
    val title by viewModel.title.collectAsStateWithLifecycle()
    val body by viewModel.body.collectAsStateWithLifecycle()

    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Step 2: body for \"$title\"")
        OutlinedTextField(
            value = body,
            onValueChange = { viewModel.body.value = it },
            label = { Text("Draft body") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = {
            viewModel.save()
            onDone()
        }) { Text("Save") }
    }
}
