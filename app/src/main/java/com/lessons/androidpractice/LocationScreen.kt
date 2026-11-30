package com.lessons.androidpractice

import android.Manifest
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

fun locationState(fine: Boolean, coarse: Boolean) = when {
    fine -> "precise"
    coarse -> "approximate"
    else -> "none"
}

fun currentLocationState(context: Context) = locationState(
    context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION),
    context.hasPermission(Manifest.permission.ACCESS_COARSE_LOCATION),
)

@Composable
fun LocationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(currentLocationState(context)) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result: Map<String, Boolean> ->
        state = locationState(
            result[Manifest.permission.ACCESS_FINE_LOCATION] == true,
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true,
        )
    }

    // "Only this time" can be revoked while we are in the background -> re-check on resume
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { state = currentLocationState(context) }

    Column(modifier.padding(16.dp)) {
        Text("Location permission: $state")
        if (state != "precise") {
            Button(onClick = {
                launcher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                )
            }) { Text("Request location") }
        }
    }
}
