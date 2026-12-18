package com.netflix.clone.presentation.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netflix.clone.domain.repository.MovieRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchViewModel(
    private val movieRepository: MovieRepository,
) : ViewModel() {
    var uiState by mutableStateOf(SearchUiState())
        private set
    private var searchJob: Job? = null

    fun onQueryChanged(query: String) {
        uiState = uiState.copy(query = query, results = emptyList(), isLoading = false, errorMessage = null)
        searchJob?.cancel()
        if (query.isBlank()) {
            uiState = uiState.copy(results = emptyList(), isLoading = false, hasSearched = false)
            return
        }
        searchJob = viewModelScope.launch {
            delay(350)
            uiState = uiState.copy(isLoading = true, hasSearched = true)
            try {
                val results = movieRepository.searchMulti(query.trim()).filter { it.id != null && (it.mediaType == "movie" || it.mediaType == "tv") }
                uiState = uiState.copy(results = results, isLoading = false, hasSearched = true)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    results = emptyList(),
                    isLoading = false,
                    hasSearched = true,
                    errorMessage = exception.message ?: "Search failed. Check your connection and try again.",
                )
            }
        }
    }

    fun clearQuery() = onQueryChanged("")
}
