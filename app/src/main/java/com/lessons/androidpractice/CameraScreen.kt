package com.lessons.androidpractice

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

fun Context.hasPermission(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

fun openAppSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    )
}

@Composable
fun CameraScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = context as Activity
    val permission = Manifest.permission.CAMERA

    // Below API 23 runtime permissions are granted at install time -> no request code needed
    val needsRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M

    var granted by remember { mutableStateOf(context.hasPermission(permission)) }
    var rationale by remember { mutableStateOf(false) }
    var askedBefore by rememberSaveable { mutableStateOf(false) }

    fun refresh() {
        granted = context.hasPermission(permission)
        rationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        askedBefore = true
        refresh()
    }

    // Re-check on return from Settings (and "Only this time" revocation)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresh() }

    if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
        Text("This device has no camera", modifier.padding(16.dp))
        return
    }

    Column(modifier.padding(16.dp)) {
        when {
            granted || !needsRequest -> Text("Camera permission granted ✅")

            rationale -> {
                Text("We need the camera to take photos. Please allow it.")
                Button(onClick = { launcher.launch(permission) }) { Text("Allow camera") }
            }

            // Denied twice: the dialog will not show anymore
            askedBefore -> {
                Text("Camera permission denied permanently.")
                Button(onClick = { openAppSettings(context) }) { Text("Open Settings") }
            }

            else -> {
                Text("No camera permission yet.")
                Button(onClick = { launcher.launch(permission) }) { Text("Request camera") }
            }
        }
    }
}
