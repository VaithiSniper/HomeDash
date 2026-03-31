package com.example.homedash.data.repository

import com.example.homedash.data.api.QBittorrentApi
import com.example.homedash.data.api.RetrofitClient
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.TorrentInfo

class QBittorrentRepository {

    private var api: QBittorrentApi? = null
    private var sessionCookie: String? = null
    private var currentServer: ServerConfig? = null

    suspend fun login(server: ServerConfig): Result<String> {
        return try {
            currentServer = server
            val loginApi = RetrofitClient.createQBittorrentApi(server.baseUrl)
            val response = loginApi.login(
                username = server.username.ifEmpty { "admin" },
                password = server.password.ifEmpty { "adminadmin" }
            )

            if (response.isSuccessful) {
                val cookie = response.headers()["set-cookie"] ?: ""
                if (response.body() == "Ok." || cookie.isNotEmpty()) {
                    sessionCookie = cookie.split(";").firstOrNull() ?: cookie
                    api = RetrofitClient.createQBittorrentApi(server.baseUrl, sessionCookie)
                    Result.success("Login successful")
                } else {
                    Result.failure(Exception("Authentication failed. Check credentials."))
                }
            } else if (response.code() == 403) {
                Result.failure(Exception("Too many failed login attempts. Try again later."))
            } else {
                Result.failure(Exception("Login failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection failed: ${e.localizedMessage}"))
        }
    }

    suspend fun getTorrents(): Result<List<TorrentInfo>> {
        val currentApi = api ?: return Result.failure(Exception("Not logged in. Please connect to a server first."))
        return try {
            val response = currentApi.getTorrents()
            if (response.isSuccessful) {
                val torrents = response.body() ?: emptyList()
                Result.success(torrents)
            } else if (response.code() == 403) {
                Result.failure(Exception("Session expired. Please reconnect."))
            } else {
                Result.failure(Exception("Failed to fetch torrents: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun pauseTorrent(hash: String): Result<Unit> {
        val currentApi = api ?: return Result.failure(Exception("Not logged in"))
        return try {
            val response = currentApi.pauseTorrents(hash)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to pause torrent: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun resumeTorrent(hash: String): Result<Unit> {
        val currentApi = api ?: return Result.failure(Exception("Not logged in"))
        return try {
            val response = currentApi.resumeTorrents(hash)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to resume torrent: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    fun isLoggedIn(): Boolean = api != null && sessionCookie != null

    fun disconnect() {
        api = null
        sessionCookie = null
        currentServer = null
    }
}

