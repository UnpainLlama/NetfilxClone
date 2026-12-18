package com.netflix.clone.presentation.movie

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netflix.clone.domain.repository.MovieRepository
import com.netflix.clone.domain.usecase.GetMovieDetailsUseCase
import com.netflix.clone.navigation.Screen
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MovieViewModel(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val movieRepository: MovieRepository,
) : ViewModel() {
    var uiState by mutableStateOf(MovieUiState())
        private set
    private val id: Int = savedStateHandle.toRoute<Screen.MovieScreen>().id

    init { getMovieDetails(id) }

    private fun getMovieDetails(id: Int) {
        getMovieDetailsUseCase(movieId = id, appendToResponse = "credits,recommendations")
            .onEach { resource ->
                uiState = uiState.copy(movieDetailsResource = resource)
                if (resource is com.netflix.clone.core.utils.Resource.Success) {
                    uiState = uiState.copy(isInMyList = movieRepository.isInMyList(id, "movie"))
                }
            }.launchIn(viewModelScope)
    }

    fun toggleMyList() {
        viewModelScope.launch {
            val details = (uiState.movieDetailsResource as? com.netflix.clone.core.utils.Resource.Success)?.data
                ?: return@launch
            if (movieRepository.isInMyList(id, "movie")) {
                movieRepository.removeFromMyList(id, "movie")
                uiState = uiState.copy(isInMyList = false)
            } else {
                movieRepository.addToMyList(id, "movie", details.posterPath)
                uiState = uiState.copy(isInMyList = true)
            }
        }
    }
}
