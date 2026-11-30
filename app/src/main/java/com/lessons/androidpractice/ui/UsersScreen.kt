package com.lessons.androidpractice.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

private const val MAX_TRIES = 3

@Composable
fun UsersScreen(modifier: Modifier = Modifier, vm: UsersViewModel = hiltViewModel())
{
    val state by vm.state.collectAsState()
    val failedTries by vm.failedTries.collectAsState()
    val selectedLogin by vm.selectedLogin.collectAsState()
    val details by vm.details.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        vm.load()
    }

    Column(modifier = modifier.padding(16.dp)) {
        // Debug button: this login does not exist, so GitHub answers 404
        Button(onClick = { vm.loadUser("no-such-login-xyz") }) {
            Text("Debug: load unknown user")
        }
        if (selectedLogin == "no-such-login-xyz")
        {
            Text(details ?: "")
        }

        when (val current = state)
        {
            is UiState.Loading -> CircularProgressIndicator()

            is UiState.Error ->
            {
                Text(current.message)
                Text("Failed tries: $failedTries")
                if (failedTries < MAX_TRIES)
                {
                    Button(onClick = { vm.load() }) {
                        Text("Retry")
                    }
                }
                else
                {
                    Button(onClick = { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }) {
                        Text("Open Wi-Fi settings")
                    }
                    // Lets the user try again after turning the network back on
                    Button(onClick = { vm.load() }) {
                        Text("Reload")
                    }
                }
            }

            is UiState.Success -> LazyColumn {
                items(current.users, key = { it.id }) { user ->
                    Column(
                        modifier = Modifier
                            .clickable { vm.loadUser(user.login) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(user.login)
                        if (user.login == selectedLogin)
                        {
                            Text(details ?: "")
                        }
                    }
                }
            }
        }
    }
}
