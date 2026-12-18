package com.netflix.clone.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import androidx.paging.cachedIn
import com.netflix.clone.domain.usecase.GetPopularMoviesUseCase
import com.netflix.clone.domain.usecase.GetPopularSeriesUseCase
import com.netflix.clone.domain.usecase.GetTopRatedSeriesUseCase
import com.netflix.clone.domain.usecase.GetTrendingUseCase
import com.netflix.clone.domain.usecase.GetTrailerKeyUseCase
import com.netflix.clone.core.preferences.HomePreferences
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getPopularMoviesUseCase: GetPopularMoviesUseCase,
    private val getTrendingUseCase: GetTrendingUseCase,
    private val getPopularSeriesUseCase: GetPopularSeriesUseCase,
    private val getTopRatedSeriesUseCase: GetTopRatedSeriesUseCase,
    private val getTrailerKeyUseCase: GetTrailerKeyUseCase,
    private val homePreferences: HomePreferences,
) : ViewModel() {
    var uiState by mutableStateOf(HomeUiState(autoplayPreviewsEnabled = homePreferences.isAutoplayPreviewsEnabled()))
        private set

    private var trendingJob: Job? = null

    init {
        getPopularMovies()
        getTrending()
        getPopularSeries()
        getTopRatedSeries()
    }

    private fun getPopularMovies() {
        viewModelScope.launch {
            getPopularMoviesUseCase()
                .distinctUntilChanged()
                .cachedIn(viewModelScope)
                .collect {
                    uiState.popularMovies.value = it
                }
        }
    }


    fun setAutoplayPreviewsEnabled(enabled: Boolean) {
        homePreferences.setAutoplayPreviewsEnabled(enabled)
        uiState = uiState.copy(autoplayPreviewsEnabled = enabled)
    }

    fun loadTrailer(mediaId: Int, mediaType: String) {
        val cacheKey = "$mediaType:$mediaId"
        if (cacheKey in uiState.trailerKeys || cacheKey in uiState.loadingTrailerKeys) return

        uiState = uiState.copy(loadingTrailerKeys = uiState.loadingTrailerKeys + cacheKey)
        viewModelScope.launch {
            val trailerKey = runCatching { getTrailerKeyUseCase(mediaId, mediaType) }.getOrNull()
            uiState =
                uiState.copy(
                    trailerKeys = uiState.trailerKeys + (cacheKey to trailerKey),
                    loadingTrailerKeys = uiState.loadingTrailerKeys - cacheKey,
                )
        }
    }

    fun retryTrending() {
        trendingJob?.cancel()
        getTrending()
    }

    private fun getTrending() {
        trendingJob =
            getTrendingUseCase()
                .onEach { resource ->
                    uiState = uiState.copy(trendingResource = resource)
                }.launchIn(viewModelScope)
    }

    private fun getPopularSeries() {
        viewModelScope.launch {
            getPopularSeriesUseCase()
                .distinctUntilChanged()
                .cachedIn(viewModelScope)
                .collect {
                    uiState.popularSeries.value = it
                }
        }
    }

    private fun getTopRatedSeries() {
        viewModelScope.launch {
            getTopRatedSeriesUseCase()
                .distinctUntilChanged()
                .cachedIn(viewModelScope)
                .collect {
                    uiState.topRatedSeries.value = it
                }
        }
    }
}
