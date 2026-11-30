package com.lessons.androidpractice

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import java.net.URL
import kotlin.concurrent.thread

// INTERNET and ACCESS_NETWORK_STATE are normal permissions: the system grants them
// at install time from the manifest, so no runtime check or dialog is needed.

fun isOnline(context: Context): Boolean {
    val cm = context.getSystemService(ConnectivityManager::class.java)
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

@Composable
fun NetworkScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var online by remember { mutableStateOf(isOnline(context)) }
    var result by remember { mutableStateOf("") }

    // Re-read when coming back (e.g. after toggling airplane mode)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { online = isOnline(context) }

    Column(modifier.padding(16.dp)) {
        Text(if (online) "Online" else "Offline")
        Button(onClick = { online = isOnline(context) }) { Text("Refresh") }
        Button(onClick = {
            // Without the INTERNET line in the manifest this throws SecurityException
            thread {
                result = try {
                    URL("https://example.com").openConnection().apply { connect() }
                    "Network call OK"
                } catch (e: Exception) {
                    "${e.javaClass.simpleName}: ${e.message}"
                }
            }
        }) { Text("Test network call") }
        Text(result)
    }
}
