package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.data.UserEntity
import com.example.ufa.sensors.ComfortPrefs
import com.example.ufa.ui.theme.UfaPrimarySoft
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    user: UserEntity?,
    comfortEnabled: Boolean,
    onComfortChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())   // ⬅️ scrolls on small screens
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(16.dp))

        // ---- Avatar + name ----
        val initials = user?.name?.split(" ")
            ?.mapNotNull { it.firstOrNull()?.uppercaseChar() }
            ?.take(2)?.joinToString("") ?: "?"
        Box(
            Modifier.size(80.dp).clip(CircleShape).background(UfaPrimarySoft),
            contentAlignment = Alignment.Center
        ) {
            Text(initials, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Text(user?.name ?: "", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(if (user?.isLandlord == true) "Landlord" else "Student", color = muted)

        // ---- Contact details ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Email", fontSize = 12.sp, color = muted)
                Text(user?.email ?: "")
                HorizontalDivider()
                Text("Phone", fontSize = 12.sp, color = muted)
                Text(user?.phone?.ifBlank { "—" } ?: "—")
            }
        }

        // ---- Comfort mode (light + proximity sensors) ----
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Comfort mode", fontWeight = FontWeight.Medium)
                    Text(
                        "Adjusts brightness to the room's light and blocks touches when the phone is in a pocket",
                        fontSize = 12.sp, color = muted
                    )
                    val lux = ComfortPrefs.lux
                    val brightness = ComfortPrefs.brightness
                    if (comfortEnabled && lux != null && brightness != null) {
                        Text(
                            "Light: ${lux.roundToInt()} lux · Brightness ${(brightness * 100).roundToInt()}%",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Switch(checked = comfortEnabled, onCheckedChange = onComfortChange)
            }
        }

        Spacer(Modifier.height(12.dp))   // ⬅️ fixed space instead of weight(1f)

        // ---- Log out ----
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Log out") }

        Spacer(Modifier.height(8.dp))
    }
}