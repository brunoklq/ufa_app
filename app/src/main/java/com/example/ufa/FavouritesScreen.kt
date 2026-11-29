package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ufa.ui.theme.UfaTheme
import java.io.File

@Composable
fun FavouritesScreen(
    rooms: List<RoomListing>,
    onRoomClick: (RoomListing) -> Unit,
    onRemove: (RoomListing) -> Unit,
    modifier: Modifier = Modifier
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text(
            "Favourites", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        if (rooms.isEmpty()) {
            // Empty state: tell the user what to do
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_heart), null, tint = muted, modifier = Modifier.size(40.dp))
                    Text("No favourites yet", fontWeight = FontWeight.Medium)
                    Text("Tap ♥ on a room to save it here", color = muted, fontSize = 13.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(rooms, key = { it.id }) { room ->
                    FavouriteRow(
                        room = room,
                        onClick = { onRoomClick(room) },
                        onRemove = { onRemove(room) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FavouriteRow(room: RoomListing, onClick: () -> Unit, onRemove: () -> Unit) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Thumbnail
            Box(
                Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)).background(UfaPhoto),
                contentAlignment = Alignment.Center
            ) {
                val cover = room.coverPhoto
                if (cover != null) {
                    AsyncImage(
                        model = File(cover), contentDescription = room.title,
                        contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(painterResource(R.drawable.ic_image), null, tint = muted, modifier = Modifier.size(24.dp))
                }
            }

            // Text
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("€${room.price}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("/week", fontSize = 12.sp, color = muted)
                }
                Text(room.title, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${room.distanceKm} km away", fontSize = 12.sp, color = muted)
            }

            // Remove from favourites
            IconButton(onClick = onRemove) {
                Icon(
                    painterResource(R.drawable.ic_heart_filled),
                    contentDescription = "Remove from favourites",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FavouritesPreview() {
    UfaTheme { FavouritesScreen(sampleListings.take(3), {}, {}) }
}