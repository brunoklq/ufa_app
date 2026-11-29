package com.example.ufa

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.ufa.ui.theme.UfaBorder
import com.example.ufa.ui.theme.UfaPhoto
import com.example.ufa.ui.theme.UfaPrimarySoft
import com.example.ufa.ui.theme.UfaTheme
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailsScreen(
    room: RoomListing,
    onBack: () -> Unit,
    onFavouriteClick: () -> Unit,
    onWhatsApp: () -> Unit,
    onEmail: () -> Unit,
    onDirections: () -> Unit,
    onWalk: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showContactDialog by remember { mutableStateOf(false) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    // Filters = "All" + only the room types this room actually has
    val photoTypes = room.photos.map { it.roomType }.distinct()
    val filteredPhotos =
        if (selectedFilter == "All") room.photos
        else room.photos.filter { it.roomType == selectedFilter }

    // Swipeable gallery; the page count follows the filter
    val pagerState = rememberPagerState { filteredPhotos.size }
    LaunchedEffect(selectedFilter) { pagerState.scrollToPage(0) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                .verticalScroll(rememberScrollState())
        ) {
            // ---- Photo gallery ----
            Box(Modifier.fillMaxWidth().height(250.dp).background(UfaPhoto)) {
                if (filteredPhotos.isEmpty()) {
                    Icon(
                        painterResource(R.drawable.ic_image), contentDescription = null,
                        tint = muted, modifier = Modifier.size(44.dp).align(Alignment.Center)
                    )
                } else {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        AsyncImage(
                            model = File(filteredPhotos[page].filePath),
                            contentDescription = filteredPhotos[page].roomType,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                CircleIconButton(
                    icon = R.drawable.ic_back, description = "Back", onClick = onBack,
                    modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
                )
                CircleIconButton(
                    icon = if (room.favourite) R.drawable.ic_heart_filled else R.drawable.ic_heart,
                    description = "Favourite",
                    onClick = onFavouriteClick,
                    tint = if (room.favourite) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                )
                PhotoTag(
                    text = filteredPhotos.getOrNull(pagerState.currentPage)?.roomType ?: room.roomType,
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)
                )
                if (filteredPhotos.isNotEmpty()) {
                    PhotoTag(
                        "${pagerState.currentPage + 1} / ${filteredPhotos.size}",
                        Modifier.align(Alignment.BottomEnd).padding(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ---- Photo filter chips (only when the room has photos) ----
                if (room.photos.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("All") + photoTypes).forEach { filter ->
                            val count =
                                if (filter == "All") room.photos.size
                                else room.photos.count { it.roomType == filter }
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text("$filter ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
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
                    OutlinedButton(
                        onClick = onWalk,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(painterResource(R.drawable.ic_navigation), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Walk to this room")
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
    UfaTheme { RoomDetailsScreen(sampleListings.first(), {}, {}, {}, {}, {}, {}) }
}