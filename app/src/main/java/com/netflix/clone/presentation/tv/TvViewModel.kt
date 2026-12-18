package com.netflix.clone.presentation.tv

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.repository.MovieRepository
import com.netflix.clone.domain.usecase.GetSeriesDetailsUseCase
import com.netflix.clone.navigation.Screen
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

    init { getTvDetails(id) }

    private fun getTvDetails(seriesId: Int) {
        getSeriesDetailsUseCase(seriesId, appendToResponse = "credits,recommendations")
            .onEach { resource ->
                uiState = uiState.copy(tvDetailsResource = resource)
                if (resource is Resource.Success) {
                    uiState = uiState.copy(isInMyList = movieRepository.isInMyList(seriesId, "tv"))
                }
            }.launchIn(viewModelScope)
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
