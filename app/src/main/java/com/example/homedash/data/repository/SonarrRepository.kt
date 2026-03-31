package com.example.homedash.data.repository

import com.example.homedash.data.api.RetrofitClient
import com.example.homedash.data.api.SonarrApi
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.SonarrAddOptions
import com.example.homedash.data.model.SonarrAddSeriesRequest
import com.example.homedash.data.model.SonarrQualityProfile
import com.example.homedash.data.model.SonarrRootFolder
import com.example.homedash.data.model.SonarrSeries
import com.example.homedash.data.model.SonarrSeriesLookup

class SonarrRepository {

    private var api: SonarrApi? = null
    private var currentServer: ServerConfig? = null

    fun connect(server: ServerConfig) {
        currentServer = server
        api = RetrofitClient.createSonarrApi(server.baseUrl, server.apiKey)
    }

    suspend fun testConnection(): Result<String> {
        val currentApi = api ?: return Result.failure(Exception("Not connected"))
        return try {
            val response = currentApi.getSystemStatus()
            if (response.isSuccessful) {
                Result.success("Connected to Sonarr")
            } else if (response.code() == 401) {
                Result.failure(Exception("Invalid API key"))
            } else {
                Result.failure(Exception("Connection failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun getSeries(): Result<List<SonarrSeries>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Sonarr"))
        return try {
            val response = currentApi.getSeries()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Failed to fetch series: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun searchSeries(query: String): Result<List<SonarrSeriesLookup>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Sonarr"))
        return try {
            val response = currentApi.lookupSeries(query)
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Search failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Connection error: ${e.localizedMessage}"))
        }
    }

    suspend fun addSeries(
        lookup: SonarrSeriesLookup,
        qualityProfileId: Int,
        rootFolderPath: String
    ): Result<SonarrSeries> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Sonarr"))
        return try {
            val request = SonarrAddSeriesRequest(
                title = lookup.title,
                tvdbId = lookup.tvdbId,
                qualityProfileId = qualityProfileId,
                rootFolderPath = rootFolderPath,
                monitored = true,
                seriesType = lookup.seriesType,
                seasonFolder = true,
                seasons = lookup.seasons,
                addOptions = SonarrAddOptions(searchForMissingEpisodes = true)
            )
            val response = currentApi.addSeries(request)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else if (response.code() == 400) {
                Result.failure(Exception("Series already exists in library"))
            } else {
                Result.failure(Exception("Failed to add series: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Error adding series: ${e.localizedMessage}"))
        }
    }

    suspend fun deleteSeries(id: Int, deleteFiles: Boolean = false): Result<Unit> {
        val currentApi = api ?: return Result.failure(Exception("Not connected to Sonarr"))
        return try {
            val response = currentApi.deleteSeries(id, deleteFiles)
            if (response.isSuccessful) Result.success(Unit)
            else Result.failure(Exception("Failed to delete series: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun getRootFolders(): Result<List<SonarrRootFolder>> {
        val currentApi = api ?: return Result.failure(Exception("Not connected"))
        return try {
            val response = currentApi.getRootFolders()
            if (response.isSuccessful) Result.success(response.body() ?: emptyList())
            else Result.failure(Exception("Failed: ${response.code()}"))
        } catch (e: Exception) {
            Result.failure(Exception("Error: ${e.localizedMessage}"))
        }
    }

    suspend fun getQualityProfiles(): Result<List<SonarrQualityProfile>> {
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

