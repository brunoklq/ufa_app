package com.example.ufa

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.ufa.data.LocationTracker
import com.example.ufa.data.PhotoStorage
import com.example.ufa.ui.theme.UfaTheme
import java.io.File

class PostRoomActivity : ComponentActivity() {

    companion object {
        // Key used to open this screen in EDIT mode (from My rooms)
        const val EXTRA_LISTING_ID = "listing_id"
    }

    private val viewModel: PostRoomViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        LocationTracker.refresh(this)   // fresh GPS position when posting

        setContent {
            UfaTheme {
                // Path of the file the camera is writing to (survives rotation)
                var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }

                // IMPLICIT Intent: TakePicture() = ACTION_IMAGE_CAPTURE
                val takePicture = rememberLauncherForActivityResult(
                    ActivityResultContracts.TakePicture()
                ) { success ->
                    val path = pendingPath
                    if (path != null) {
                        if (success) viewModel.addPhoto(path) else File(path).delete()
                    }
                    pendingPath = null
                }

                // Close the screen only AFTER the room was really saved
                LaunchedEffect(viewModel.published) {
                    if (viewModel.published) {
                        val message = if (viewModel.isEditing) "Changes saved" else "Room published!"
                        Toast.makeText(this@PostRoomActivity, message, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }

                PostRoomScreen(
                    viewModel = viewModel,
                    onBack = { finish() },
                    onTakePhoto = {
                        val file = PhotoStorage.newPhotoFile(this@PostRoomActivity)
                        pendingPath = file.absolutePath
                        try {
                            takePicture.launch(PhotoStorage.uriFor(this@PostRoomActivity, file))
                        } catch (e: ActivityNotFoundException) {
                            file.delete()
                            pendingPath = null
                            Toast.makeText(this@PostRoomActivity, "No camera app found", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}