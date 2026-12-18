package com.netflix.clone.domain.model.series

data class SeriesEpisode(
    val id: Int,
    val name: String,
    val overview: String,
    val airDate: String?,
    val episodeNumber: Int,
    val runtime: Int?,
    val stillPath: String?,
    val voteAverage: Double?,
)
