package com.netflix.clone.data.remote.dto.series.details

import com.google.gson.annotations.SerializedName

data class SeasonDetailsDto(
    val id: Int? = null,
    val name: String? = null,
    @SerializedName("season_number") val seasonNumber: Int? = null,
    val episodes: List<EpisodeDto> = emptyList(),
)

data class EpisodeDto(
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_number") val episodeNumber: Int? = null,
    val id: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    val runtime: Int? = null,
    @SerializedName("season_number") val seasonNumber: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
)
