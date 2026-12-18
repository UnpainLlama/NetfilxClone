package com.netflix.clone.presentation.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.netflix.clone.domain.usecase.GetNowPlayingMoviesUseCase
import com.netflix.clone.domain.usecase.GetSavedListUseCase
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MyNetflixViewModel(
    private val getSavedListUseCase: GetSavedListUseCase,
    private val getNowPlayingMoviesUseCase: GetNowPlayingMoviesUseCase,
) : ViewModel() {
    var uiState by mutableStateOf(MyNetflixUiState())
        private set

    init {
        getMyList()
        getNowPlayingMovies()
    }

    private fun getMyList() {
        viewModelScope.launch {
            getSavedListUseCase()
                .distinctUntilChanged()
                .cachedIn(viewModelScope)
                .collect { uiState.myList.value = it }
        }
    }

    private fun getNowPlayingMovies() {
        viewModelScope.launch {
            getNowPlayingMoviesUseCase()
                .distinctUntilChanged()
                .cachedIn(viewModelScope)
                .collect { uiState.nowPlayingMovies.value = it }
        }
    }
}
