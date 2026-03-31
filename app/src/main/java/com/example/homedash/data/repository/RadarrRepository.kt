package com.example.homedash.data.repository

import com.example.homedash.data.api.RadarrApi
import com.example.homedash.data.api.RetrofitClient
import com.example.homedash.data.model.RadarrAddMovieRequest
import com.example.homedash.data.model.RadarrAddOptions
import com.example.homedash.data.model.RadarrMovie
import com.example.homedash.data.model.RadarrMovieLookup
import com.example.homedash.data.model.RadarrQualityProfile
import com.example.homedash.data.model.RadarrRootFolder
import com.example.homedash.data.model.ServerConfig

class RadarrRepository {

    private var api: RadarrApi? = null
    private var currentServer: ServerConfig? = null

    fun connect(server: ServerConfig) {
        currentServer = server
        api = RetrofitClient.createRadarrApi(server.baseUrl, server.apiKey)
    }

    suspend fun testConnection(): Result<String> {
        val currentApi = api ?: return Result.failure(Exception("Not connected"))
        return try {
            val response = currentApi.getSystemStatus()
            if (response.isSuccessful) {
                Result.success("Connected to Radarr")
            } else if (response.code() == 401) {
                Result.failure(Exception("Invalid API key"))
            } else {
                Result.failure(Exception("Connection failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun getMovies(): Result<List<RadarrMovie>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Radarr"))
        return try {
            val response = currentApi.getMovies()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to fetch movies: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun searchMovies(query: String): Result<List<RadarrMovieLookup>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Radarr"))
        return try {
            val response = currentApi.lookupMovie(query)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Search failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun addMovie(
        lookup: RadarrMovieLookup,
        qualityProfileId: Int,
        rootFolderPath: String
    ): Result<RadarrMovie> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Radarr"))
        return try {
            val request = RadarrAddMovieRequest(
                title = lookup.title,
                tmdbId = lookup.tmdbId,
                year = lookup.year,
                qualityProfileId = qualityProfileId,
                rootFolderPath = rootFolderPath,
                monitored = true,
                addOptions = RadarrAddOptions(searchForMovie = true)
            )
            val response = currentApi.addMovie(request)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else if (response.code() == 400) {
                Result.failure(Exception("Movie already exists in library"))
            } else {
                Result.failure(Exception("Failed to add movie: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error adding movie: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteMovie(id: Int, deleteFiles: Boolean = false): Result<Unit> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Radarr"))
        return try {
            val response = currentApi.deleteMovie(id, deleteFiles)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to delete movie: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun getRootFolders(): Result<List<RadarrRootFolder>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected"))
        return try {
            val response = currentApi.getRootFolders()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Failed: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun getQualityProfiles(): Result<List<RadarrQualityProfile>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected"))
        return try {
            val response = currentApi.getQualityProfiles()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Failed: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    fun isConnected(): Boolean = api != null

    fun disconnect() {
        api = null
        currentServer = null
    }
}

