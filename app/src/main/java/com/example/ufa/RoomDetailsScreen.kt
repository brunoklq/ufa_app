package com.example.ufa

import android.R.attr.description
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.ui.theme.UfaBorder
import com.example.ufa.ui.theme.UfaPhoto
import com.example.ufa.ui.theme.UfaPrimarySoft
import com.example.ufa.ui.theme.UfaTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailsScreen(
    room: RoomListing,
    onBack: () -> Unit,
    onFavouriteClick: () -> Unit,
    onWhatsApp: () -> Unit,
    onEmail: () -> Unit,
    onDirections: () -> Unit
) {
    //var favourite by remember { mutableStateOf(room.favourite) }
    var selectedFilter by remember { mutableStateOf("All") }
    var showContactDialog by remember { mutableStateOf(false) }
    val photoFilters = listOf("All", "Bedroom", "Kitchen", "Bathroom")
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Action bar pinned to the bottom (Figma: "Action bar")
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDirections,
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Directions") }
                    Button(
                        onClick = { showContactDialog = true },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Contact") }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())   // the whole page scrolls
        ) {
            // ---- Photo header ----
            Box(Modifier.fillMaxWidth().height(250.dp).background(UfaPhoto)) {
                Icon(
                    painterResource(R.drawable.ic_image), contentDescription = null,
                    tint = muted, modifier = Modifier.size(44.dp).align(Alignment.Center)
                )
                CircleIconButton(
                    icon = R.drawable.ic_back, description = "Back", onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
                )
                CircleIconButton(
                    //icon = if (favourite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                    icon = if(room.favourite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                    description = "Favourite",
                    //onClick = { favourite = !favourite },
                    onClick = onFavouriteClick,
                    tint = if (room.favourite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                )
                PhotoTag(
                    text = if (selectedFilter == "All") room.roomType else selectedFilter,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                )
                PhotoTag("1 / 6", Modifier.align(Alignment.BottomEnd).padding(12.dp))
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ---- Photo filter chips (ML Kit will fill these later) ----
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    photoFilters.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                // ---- Title block ----
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("€${room.price}", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(" /week", fontSize = 14.sp, color = muted, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    Text(room.title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_pin), null, tint = muted, modifier = Modifier.size(16.dp))
                        Text(
                            "${room.distanceKm} km away  ·  Available from ${room.availableFrom}",
                            fontSize = 13.sp, color = muted
                        )
                    }
                }

                HorizontalDivider(color = UfaBorder)

                // ---- About ----
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("About this room", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(room.description, fontSize = 14.sp, color = muted, lineHeight = 20.sp)
                }

                // ---- Host card ----
                Card(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, UfaBorder),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val initials = room.hostName.split(" ")
                            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                            .take(2).joinToString("")
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(UfaPrimarySoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(initials, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text("Posted by ${room.hostName}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("Usually replies within 1 hour", fontSize = 12.sp, color = muted)
                        }
                    }
                }
            }
        }
    }

    // ---- Contact: ask which app to use ----
    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Contact ${room.hostName}") },
            text = { Text("How would you like to get in touch?") },
            confirmButton = {
                TextButton(onClick = { showContactDialog = false; onWhatsApp() }) { Text("WhatsApp") }
            },
            dismissButton = {
                TextButton(onClick = { showContactDialog = false; onEmail() }) { Text("Email") }
            }
        )
    }
}

// Round white button used on top of the photo
@Composable
private fun CircleIconButton(
    @DrawableRes icon: Int,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
    }
}

// Dark pill used for "Bedroom" and "1 / 6"
@Composable
private fun PhotoTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
            .background(Color(0xA6111827), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Preview(showBackground = true)
@Composable
fun RoomDetailsPreview() {
    UfaTheme { RoomDetailsScreen(sampleListings.first(), {}, {}, {}, {}, {}) }
}