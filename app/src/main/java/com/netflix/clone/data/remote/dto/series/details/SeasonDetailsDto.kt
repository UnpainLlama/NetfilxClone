package com.netflix.clone.data.remote.dto.series.details

import com.google.gson.annotations.SerializedName

data class SeasonDetailsDto(
    val id: Int? = null,
    val name: String? = null,
    @SerializedName("season_number") val seasonNumber: Int? = null,
    val episodes: List<SeasonEpisodeDto> = emptyList(),
)

data class SeasonEpisodeDto(
    val id: Int? = null,
    val name: String? = null,
    val overview: String? = null,
    @SerializedName("air_date") val airDate: String? = null,
    @SerializedName("episode_number") val episodeNumber: Int? = null,
    @SerializedName("season_number") val seasonNumber: Int? = null,
    val runtime: Int? = null,
    @SerializedName("still_path") val stillPath: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
)
