package com.example.homedash.data.api

import com.example.homedash.data.model.TorrentInfo
import retrofit2.Response
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface QBittorrentApi {

    @FormUrlEncoded
    @POST("api/v2/auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<String>

    @GET("api/v2/torrents/info")
    suspend fun getTorrents(): Response<List<TorrentInfo>>

    @FormUrlEncoded
    @POST("api/v2/torrents/pause")
    suspend fun pauseTorrents(
        @Field("hashes") hashes: String
    ): Response<Unit>

    @FormUrlEncoded
    @POST("api/v2/torrents/resume")
    suspend fun resumeTorrents(
        @Field("hashes") hashes: String
    ): Response<Unit>
}

