package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.example.ufa.data.LocationTracker
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostRoomScreen(
    viewModel: PostRoomViewModel,
    onBack: () -> Unit,
    onTakePhoto: () -> Unit
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val here by LocationTracker.location.collectAsStateWithLifecycle()
    val primary = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.isEditing) "Edit room" else "Post a room", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)) {
                    viewModel.error?.let {
                        Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 8.dp))
                    }
                    Button(
                        onClick = viewModel::publish,
                        enabled = !viewModel.isSaving,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(
                        when {
                            viewModel.isSaving -> "Saving…"
                            viewModel.isEditing -> "Save changes"
                            else -> "Publish"
                        }
                    )}
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- Photos ----
            Text("Photos", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(1.dp, primary, RoundedCornerShape(12.dp))
                    .clickable(onClick = onTakePhoto),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(painterResource(R.drawable.ic_camera), null, tint = primary, modifier = Modifier.size(32.dp))
                    Text("Take photo", color = primary, fontWeight = FontWeight.Medium)
                    Text("One per room. The room type is detected automatically", fontSize = 12.sp, color = muted)
                }
            }
            if (viewModel.photos.isNotEmpty()) {
                Text(
                    "Tap a tag to change the room type if the detection is wrong.",
                    fontSize = 12.sp, color = muted
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(viewModel.photos, key = { _, photo -> photo.filePath }) { index, photo ->
                        PhotoThumb(
                            photo = photo,
                            onTypeChange = { viewModel.setPhotoType(index, it) },
                            onRemove = { viewModel.removePhoto(index) }
                        )
                    }
                }
            }

            // ---- Details ----
            Text("Details", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = viewModel.title, onValueChange = { viewModel.title = it },
                label = { Text("Title") }, placeholder = { Text("Double room · Rathmines") },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = viewModel.price, onValueChange = { viewModel.price = it },
                    label = { Text("€ per week") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.availableFrom, onValueChange = { viewModel.availableFrom = it },
                    label = { Text("Available from") }, placeholder = { Text("1 Jan") },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            OutlinedTextField(
                value = viewModel.description, onValueChange = { viewModel.description = it },
                label = { Text("Description") }, minLines = 3, modifier = Modifier.fillMaxWidth()
            )

            // ---- Contact ----
            Text("Contact", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = viewModel.hostName, onValueChange = { viewModel.hostName = it },
                label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.hostPhone, onValueChange = { viewModel.hostPhone = it },
                label = { Text("WhatsApp number") },
                supportingText = { Text("With country code, e.g. +353 87 123 4567") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.hostEmail, onValueChange = { viewModel.hostEmail = it },
                label = { Text("Email (optional)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            // ---- Location ----
            Text("Location", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = viewModel.address, onValueChange = { viewModel.address = it },
                label = { Text("Address (optional)") },
                placeholder = { Text("12 Rathmines Rd, Dublin 6") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_pin), contentDescription = null) },
                supportingText = {
                    Text(
                        if (viewModel.isEditing) "Leave empty to keep the room where it is"
                        else "Leave empty to use your current location"
                    )
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(painterResource(R.drawable.ic_pin), null, tint = muted, modifier = Modifier.size(16.dp))
                Text(
                    when {
                        viewModel.address.isNotBlank() -> "Location: the address above"
                        viewModel.isEditing -> "Location: stays where the room was posted"
                        else -> here?.let { "Location: ${it.label} (your current position)" }
                            ?: "Location: Griffith College (turn on location or type an address)"
                    },
                    fontSize = 12.sp, color = muted
                )
            }
        }
    }
}

// One photo with its room-type tag (tap to change) and a remove button
@Composable
private fun PhotoThumb(photo: PhotoDraft, onTypeChange: (String) -> Unit, onRemove: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    val tagBg = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.65f)
    val onTag = MaterialTheme.colorScheme.inverseOnSurface

    Box(Modifier.size(120.dp).clip(RoundedCornerShape(12.dp))) {
        AsyncImage(
            model = File(photo.filePath),
            contentDescription = photo.roomType,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd).padding(6.dp).size(24.dp)
                .clip(CircleShape).background(tagBg).clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) { Text("✕", color = onTag, fontSize = 12.sp) }

        Box(Modifier.align(Alignment.BottomStart).padding(6.dp)) {
            if (photo.isClassifying) {
                // ML Kit is still working on this photo
                Row(
                    modifier = Modifier
                        .background(tagBg, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CircularProgressIndicator(color = onTag, strokeWidth = 1.5.dp, modifier = Modifier.size(10.dp))
                    Text("Detecting…", color = onTag, fontSize = 11.sp)
                }
            } else {
                // ✨ = detected by ML Kit; no star = chosen by the user
                Text(
                    (if (photo.autoDetected) "✨ " else "") + "${photo.roomType} ▾",
                    color = onTag, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .background(tagBg, RoundedCornerShape(50))
                        .clickable { menuOpen = true }
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                ROOM_TYPES.forEach { type ->
                    DropdownMenuItem(text = { Text(type) }, onClick = { onTypeChange(type); menuOpen = false })
                }
            }
        }
    }
}