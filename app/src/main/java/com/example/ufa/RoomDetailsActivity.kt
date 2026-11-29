package com.example.ufa

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ufa.ui.theme.UfaTheme

import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ufa.sensors.ComfortModeHost


class RoomDetailsActivity : ComponentActivity() {

    companion object {
        // The "label" used to put/get the room ID in the Intent
        const val EXTRA_ROOM_ID = "room_id"
    }

    private val viewModel: RoomDetailsViewModel by viewModels ()


    /*
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Read the ID that Home put into the explicit Intent

        val roomId = intent.getIntExtra(EXTRA_ROOM_ID, -1)
        val room = sampleListings.find { it.id == roomId }
        if (room == null) {
            Toast.makeText(this, "Room not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setContent {
            UfaTheme {
                RoomDetailsScreen(
                    room = room,
                    onBack = { finish() },
                    onWhatsApp = { openWhatsApp(room) },
                    onEmail = { openEmail(room) },
                    onDirections = { openDirections(room) }
                )
            }
        }
    }
*/
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            UfaTheme {
                ComfortModeHost {
                    val room by viewModel.room.collectAsStateWithLifecycle()
                    val current = room

                    if (current == null) {
                        // While the database loads the room
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        RoomDetailsScreen(
                            room = current,
                            onBack = { finish() },
                            onFavouriteClick = viewModel::toggleFavourite,
                            onWhatsApp = { openWhatsApp(current) },
                            onEmail = { openEmail(current) },
                            onDirections = { openDirections(current) },
                            onWalk = {
                                // Explicit Intent + data: open the walking guide for THIS room
                                val intent = Intent(this@RoomDetailsActivity, WalkToRoomActivity::class.java)
                                intent.putExtra(EXTRA_ROOM_ID, current.id)
                                startActivity(intent)
                            }
                        )
                    }
                }
            }
        }
    }


    private fun messageFor(room: RoomListing) =
        "Hi ${room.hostName}, I saw your room \"${room.title}\" on UFA. Is it still available?"

    // IMPLICIT Intent: "view this link". wa.me opens WhatsApp, or the browser if WhatsApp isn't installed
    private fun openWhatsApp(room: RoomListing) {
        val uri = Uri.parse("https://wa.me/${room.hostPhone}?text=${Uri.encode(messageFor(room))}")
        safeStart(Intent(Intent.ACTION_VIEW, uri), "No app found to open WhatsApp")
    }

    // IMPLICIT Intent: "send an email". Android shows the email apps
    private fun openEmail(room: RoomListing) {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${room.hostEmail}")).apply {
            putExtra(Intent.EXTRA_SUBJECT, "UFA – ${room.title}")
            putExtra(Intent.EXTRA_TEXT, messageFor(room))
        }
        safeStart(intent, "No email app installed")
    }

    // IMPLICIT Intent: walking directions in Google Maps, or the website if the app is missing
    private fun openDirections(room: RoomListing) {
        val maps = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("google.navigation:q=${room.latitude},${room.longitude}&mode=w")
        ).setPackage("com.google.android.apps.maps")
        try {
            startActivity(maps)
        } catch (e: ActivityNotFoundException) {
            val web = Uri.parse(
                "https://www.google.com/maps/dir/?api=1&destination=${room.latitude},${room.longitude}&travelmode=walking"
            )
            safeStart(Intent(Intent.ACTION_VIEW, web), "No app found to show directions")
        }
    }

    // If no app can handle the Intent, show a message instead of crashing
    private fun safeStart(intent: Intent, errorMessage: String) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show()
        }
    }
}