package com.example.homedash.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SonarrSeries(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("year") val year: Int = 0,
    @SerialName("overview") val overview: String = "",
    @SerialName("monitored") val monitored: Boolean = true,
    @SerialName("status") val status: String = "",
    @SerialName("tvdbId") val tvdbId: Int = 0,
    @SerialName("imdbId") val imdbId: String? = null,
    @SerialName("runtime") val runtime: Int = 0,
    @SerialName("network") val network: String = "",
    @SerialName("seasonCount") val seasonCount: Int = 0,
    @SerialName("episodeCount") val episodeCount: Int = 0,
    @SerialName("episodeFileCount") val episodeFileCount: Int = 0,
    @SerialName("sizeOnDisk") val sizeOnDisk: Long = 0,
    @SerialName("images") val images: List<MediaImage> = emptyList(),
    @SerialName("ratings") val ratings: Ratings? = null,
    @SerialName("statistics") val statistics: SeriesStatistics? = null,
    @SerialName("path") val path: String = "",
    @SerialName("qualityProfileId") val qualityProfileId: Int = 0,
    @SerialName("rootFolderPath") val rootFolderPath: String? = null,
    @SerialName("seriesType") val seriesType: String = "standard",
    @SerialName("seasonFolder") val seasonFolder: Boolean = true
) {
    val posterUrl: String?
        get() = images.firstOrNull { it.coverType == "poster" }?.remoteUrl

    val statusDisplay: String
        get() = when (status) {
            "continuing" -> "Continuing"
            "ended" -> "Ended"
            "upcoming" -> "Upcoming"
            else -> status.replaceFirstChar { it.uppercase() }
        }

    val progressText: String
        get() {
            val stats = statistics
            return if (stats != null) {
                "${stats.episodeFileCount}/${stats.episodeCount} episodes"
            } else {
                "$episodeFileCount/$episodeCount episodes"
            }
        }

    val progressPercent: Float
        get() {
            val total = statistics?.episodeCount ?: episodeCount
            val have = statistics?.episodeFileCount ?: episodeFileCount
            return if (total > 0) have.toFloat() / total.toFloat() else 0f
        }
}

@Serializable
data class SeriesStatistics(
    @SerialName("episodeFileCount") val episodeFileCount: Int = 0,
    @SerialName("episodeCount") val episodeCount: Int = 0,
    @SerialName("totalEpisodeCount") val totalEpisodeCount: Int = 0,
    @SerialName("sizeOnDisk") val sizeOnDisk: Long = 0,
    @SerialName("percentOfEpisodes") val percentOfEpisodes: Double = 0.0
)

@Serializable
data class SonarrSeriesLookup(
    @SerialName("title") val title: String,
    @SerialName("year") val year: Int = 0,
    @SerialName("overview") val overview: String = "",
    @SerialName("tvdbId") val tvdbId: Int = 0,
    @SerialName("imdbId") val imdbId: String? = null,
    @SerialName("runtime") val runtime: Int = 0,
    @SerialName("network") val network: String = "",
    @SerialName("seasonCount") val seasonCount: Int = 0,
    @SerialName("images") val images: List<MediaImage> = emptyList(),
    @SerialName("ratings") val ratings: Ratings? = null,
    @SerialName("seriesType") val seriesType: String = "standard",
    @SerialName("seasons") val seasons: List<SonarrSeason> = emptyList()
) {
    val posterUrl: String?
        get() = images.firstOrNull { it.coverType == "poster" }?.remoteUrl
}

@Serializable
data class SonarrSeason(
    @SerialName("seasonNumber") val seasonNumber: Int,
    @SerialName("monitored") val monitored: Boolean = true
)

@Serializable
data class SonarrAddSeriesRequest(
    @SerialName("title") val title: String,
    @SerialName("tvdbId") val tvdbId: Int,
    @SerialName("qualityProfileId") val qualityProfileId: Int,
    @SerialName("rootFolderPath") val rootFolderPath: String,
    @SerialName("monitored") val monitored: Boolean = true,
    @SerialName("seriesType") val seriesType: String = "standard",
    @SerialName("seasonFolder") val seasonFolder: Boolean = true,
    @SerialName("seasons") val seasons: List<SonarrSeason> = emptyList(),
    @SerialName("addOptions") val addOptions: SonarrAddOptions = SonarrAddOptions()
)

@Serializable
data class SonarrAddOptions(
    @SerialName("searchForMissingEpisodes") val searchForMissingEpisodes: Boolean = true
)

@Serializable
data class SonarrRootFolder(
    @SerialName("id") val id: Int,
    @SerialName("path") val path: String,
    @SerialName("freeSpace") val freeSpace: Long = 0
)

@Serializable
data class SonarrQualityProfile(
    @SerialName("id") val id: Int,
    @SerialName("name") val name: String
)


