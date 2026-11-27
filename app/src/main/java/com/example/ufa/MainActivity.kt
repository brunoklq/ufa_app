package com.example.ufa

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.core.content.ContextCompat.startActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.ufa.data.UfaRepository
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ufa.ui.components.ComingSoon
import com.example.ufa.ui.components.UfaBottomBar
import com.example.ufa.ui.components.UfaTab
import com.example.ufa.ui.theme.UfaTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //lifecycleScope.launch { UfaRepository.getInstance(this@MainActivity).seedIfEmpty() }
        enableEdgeToEdge()
        setContent {
            UfaTheme {
                MainScreen(
                    // Explicit Intent: we name the exact Activity to open
                    onPostRoom = { startActivity(Intent(this, PostRoomActivity::class.java)) },

                    onRoomClick = {room -> val intent = Intent(this, RoomDetailsActivity::class.java)
                    intent.putExtra(RoomDetailsActivity.EXTRA_ROOM_ID,room.id)
                    startActivity(intent)
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreen(onPostRoom: () -> Unit, onRoomClick: (RoomListing) -> Unit) {
    // Which tab is open. rememberSaveable keeps it when the phone rotates.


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
                HomeScreen(rooms = rooms, onRoomClick, onFavouriteClick = homeViewModel::toggleFavourite, modifier = contentModifier)
            }
            UfaTab.FAVOURITES -> ComingSoon("Favourites", contentModifier)
            UfaTab.MY_ROOMS -> ComingSoon("My rooms", contentModifier)
            UfaTab.PROFILE -> ComingSoon("Profile", contentModifier)
        }
    }
}