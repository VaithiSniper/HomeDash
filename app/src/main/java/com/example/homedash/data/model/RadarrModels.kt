package com.example.homedash.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RadarrMovie(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("year") val year: Int = 0,
    @SerialName("overview") val overview: String = "",
    @SerialName("hasFile") val hasFile: Boolean = false,
    @SerialName("monitored") val monitored: Boolean = true,
    @SerialName("runtime") val runtime: Int = 0,
    @SerialName("status") val status: String = "",
    @SerialName("tmdbId") val tmdbId: Int = 0,
    @SerialName("imdbId") val imdbId: String? = null,
    @SerialName("sizeOnDisk") val sizeOnDisk: Long = 0,
    @SerialName("images") val images: List<MediaImage> = emptyList(),
    @SerialName("ratings") val ratings: Ratings? = null,
    @SerialName("studio") val studio: String = "",
    @SerialName("path") val path: String = "",
    @SerialName("qualityProfileId") val qualityProfileId: Int = 0,
    @SerialName("rootFolderPath") val rootFolderPath: String? = null
) {
    val posterUrl: String?
        get() = images.firstOrNull { it.coverType == "poster" }?.remoteUrl

    val statusDisplay: String
        get() = when {
            hasFile -> "Downloaded"
            monitored -> "Monitored"
            else -> "Unmonitored"
        }
}

@Serializable
data class RadarrMovieLookup(
    @SerialName("title") val title: String,
    @SerialName("year") val year: Int = 0,
    @SerialName("overview") val overview: String = "",
    @SerialName("tmdbId") val tmdbId: Int = 0,
    @SerialName("imdbId") val imdbId: String? = null,
    @SerialName("runtime") val runtime: Int = 0,
    @SerialName("images") val images: List<MediaImage> = emptyList(),
    @SerialName("ratings") val ratings: Ratings? = null,
    @SerialName("studio") val studio: String = ""
) {
    val posterUrl: String?
        get() = images.firstOrNull { it.coverType == "poster" }?.remoteUrl
}

@Serializable
data class RadarrAddMovieRequest(
    @SerialName("title") val title: String,
    @SerialName("tmdbId") val tmdbId: Int,
    @SerialName("year") val year: Int,
    @SerialName("qualityProfileId") val qualityProfileId: Int,
    @SerialName("rootFolderPath") val rootFolderPath: String,
    @SerialName("monitored") val monitored: Boolean = true,
    @SerialName("addOptions") val addOptions: RadarrAddOptions = RadarrAddOptions()
)

@Serializable
data class RadarrAddOptions(
    @SerialName("searchForMovie") val searchForMovie: Boolean = true
)

@Serializable
data class RadarrRootFolder(
    @SerialName("id") val id: Int,
    @SerialName("path") val path: String,
    @SerialName("freeSpace") val freeSpace: Long = 0
)

@Serializable
data class RadarrQualityProfile(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String
)

@Serializable
data class MediaImage(
    @SerialName("coverType") val coverType: String = "",
    @SerialName("remoteUrl") val remoteUrl: String? = null,
    @SerialName("url") val url: String? = null
)

@Serializable
data class Ratings(
    @SerialName("imdb") val imdb: RatingValue? = null,
    @SerialName("tmdb") val tmdb: RatingValue? = null,
    @SerialName("rottenTomatoes") val rottenTomatoes: RatingValue? = null
)

@Serializable
data class RatingValue(
    @SerialName("value") val value: Double = 0.0,
    @SerialName("votes") val votes: Int = 0
)

