package com.example.homedash.data.repository

import com.example.homedash.data.model.DiscoveredService
import com.example.homedash.data.model.ServiceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class DiscoveryRepository {

    suspend fun discoverServices(host: String): List<DiscoveredService> =
        withContext(Dispatchers.IO) {
            ServiceType.entries.map { serviceType ->
                async {
                    probeService(host, serviceType)
                }
            }.awaitAll()
        }

    private fun probeService(host: String, serviceType: ServiceType): DiscoveredService {
        val port = serviceType.defaultPort
        val url = "http://$host:$port/${serviceType.probePath}"
        return try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.connectTimeout = 3000
            connection.readTimeout = 3000
            connection.requestMethod = "GET"

            val code = connection.responseCode
            val version = if (code in 200..499) {
                try {
                    if (serviceType == ServiceType.QBITTORRENT && code == 200) {
                        connection.inputStream.bufferedReader().readText().trim()
                    } else ""
                } catch (_: Exception) { "" }
            } else ""

            connection.disconnect()

            // qBittorrent returns 200 for version endpoint
            // Radarr/Sonarr return 401 without API key but that means it's running
            val isReachable = code in 200..499

            DiscoveredService(
                serviceType = serviceType,
                port = port,
                isReachable = isReachable,
                version = version
            )
        } catch (_: Exception) {
            DiscoveredService(
                serviceType = serviceType,
                port = port,
                isReachable = false
            )
        }
    }
}

