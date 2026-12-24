package com.example.shiftly

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.shiftly.notifications.ShiftlyNotificationHelper
import com.example.shiftly.ui.navigation.MainAppScreen

class MainActivity : ComponentActivity() {
    private var pendingDeepLinkRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pendingDeepLinkRoute = intent?.getStringExtra(ShiftlyNotificationHelper.EXTRA_TARGET_ROUTE)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            MainAppScreen(
                pendingDeepLinkRoute = pendingDeepLinkRoute,
                onConsumeDeepLinkRoute = { pendingDeepLinkRoute = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.getStringExtra(ShiftlyNotificationHelper.EXTRA_TARGET_ROUTE)?.let { route ->
            pendingDeepLinkRoute = route
        }
    }
}
