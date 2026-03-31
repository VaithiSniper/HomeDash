package com.example.homedash

import android.app.Application
import com.example.homedash.data.db.HomeDashDatabase
import com.example.homedash.data.repository.DiscoveryRepository
import com.example.homedash.data.repository.QBittorrentRepository
import com.example.homedash.data.repository.RadarrRepository
import com.example.homedash.data.repository.ServerRepository
import com.example.homedash.data.repository.SonarrRepository

class HomeDashApplication : Application() {
    val database by lazy { HomeDashDatabase.getDatabase(this) }
    val serverRepository by lazy { ServerRepository(database.serverDao()) }
    val qBittorrentRepository by lazy { QBittorrentRepository() }
    val radarrRepository by lazy { RadarrRepository() }
    val sonarrRepository by lazy { SonarrRepository() }
    val discoveryRepository by lazy { DiscoveryRepository() }
}

