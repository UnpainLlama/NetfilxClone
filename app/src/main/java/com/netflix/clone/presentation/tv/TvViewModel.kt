package com.netflix.clone.presentation.tv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.data.remote.mapper.toEpisode
import com.netflix.clone.domain.model.series.Episode
import com.netflix.clone.domain.repository.MovieRepository
import com.netflix.clone.domain.usecase.GetSeriesDetailsUseCase
import com.netflix.clone.navigation.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class TvViewModel(
    savedStateHandle: SavedStateHandle,
    private val getSeriesDetailsUseCase: GetSeriesDetailsUseCase,
    private val movieRepository: MovieRepository,
) : ViewModel() {
    var uiState by mutableStateOf(TvUiState())
        private set
    private val id: Int = savedStateHandle.toRoute<Screen.TvScreen>().id
    private var trailerRequested = false
    private var initialSeasonRequested = false

    init { getTvDetails(id) }

    private fun getTvDetails(seriesId: Int) {
        getSeriesDetailsUseCase(seriesId, appendToResponse = "credits,recommendations")
            .onEach { resource ->
                uiState = uiState.copy(tvDetailsResource = resource)
                if (resource is Resource.Success) {
                    val details = resource.data ?: return@onEach
                    uiState = uiState.copy(isInMyList = movieRepository.isInMyList(seriesId, "tv"))
                    if (!trailerRequested) {
                        trailerRequested = true
                        loadTrailer()
                    }
                    if (!initialSeasonRequested) {
                        initialSeasonRequested = true
                        loadSeason(details.seasons.orEmpty().firstOrNull()?.seasonNumber ?: 1)
                    }
                }
            }.launchIn(viewModelScope)
    }

    private fun loadTrailer() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoadingTrailer = true)
            try {
                val key = movieRepository.getTrailerKey(id, "tv")
                uiState = uiState.copy(trailerKey = key, isLoadingTrailer = false)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                uiState = uiState.copy(isLoadingTrailer = false)
            }
        }
    }

    fun onSeasonSelected(seasonNumber: Int) = loadSeason(seasonNumber)

    private fun loadSeason(seasonNumber: Int) {
        viewModelScope.launch {
            uiState = uiState.copy(
                selectedSeasonNumber = seasonNumber,
                isLoadingEpisodes = true,
                episodesError = null,
                episodes = emptyList(),
                selectedEpisodeId = null,
            )
            try {
                val episodes = movieRepository.getSeasonDetails(id, seasonNumber).episodes.map { it.toEpisode() }
                if (uiState.selectedSeasonNumber == seasonNumber) {
                    uiState = uiState.copy(episodes = episodes, isLoadingEpisodes = false)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                if (uiState.selectedSeasonNumber == seasonNumber) {
                    uiState = uiState.copy(
                        isLoadingEpisodes = false,
                        episodesError = exception.message ?: "Could not load episodes.",
                    )
                }
            }
        }
    }

    fun onEpisodeSelected(episode: Episode) {
        uiState = uiState.copy(selectedEpisodeId = episode.id)
    }

    fun toggleMyList() {
        viewModelScope.launch {
            val details = (uiState.tvDetailsResource as? Resource.Success)?.data ?: return@launch
            if (movieRepository.isInMyList(id, "tv")) {
                movieRepository.removeFromMyList(id, "tv")
                uiState = uiState.copy(isInMyList = false)
            } else {
                movieRepository.addToMyList(id, "tv", details.posterPath)
                uiState = uiState.copy(isInMyList = true)
            }
        }
    }
}
