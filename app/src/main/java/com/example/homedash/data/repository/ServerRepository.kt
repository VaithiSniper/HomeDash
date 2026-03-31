package com.example.homedash.data.repository

import com.example.homedash.data.db.ServerDao
import com.example.homedash.data.model.ServerConfig
import kotlinx.coroutines.flow.Flow

class ServerRepository(private val serverDao: ServerDao) {

    fun getAllServers(): Flow<List<ServerConfig>> = serverDao.getAllServers()

    suspend fun getServerById(id: Long): ServerConfig? = serverDao.getServerById(id)

    suspend fun addServer(server: ServerConfig): Long = serverDao.insertServer(server)

    suspend fun updateServer(server: ServerConfig) = serverDao.updateServer(server)

    suspend fun deleteServer(server: ServerConfig) = serverDao.deleteServer(server)
}

