package com.netflix.clone.presentation.tv

import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.series.Episode
import com.netflix.clone.domain.model.series.SeriesDetails

data class TvUiState(
    val tvDetailsResource: Resource<SeriesDetails> = Resource.Empty(),
    val isInMyList: Boolean = false,
    val trailerKey: String? = null,
    val isLoadingTrailer: Boolean = false,
    val selectedSeasonNumber: Int? = null,
    val episodes: List<Episode> = emptyList(),
    val isLoadingEpisodes: Boolean = false,
    val episodesError: String? = null,
    val selectedEpisodeId: Int? = null,
)
