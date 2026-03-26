package com.prod.match.presentation

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.prod.designkit.theme.AppTheme
import com.prod.match.navigation.RootScreen
import com.prod.notifications.navigation.PushNavigationCoordinator
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MainActivity : ComponentActivity(), KoinComponent {

    private val pushNavigationCoordinator by inject<PushNavigationCoordinator>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pushNavigationCoordinator.handleIntent(intent)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                RootScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pushNavigationCoordinator.handleIntent(intent)
    }
}