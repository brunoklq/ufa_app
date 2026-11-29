package com.example.ufa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ufa.data.UserEntity
import com.example.ufa.ui.theme.UfaPrimarySoft

@Composable
fun ProfileScreen(user: UserEntity?, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(Modifier.height(24.dp))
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

        Spacer(Modifier.weight(1f))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Log out") }
    }
}