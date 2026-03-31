package com.example.homedash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.homedash.data.model.ServiceType
import com.example.homedash.ui.navigation.BottomNavItem
import com.example.homedash.ui.navigation.bottomNavItems
import com.example.homedash.ui.screens.MoviesScreen
import com.example.homedash.ui.screens.ServersScreen
import com.example.homedash.ui.screens.ShowsScreen
import com.example.homedash.ui.screens.TorrentsScreen
import com.example.homedash.ui.theme.HomeDashTheme
import com.example.homedash.viewmodel.RadarrViewModel
import com.example.homedash.viewmodel.ServerViewModel
import com.example.homedash.viewmodel.SonarrViewModel
import com.example.homedash.viewmodel.TorrentViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as HomeDashApplication

        setContent {
            HomeDashTheme {
                HomeDashApp(app)
            }
        }
    }
}

@Composable
fun HomeDashApp(app: HomeDashApplication) {
    val navController = rememberNavController()

    val serverViewModel: ServerViewModel = viewModel(
        factory = ServerViewModel.provideFactory(app.serverRepository, app.discoveryRepository)
    )
    val torrentViewModel: TorrentViewModel = viewModel(
        factory = TorrentViewModel.provideFactory(app.qBittorrentRepository, app.serverRepository)
    )
    val radarrViewModel: RadarrViewModel = viewModel(
        factory = RadarrViewModel.provideFactory(app.radarrRepository)
    )
    val sonarrViewModel: SonarrViewModel = viewModel(
        factory = SonarrViewModel.provideFactory(app.sonarrRepository)
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Servers.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomNavItem.Servers.route) {
                ServersScreen(
                    viewModel = serverViewModel,
                    onConnectToServer = { server ->
                        when (server.serviceType) {
                            ServiceType.QBITTORRENT -> {
                                torrentViewModel.connectToServer(server)
                                navController.navigate(BottomNavItem.Torrents.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                            ServiceType.RADARR -> {
                                radarrViewModel.connectToServer(server)
                                navController.navigate(BottomNavItem.Movies.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                            ServiceType.SONARR -> {
                                sonarrViewModel.connectToServer(server)
                                navController.navigate(BottomNavItem.Shows.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }
            composable(BottomNavItem.Torrents.route) {
                TorrentsScreen(viewModel = torrentViewModel)
            }
            composable(BottomNavItem.Movies.route) {
                MoviesScreen(viewModel = radarrViewModel)
            }
            composable(BottomNavItem.Shows.route) {
                ShowsScreen(viewModel = sonarrViewModel)
            }
        }
    }
}