package com.ryle.eloqua.Navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EloquaGreen = Color(0xFF193B32)
private val EloquaGold = Color(0xFFC6A878)
private val EloquaMuted = Color(0xFF858A85)

@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    val items = listOf(
        Triple(Routes.HOME, "Home", Icons.Default.Home),
        Triple(Routes.COMMUNICATION, "Pictures", Icons.Default.Image),
        Triple(Routes.SPEECH, "Voice & Text", Icons.Default.RecordVoiceOver),
        Triple(Routes.FAVORITES, "Favorites", Icons.Default.Favorite)
    )

    NavigationBar(
        containerColor = Color(0xFFF8F7F2),
        contentColor = EloquaGreen
    ) {
        items.forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        onNavigate(route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(text = label)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EloquaGreen,
                    selectedTextColor = EloquaGreen,
                    unselectedIconColor = EloquaMuted,
                    unselectedTextColor = EloquaMuted,
                    indicatorColor = EloquaGold.copy(alpha = 0.22f)
                )
            )
        }
    }
}
