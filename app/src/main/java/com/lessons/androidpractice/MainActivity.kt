package com.lessons.androidpractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.lessons.androidpractice.ui.theme.AndroidPracticeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidPracticeTheme {
                PermissionsLabApp()
            }
        }
    }
}

enum class Screen(val label: String, val icon: Int) {
    NETWORK("Network", R.drawable.ic_home),
    CAMERA("Camera", R.drawable.ic_favorite),
    OVERLAY("Overlay", R.drawable.ic_account_box),
    LOCATION("Location", R.drawable.ic_home),
    NOTIFY("Notify", R.drawable.ic_favorite),
}

@Composable
fun PermissionsLabApp() {
    var current by rememberSaveable { mutableStateOf(Screen.NETWORK) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            Screen.entries.forEach {
                item(
                    icon = { Icon(painterResource(it.icon), contentDescription = it.label) },
                    label = { Text(it.label) },
                    selected = it == current,
                    onClick = { current = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { padding ->
            val m = Modifier.padding(padding)
            when (current) {
                Screen.NETWORK -> NetworkScreen(m)
                Screen.CAMERA -> CameraScreen(m)
                Screen.OVERLAY -> OverlayScreen(m)
                Screen.LOCATION -> LocationScreen(m)
                Screen.NOTIFY -> NotificationScreen(m)
            }
        }
    }
}
