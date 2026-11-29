package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ufa.ui.theme.UfaPhoto
import com.example.ufa.ui.theme.UfaPrimarySoft
import com.example.ufa.ui.theme.UfaTheme
import java.io.File

@Composable
fun MyRoomsScreen(
    rooms: List<RoomListing>,
    onRoomClick: (RoomListing) -> Unit,
    onEdit: (RoomListing) -> Unit,
    onToggleRented: (RoomListing) -> Unit,
    onDelete: (RoomListing) -> Unit,
    onPostRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    var roomToDelete by remember { mutableStateOf<RoomListing?>(null) }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text("My rooms", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 16.dp))

        if (rooms.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(painterResource(R.drawable.ic_rooms), null, tint = muted, modifier = Modifier.size(40.dp))
                    Text("You haven't posted any rooms yet", fontWeight = FontWeight.Medium)
                    Button(onClick = onPostRoom, shape = RoundedCornerShape(12.dp)) { Text("Post a room") }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
                items(rooms, key = { it.id }) { room ->
                    MyRoomRow(
                        room = room,
                        onClick = { onRoomClick(room) },
                        onEdit = { onEdit(room) },
                        onToggleRented = { onToggleRented(room) },
                        onDelete = { roomToDelete = room }      // ask first
                    )
                }
            }
        }
    }

    // Confirmation before deleting (it can't be undone)
    roomToDelete?.let { room ->
        AlertDialog(
            onDismissRequest = { roomToDelete = null },
            title = { Text("Delete this room?") },
            text = { Text("\"${room.title}\" and its photos will be deleted. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { onDelete(room); roomToDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { roomToDelete = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyRoomRow(
    room: RoomListing,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleRented: () -> Unit,
    onDelete: () -> Unit
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Thumbnail (faded when rented)
                Box(
                    Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(UfaPhoto)
                        .alpha(if (room.isRented) 0.5f else 1f),
                    contentAlignment = Alignment.Center
                ) {
                    val cover = room.coverPhoto
                    if (cover != null) {
                        AsyncImage(File(cover), room.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Icon(painterResource(R.drawable.ic_image), null, tint = muted, modifier = Modifier.size(24.dp))
                    }
                }

                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("€${room.price}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("/week", fontSize = 12.sp, color = muted)
                    }
                    Text(room.title, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${room.photos.size} photos", fontSize = 12.sp, color = muted)
                }

                // Status badge
                Text(
                    if (room.isRented) "Rented" else "Available",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (room.isRented) muted else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .background(
                            if (room.isRented) MaterialTheme.colorScheme.surfaceVariant else UfaPrimarySoft,
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Actions: Edit · Mark as rented · Delete
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onToggleRented) {
                    Text(if (room.isRented) "Mark available" else "Mark as rented")
                }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyRoomsPreview() {
    UfaTheme {
        MyRoomsScreen(
            rooms = listOf(sampleListings[0], sampleListings[1].copy(status = "rented")),
            onRoomClick = {}, onEdit = {}, onToggleRented = {}, onDelete = {}, onPostRoom = {}
        )
    }
}