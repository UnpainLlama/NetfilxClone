package com.netflix.clone.presentation.tv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netflix.clone.R
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.core.utils.UiText
import com.netflix.clone.domain.model.series.SeriesEpisode
import com.netflix.clone.domain.repository.MovieRepository
import com.netflix.clone.domain.usecase.GetSeriesDetailsUseCase
import com.netflix.clone.domain.usecase.GetTrailerKeyUseCase
import com.netflix.clone.navigation.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class TvViewModel(
    savedStateHandle: SavedStateHandle,
    private val getSeriesDetailsUseCase: GetSeriesDetailsUseCase,
    private val movieRepository: MovieRepository,
    private val getTrailerKeyUseCase: GetTrailerKeyUseCase,
) : ViewModel() {
    var uiState by mutableStateOf(TvUiState())
        private set
    private val id: Int = savedStateHandle.toRoute<Screen.TvScreen>().id

    init {
        loadDetails()
    }

    fun retry() = loadDetails()

    private fun loadDetails() {
        getSeriesDetailsUseCase(id, appendToResponse = "credits,recommendations")
            .onEach { resource ->
                uiState = uiState.copy(tvDetailsResource = resource)
                if (resource is Resource.Success) {
                    val details = resource.data
                    uiState = uiState.copy(
                        isInMyList = movieRepository.isInMyList(id, "tv"),
                        trailerVideoId = runCatching { getTrailerKeyUseCase(id, "tv") }.getOrNull(),
                    )
                    val firstSeason = details?.seasons
                        ?.firstOrNull { (it.seasonNumber ?: -1) > 0 }
                        ?: details?.seasons?.firstOrNull()
                    firstSeason?.seasonNumber?.let(::selectSeason)
                }
            }.launchIn(viewModelScope)
    }

    fun selectSeason(seasonNumber: Int) {
        if (uiState.selectedSeasonNumber == seasonNumber &&
            uiState.episodesResource !is Resource.Error
        ) return
        uiState = uiState.copy(
            selectedSeasonNumber = seasonNumber,
            episodesResource = Resource.Loading(),
            selectedEpisodeId = null,
        )
        viewModelScope.launch {
            try {
                val episodes = movieRepository.getSeasonDetails(id, seasonNumber).episodes.mapNotNull { episode ->
                    val episodeId = episode.id ?: return@mapNotNull null
                    SeriesEpisode(
                        id = episodeId,
                        name = episode.name.orEmpty(),
                        overview = episode.overview.orEmpty(),
                        airDate = episode.airDate,
                        episodeNumber = episode.episodeNumber ?: 0,
                        runtime = episode.runtime,
                        stillPath = episode.stillPath,
                        voteAverage = episode.voteAverage,
                    )
                }
                uiState = uiState.copy(episodesResource = Resource.Success(episodes))
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    episodesResource = Resource.Error(UiText.StringResource(R.string.error_unknown)),
                )
            }
        }
    }

    fun selectEpisode(episodeId: Int) {
        uiState = uiState.copy(selectedEpisodeId = episodeId)
    }

    fun toggleMyList() {
        viewModelScope.launch {
            val details = (uiState.tvDetailsResource as? Resource.Success)?.data ?: return@launch
            val saved = movieRepository.isInMyList(id, "tv")
            if (saved) {
                movieRepository.removeFromMyList(id, "tv")
            } else {
                movieRepository.addToMyList(id, "tv", details.posterPath)
            }
            uiState = uiState.copy(isInMyList = !saved)
        }
    }
}
