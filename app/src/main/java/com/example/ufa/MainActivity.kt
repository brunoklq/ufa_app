package com.example.ufa

import android.content.Intent
import android.os.Bundle
import com.example.ufa.data.Session
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.ufa.data.UfaRepository
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ufa.data.LocationTracker
import com.example.ufa.ui.components.ComingSoon
import com.example.ufa.ui.components.UfaBottomBar
import com.example.ufa.ui.components.UfaTab
import com.example.ufa.ui.theme.UfaTheme
import kotlinx.coroutines.launch
import android.Manifest
import com.example.ufa.sensors.ComfortModeHost
import com.example.ufa.sensors.ComfortPrefs


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //lifecycleScope.launch { UfaRepository.getInstance(this@MainActivity).seedIfEmpty() }
        enableEdgeToEdge()
        setContent {
            UfaTheme {
                ComfortModeHost {
                    MainScreen(
                        // Explicit Intent: we name the exact Activity to open
                        onPostRoom = { startActivity(Intent(this, PostRoomActivity::class.java)) },

                        onRoomClick = { room ->
                            val intent = Intent(this, RoomDetailsActivity::class.java)
                            intent.putExtra(RoomDetailsActivity.EXTRA_ROOM_ID, room.id)
                            startActivity(intent)
                        },
                        onLogout = {
                            Session(this).userId = null
                            val intent = Intent(
                                this,
                                LoginActivity::class.java
                            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                            startActivity(intent)
                        },

                        onEditRoom = { room ->
                            // Explicit Intent + data: open Post a room in EDIT mode for this room
                            val intent = Intent(this, PostRoomActivity::class.java)
                            intent.putExtra(PostRoomActivity.EXTRA_LISTING_ID, room.id)
                            startActivity(intent)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(onPostRoom: () -> Unit, onRoomClick: (RoomListing) -> Unit, onEditRoom: (RoomListing) -> Unit, onLogout: () -> Unit) {
    // Which tab is open. rememberSaveable keeps it when the phone rotates.

    val context = LocalContext.current
    val here by LocationTracker.location.collectAsStateWithLifecycle()

// Runtime permission: Android shows the "Allow location?" dialog
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) LocationTracker.refresh(context)
    }

// Runs once when the screen opens
    LaunchedEffect(Unit) {
        if (LocationTracker.hasPermission(context)) {
            LocationTracker.refresh(context)
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    val locationLabel = here?.label
        ?: if (LocationTracker.hasPermission(context)) "Finding your location…"
        else "Griffith College · location off"


    var selectedTab by rememberSaveable { mutableStateOf(UfaTab.HOME) }

    Scaffold(
        bottomBar = {
            UfaBottomBar(selected = selectedTab, onSelect = { selectedTab = it })
        },
        floatingActionButton = {
            if (selectedTab == UfaTab.HOME) {
                ExtendedFloatingActionButton(
                    onClick = onPostRoom,
                    icon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null) },
                    text = { Text("Post a room") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    ) { innerPadding ->
        // innerPadding = space taken by the status bar and the bottom bar
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            //UfaTab.HOME -> HomeScreen(onRoomClick = onRoomClick, modifier = contentModifier)
            UfaTab.HOME -> {
                val homeViewModel: HomeViewModel = viewModel()
                val rooms by homeViewModel.rooms.collectAsStateWithLifecycle()
                HomeScreen(rooms = rooms, locationLabel= locationLabel, onRoomClick = onRoomClick, onFavouriteClick = homeViewModel::toggleFavourite, modifier = contentModifier)
            }
            UfaTab.FAVOURITES -> {
                val favouritesViewModel: FavouritesViewModel = viewModel()
                val favourites by favouritesViewModel.rooms.collectAsStateWithLifecycle()
                FavouritesScreen(
                    rooms = favourites,
                    onRoomClick = onRoomClick,          // same explicit Intent as Home → Room details
                    onRemove = favouritesViewModel::remove,
                    modifier = contentModifier
                )
            }
            UfaTab.MY_ROOMS -> {
                val myRoomsViewModel: MyRoomsViewModel = viewModel()
                val myRooms by myRoomsViewModel.rooms.collectAsStateWithLifecycle()
                MyRoomsScreen(
                    rooms = myRooms,
                    onRoomClick = onRoomClick,
                    onEdit = onEditRoom,
                    onToggleRented = myRoomsViewModel::toggleRented,
                    onDelete = myRoomsViewModel::delete,
                    onPostRoom = onPostRoom,
                    modifier = contentModifier
                )
            }
            UfaTab.PROFILE -> {
                val profileViewModel: ProfileViewModel = viewModel()
                ProfileScreen(
                    user = profileViewModel.user,
                    comfortEnabled = ComfortPrefs.enabled,
                    onComfortChange = { ComfortPrefs.setEnabled(context, it) },
                    onLogout = onLogout,
                    modifier = contentModifier
                )
            }
        }
    }
}