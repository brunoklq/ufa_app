package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.ui.components.RoomCard
import com.example.ufa.ui.theme.UfaTheme

private const val PRICE_LIMIT = 500f   // top of the slider = "any price"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    rooms: List<RoomListing>,
    locationLabel: String,
    onRoomClick: (RoomListing) -> Unit,
    onFavouriteClick: (RoomListing) -> Unit,
    modifier: Modifier = Modifier
) {
    // rememberSaveable: search and filters survive rotation
    var query by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    val filters = listOf("All", "Under €200", "€200–€300")

    // Filter sheet state
    var showFilters by remember { mutableStateOf(false) }
    var maxPrice by rememberSaveable { mutableFloatStateOf(PRICE_LIMIT) }
    var selectedType by rememberSaveable { mutableStateOf<String?>(null) }   // null = any type

    // Filter by price chips + search + filter sheet, then sort by distance (as in the proposal)
    val visibleRooms = rooms
        .filter {
            when (selectedFilter) {
                "Under €200" -> it.price < 200
                "€200–€300" -> it.price in 200..300
                else -> true
            }
        }
        .filter { it.title.contains(query, ignoreCase = true) }
        .filter { maxPrice >= PRICE_LIMIT || it.price <= maxPrice }
        .filter { room ->
            selectedType == null ||
                    room.roomType == selectedType ||
                    room.photos.any { it.roomType == selectedType }
        }
        .sortedBy { it.distanceKm }

    val filtersActive = maxPrice < PRICE_LIMIT || selectedType != null

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: location
        Column {
            Text("Your location", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(
                    painterResource(R.drawable.ic_pin), contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)
                )
                Text(locationLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Search + filter button
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search area or college…") },
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.weight(1f)
            )
            BadgedBox(badge = { if (filtersActive) Badge() }) {   // small dot when filters are on
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable { showFilters = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painterResource(R.drawable.ic_filter), contentDescription = "Filter",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // Price filter chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                FilterChip(
                    selected = filter == selectedFilter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Rooms near you", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Sorted by distance", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        if (visibleRooms.isEmpty()) {
            // Empty state
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    "No rooms match your search.\nTry changing the filters.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            // Grid of rooms
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 88.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(visibleRooms, key = { it.id }) { room ->
                    RoomCard(
                        room = room,
                        onClick = { onRoomClick(room) },
                        onFavouriteClick = { onFavouriteClick(room) }
                    )
                }
            }
        }
    }

    // ---- Filter bottom sheet ----
    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(
                Modifier
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Filters", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                // Max price
                Text(
                    if (maxPrice >= PRICE_LIMIT) "Max price: any" else "Max price: €${maxPrice.toInt()}/week",
                    fontWeight = FontWeight.Medium
                )
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 50f..PRICE_LIMIT,
                    steps = 8   // 50, 100, 150 … 500
                )

                // Room type
                Text("Room type", fontWeight = FontWeight.Medium)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf<String?>(null) + ROOM_TYPES).forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type ?: "Any") }
                        )
                    }
                }

                // Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { maxPrice = PRICE_LIMIT; selectedType = null },
                        modifier = Modifier.weight(1f)
                    ) { Text("Reset") }
                    Button(
                        onClick = { showFilters = false },
                        modifier = Modifier.weight(1f)
                    ) { Text("Show ${visibleRooms.size} rooms") }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    UfaTheme {
        HomeScreen(
            rooms = sampleListings,
            locationLabel = "Rathmines, Dublin 6",
            onRoomClick = { },
            onFavouriteClick = { }
        )
    }
}