package com.netflix.clone.presentation.tv

import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.series.SeriesDetails
import com.netflix.clone.domain.model.series.SeriesEpisode

data class TvUiState(
    val tvDetailsResource: Resource<SeriesDetails> = Resource.Empty(),
    val isInMyList: Boolean = false,
    val trailerVideoId: String? = null,
    val selectedSeasonNumber: Int? = null,
    val episodesResource: Resource<List<SeriesEpisode>> = Resource.Empty(),
    val selectedEpisodeId: Int? = null,
)
