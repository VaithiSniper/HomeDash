package com.example.homedash.data.model

data class DiscoveredService(
    val serviceType: ServiceType,
    val port: Int,
    val isReachable: Boolean,
    val version: String = ""
)

data class DiscoveryState(
    val isScanning: Boolean = false,
    val host: String = "",
    val discovered: List<DiscoveredService> = emptyList(),
    val error: String? = null
)

