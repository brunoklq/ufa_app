package com.example.ufa

import android.location.Location
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.sensors.hasStepDetector
import com.example.ufa.sensors.rememberHeading
import com.example.ufa.sensors.rememberLiveLocation
import com.example.ufa.sensors.rememberSteps
import com.example.ufa.ui.theme.UfaPrimarySoft
import kotlin.math.roundToInt

private const val STEP_LENGTH_M = 0.75f      // average step
private const val ARRIVED_M = 20f            // closer than this = arrived

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalkToRoomScreen(room: RoomListing, canUseStepDetector: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    // ---- Sensors ----
    val heading by rememberHeading()                     // rotation vector (gyroscope)
    val here by rememberLiveLocation()                   // GPS
    val steps by rememberSteps(canUseStepDetector)       // step detector / accelerometer
    val stepSource = if (canUseStepDetector && context.hasStepDetector()) "step sensor" else "accelerometer"

    // ---- Maths ----
    val target = remember(room) {
        Location("room").apply { latitude = room.latitude; longitude = room.longitude }
    }
    val distance = here?.distanceTo(target)              // metres
    val bearing = here?.bearingTo(target)                // direction to the room, from North
    val relative = if (bearing != null && heading != null) bearing - heading!! else null
    val arrived = distance != null && distance < ARRIVED_M

    // Turn the arrow the SHORT way (e.g. 350° → 10° turns +20°, not −340°)
    var arrowAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(relative) {
        if (relative != null) {
            val diff = ((relative - arrowAngle) % 360f + 540f) % 360f - 180f
            arrowAngle += diff
        }
    }
    val animatedAngle by animateFloatAsState(arrowAngle, label = "arrow")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Walk to room", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(room.title, fontSize = 18.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                Text("€${room.price} /week", color = muted)
            }

            // ---- Compass arrow ----
            Box(
                Modifier.size(220.dp).clip(CircleShape).background(UfaPrimarySoft),
                contentAlignment = Alignment.Center
            ) {
                when {
                    arrived -> Text("🎉", fontSize = 72.sp)
                    heading == null -> Text("No compass\non this device", textAlign = TextAlign.Center, color = muted)
                    else -> Icon(
                        painterResource(R.drawable.ic_navigation),
                        contentDescription = "Direction to the room",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(120.dp).rotate(animatedAngle)
                    )
                }
            }

            // ---- Distance ----
            Text(
                when {
                    distance == null -> "Finding your location…"
                    arrived -> "You've arrived!"
                    else -> "${formatDistance(distance)} away"
                },
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            // ---- Steps ----
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard("Steps taken", steps.toString(), Modifier.weight(1f))
                StatCard(
                    "Steps left",
                    if (distance == null) "—" else if (arrived) "0" else "≈ ${(distance / STEP_LENGTH_M).roundToInt()}",
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.weight(1f))
            Text(
                "Turn until the arrow points up, then walk. Counting steps with the $stepSource.",
                fontSize = 12.sp, color = muted, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatDistance(metres: Float): String =
    if (metres < 1000) "${metres.roundToInt()} m" else "%.1f km".format(metres / 1000)