package com.example.homedash.data.api

import com.example.homedash.data.model.SonarrAddSeriesRequest
import com.example.homedash.data.model.SonarrQualityProfile
import com.example.homedash.data.model.SonarrRootFolder
import com.example.homedash.data.model.SonarrSeries
import com.example.homedash.data.model.SonarrSeriesLookup
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface SonarrApi {

    @GET("api/v3/series")
    suspend fun getSeries(): Response<List<SonarrSeries>>

    @GET("api/v3/series/lookup")
    suspend fun lookupSeries(@Query("term") term: String): Response<List<SonarrSeriesLookup>>

    @POST("api/v3/series")
    suspend fun addSeries(@Body request: SonarrAddSeriesRequest): Response<SonarrSeries>

    @DELETE("api/v3/series/{id}")
    suspend fun deleteSeries(
        @Path("id") id: Int,
        @Query("deleteFiles") deleteFiles: Boolean = false
    ): Response<Unit>

    @GET("api/v3/rootfolder")
    suspend fun getRootFolders(): Response<List<SonarrRootFolder>>

    @GET("api/v3/qualityprofile")
    suspend fun getQualityProfiles(): Response<List<SonarrQualityProfile>>

    @GET("api/v3/system/status")
    suspend fun getSystemStatus(): Response<Map<String, @JvmSuppressWildcards Any>>
}

