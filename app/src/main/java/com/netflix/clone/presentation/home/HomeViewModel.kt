package com.netflix.clone.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.Job
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.netflix.clone.domain.usecase.GetPopularMoviesUseCase
import com.netflix.clone.domain.usecase.GetPopularSeriesUseCase
import com.netflix.clone.domain.usecase.GetTopRatedSeriesUseCase
import com.netflix.clone.domain.usecase.GetTrendingUseCase
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getPopularMoviesUseCase: GetPopularMoviesUseCase,
    private val getTrendingUseCase: GetTrendingUseCase,
    private val getPopularSeriesUseCase: GetPopularSeriesUseCase,
    private val getTopRatedSeriesUseCase: GetTopRatedSeriesUseCase,
) : ViewModel() {
    var uiState by mutableStateOf(HomeUiState())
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

    fun retryTrending() = getTrending()

    private fun getTrending() {
        trendingJob?.cancel()
        trendingJob = getTrendingUseCase()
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
