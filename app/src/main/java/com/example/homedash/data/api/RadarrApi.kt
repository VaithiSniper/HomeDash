package com.example.homedash.data.api

import com.example.homedash.data.model.RadarrAddMovieRequest
import com.example.homedash.data.model.RadarrMovie
import com.example.homedash.data.model.RadarrMovieLookup
import com.example.homedash.data.model.RadarrQualityProfile
import com.example.homedash.data.model.RadarrRootFolder
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RadarrApi {

    @GET("api/v3/movie")
    suspend fun getMovies(): Response<List<RadarrMovie>>

    @GET("api/v3/movie/lookup")
    suspend fun lookupMovie(@Query("term") term: String): Response<List<RadarrMovieLookup>>

    @POST("api/v3/movie")
    suspend fun addMovie(@Body request: RadarrAddMovieRequest): Response<RadarrMovie>

    @DELETE("api/v3/movie/{id}")
    suspend fun deleteMovie(
        @Path("id") id: Int,
        @Query("deleteFiles") deleteFiles: Boolean = false,
        @Query("addImportExclusion") addImportExclusion: Boolean = false
    ): Response<Unit>

    @GET("api/v3/rootfolder")
    suspend fun getRootFolders(): Response<List<RadarrRootFolder>>

    @GET("api/v3/qualityprofile")
    suspend fun getQualityProfiles(): Response<List<RadarrQualityProfile>>

    @GET("api/v3/system/status")
    suspend fun getSystemStatus(): Response<Map<String, @JvmSuppressWildcards Any>>
}

