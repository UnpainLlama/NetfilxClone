package com.netflix.clone.presentation.movie

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.repository.MovieRepository
import com.netflix.clone.domain.usecase.GetMovieDetailsUseCase
import com.netflix.clone.domain.usecase.GetTrailerKeyUseCase
import com.netflix.clone.navigation.Screen
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class MovieViewModel(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetailsUseCase: GetMovieDetailsUseCase,
    private val movieRepository: MovieRepository,
    private val getTrailerKeyUseCase: GetTrailerKeyUseCase,
) : ViewModel() {
    var uiState by mutableStateOf(MovieUiState())
        private set
    private val id: Int = savedStateHandle.toRoute<Screen.MovieScreen>().id

    init {
        loadDetails()
    }

    fun retry() = loadDetails()

    private fun loadDetails() {
        getMovieDetailsUseCase(movieId = id, appendToResponse = "credits,recommendations")
            .onEach { resource ->
                uiState = uiState.copy(movieDetailsResource = resource)
                if (resource is Resource.Success) {
                    uiState = uiState.copy(
                        isInMyList = movieRepository.isInMyList(id, "movie"),
                        trailerVideoId = runCatching { getTrailerKeyUseCase(id, "movie") }.getOrNull(),
                    )
                }
            }.launchIn(viewModelScope)
    }

    fun toggleMyList() {
        viewModelScope.launch {
            val details = (uiState.movieDetailsResource as? Resource.Success)?.data ?: return@launch
            val saved = movieRepository.isInMyList(id, "movie")
            if (saved) {
                movieRepository.removeFromMyList(id, "movie")
            } else {
                movieRepository.addToMyList(id, "movie", details.posterPath)
            }
            uiState = uiState.copy(isInMyList = !saved)
        }
    }
}
