package com.example.ufa

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ufa.sensors.ComfortModeHost
import com.example.ufa.ui.theme.UfaTheme

class WalkToRoomActivity : ComponentActivity() {

    // Same ViewModel as Room details: it reads RoomDetailsActivity.EXTRA_ROOM_ID from the Intent
    private val viewModel: RoomDetailsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Keep the screen on while walking (Pocket lock protects it in a pocket)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContent {
            UfaTheme {
                ComfortModeHost {
                    // Runtime permission for the step sensor (Android 10+)
                    var canUseStepDetector by remember { mutableStateOf(hasActivityPermission()) }
                    val permissionLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.RequestPermission()
                    ) { granted -> canUseStepDetector = granted }

                    LaunchedEffect(Unit) {
                        if (!canUseStepDetector) {
                            permissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                        }
                    }

                    val room by viewModel.room.collectAsStateWithLifecycle()
                    val current = room
                    if (current == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        WalkToRoomScreen(
                            room = current,
                            canUseStepDetector = canUseStepDetector,
                            onBack = { finish() }
                        )
                    }
                }
            }
        }
    }

    private fun hasActivityPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||     // before Android 10 no permission needed
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION) ==
                PackageManager.PERMISSION_GRANTED
}