package com.example.homedash.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TorrentInfo(
    @SerialName("hash") val hash: String,
    @SerialName("name") val name: String,
    @SerialName("progress") val progress: Float,
    @SerialName("dlspeed") val downloadSpeed: Long,
    @SerialName("upspeed") val uploadSpeed: Long,
    @SerialName("state") val state: String,
    @SerialName("size") val size: Long,
    @SerialName("eta") val eta: Long = 0,
    @SerialName("num_seeds") val numSeeds: Int = 0,
    @SerialName("num_leechs") val numLeechers: Int = 0,
    @SerialName("ratio") val ratio: Float = 0f
) {
    val stateDisplay: String
        get() = when (state) {
            "downloading" -> "Downloading"
            "stalledDL" -> "Stalled (DL)"
            "uploading" -> "Uploading"
            "stalledUP" -> "Seeding"
            "pausedDL" -> "Paused"
            "pausedUP" -> "Completed"
            "queuedDL" -> "Queued"
            "queuedUP" -> "Queued (UP)"
            "checkingDL", "checkingUP", "checkingResumeData" -> "Checking"
            "forcedDL" -> "Forced Download"
            "forcedUP" -> "Forced Upload"
            "missingFiles" -> "Missing Files"
            "error" -> "Error"
            else -> state.replaceFirstChar { it.uppercase() }
        }

    val isDownloading: Boolean
        get() = state in listOf("downloading", "stalledDL", "forcedDL")

    val isPaused: Boolean
        get() = state in listOf("pausedDL", "pausedUP")
}

