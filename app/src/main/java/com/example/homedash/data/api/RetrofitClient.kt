package com.example.homedash.data.api

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private fun buildClient(
        cookie: String? = null,
        apiKey: String? = null
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .apply {
                if (cookie != null) {
                    addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("Cookie", cookie)
                            .build()
                        chain.proceed(request)
                    }
                }
                if (apiKey != null) {
                    addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("X-Api-Key", apiKey)
                            .build()
                        chain.proceed(request)
                    }
                }
            }
            .build()
    }

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient): Retrofit {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(ensureTrailingSlash(baseUrl))
            .client(client)
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    fun createQBittorrentApi(baseUrl: String, cookie: String? = null): QBittorrentApi {
        val client = buildClient(cookie = cookie)
        return buildRetrofit(baseUrl, client).create(QBittorrentApi::class.java)
    }

    fun createRadarrApi(baseUrl: String, apiKey: String): RadarrApi {
        val client = buildClient(apiKey = apiKey)
        return buildRetrofit(baseUrl, client).create(RadarrApi::class.java)
    }

    fun createSonarrApi(baseUrl: String, apiKey: String): SonarrApi {
        val client = buildClient(apiKey = apiKey)
        return buildRetrofit(baseUrl, client).create(SonarrApi::class.java)
    }

    private fun ensureTrailingSlash(url: String): String {
        return if (url.endsWith("/")) url else "$url/"
    }
}

