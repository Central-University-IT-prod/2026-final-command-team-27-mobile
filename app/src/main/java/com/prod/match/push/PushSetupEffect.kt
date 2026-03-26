package com.prod.match.push

import android.Manifest
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.prod.notifications.permission.PushPermissionTracker
import com.prod.notifications.sync.PushBootstrapper
import org.koin.compose.koinInject

private const val TAG = "PushSetupEffect"

@Composable
fun PushSetupEffect(
    bootstrapper: PushBootstrapper = koinInject(),
    permissionTracker: PushPermissionTracker = koinInject(),
) {
    Log.d(TAG, "PushSetupEffect: composing")
    RequestNotificationPermission(permissionTracker)
    BootstrapPushToken(bootstrapper)
}

@Composable
private fun RequestNotificationPermission(tracker: PushPermissionTracker) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Log.d(TAG, "RequestNotificationPermission: API < 33, permission not needed")
        return
    }

    val context = LocalContext.current
    val shouldRequest = remember { tracker.shouldRequestPermission(context) }
    Log.d(TAG, "RequestNotificationPermission: shouldRequest=$shouldRequest")

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.d(TAG, "RequestNotificationPermission: result granted=$granted")
        tracker.markRequested()
    }

    LaunchedEffect(shouldRequest) {
        if (shouldRequest) {
            Log.d(TAG, "RequestNotificationPermission: launching permission request")
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

@Composable
private fun BootstrapPushToken(bootstrapper: PushBootstrapper) {
    LaunchedEffect(Unit) {
        Log.d(TAG, "BootstrapPushToken: starting initialization")
        bootstrapper.initialize()
        Log.d(TAG, "BootstrapPushToken: initialization complete")
    }
}
