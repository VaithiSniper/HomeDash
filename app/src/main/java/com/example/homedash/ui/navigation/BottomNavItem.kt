package com.example.homedash.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Servers : BottomNavItem(
        route = "servers",
        title = "Servers",
        icon = Icons.Default.Settings
    )

    data object Torrents : BottomNavItem(
        route = "torrents",
        title = "Torrents",
        icon = Icons.AutoMirrored.Filled.List
    )

    data object Movies : BottomNavItem(
        route = "movies",
        title = "Movies",
        icon = Icons.Default.PlayArrow
    )

    data object Shows : BottomNavItem(
        route = "shows",
        title = "Shows",
        icon = Icons.Default.Search
    )
}

val bottomNavItems = listOf(
    BottomNavItem.Servers,
    BottomNavItem.Torrents,
    BottomNavItem.Movies,
    BottomNavItem.Shows
)




