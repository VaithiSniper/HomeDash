package com.example.homedash.data.model

enum class ServiceType(val displayName: String, val defaultPort: Int, val probePath: String) {
    QBITTORRENT("qBittorrent", 8080, "api/v2/app/version"),
    RADARR("Radarr", 7878, "api/v3/system/status"),
    SONARR("Sonarr", 8989, "api/v3/system/status")
}

