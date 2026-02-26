package com.maxing.app.presentation

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.maxing.app.presentation.ui.MainScreen
import com.maxing.app.presentation.ui.SettingsScreen
import com.maxing.app.system.MaxingForegroundService
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                startMaxingService()
            }
        }

    private val screenState = MutableStateFlow("Main")

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent?.getStringExtra("navigate_to")?.let {
            screenState.value = it
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request notifications if needed, then start service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startMaxingService()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !android.provider.Settings.canDrawOverlays(this)) {
            val intent = Intent(
                android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                android.net.Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val currentScreenFallback by screenState.collectAsState()
                    var currentScreen by remember { 
                        mutableStateOf(intent.getStringExtra("navigate_to") ?: "Main") 
                    }

                    // Sync flow to state
                    LaunchedEffect(currentScreenFallback) {
                        currentScreen = currentScreenFallback
                    }

                    if (currentScreen == "Main") {
                        MainScreen(onNavigateToSettings = { currentScreen = "Settings" })
                    } else {
                        BackHandler {
                            currentScreen = "Main"
                            screenState.value = "Main"
                        }
                        SettingsScreen(onNavigateBack = { 
                            currentScreen = "Main" 
                            screenState.value = "Main"
                        })
                    }
                }
            }
        }
    }

    private fun startMaxingService() {
        val intent = Intent(this, MaxingForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
}
