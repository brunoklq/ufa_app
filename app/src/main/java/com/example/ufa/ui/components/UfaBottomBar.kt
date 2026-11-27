package com.example.ufa.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.example.ufa.R
import com.example.ufa.ui.theme.UfaPrimarySoft

// The four tabs of the app. An enum is a fixed list of options.
enum class UfaTab(val label: String, @DrawableRes val icon: Int) {
    HOME("Home", R.drawable.ic_home),
    FAVOURITES("Favourites", R.drawable.ic_heart),
    MY_ROOMS("My rooms", R.drawable.ic_rooms),
    PROFILE("Profile", R.drawable.ic_person)
}

@Composable
fun UfaBottomBar(selected: UfaTab, onSelect: (UfaTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        UfaTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(painterResource(tab.icon), contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = UfaPrimarySoft
                )
            )
        }
    }
}