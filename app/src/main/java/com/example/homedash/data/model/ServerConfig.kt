package com.example.homedash.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "servers")
data class ServerConfig(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val host: String,
    val port: Int,
    val apiKey: String = "",
    val username: String = "",
    val password: String = "",
    val serviceType: ServiceType
) {
    val baseUrl: String
        get() = "http://$host:$port"
}

