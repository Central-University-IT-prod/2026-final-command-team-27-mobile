package com.prod.notifications.permission

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.edit

class PushPermissionTracker(
    private val prefs: SharedPreferences,
) {

    fun shouldRequestPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false

        val isGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

        val wasAlreadyRequested = prefs.getBoolean(
            KEY_ALREADY_REQUESTED,
            false,
        )

        return !isGranted && !wasAlreadyRequested
    }

    fun markRequested() {
        prefs.edit { putBoolean(KEY_ALREADY_REQUESTED, true) }
    }

    private companion object {
        const val KEY_ALREADY_REQUESTED = "notifications_permission_requested"
    }
}
