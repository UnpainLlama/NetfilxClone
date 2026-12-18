package com.netflix.clone.presentation.search

import com.netflix.clone.data.remote.dto.search.SearchResultDto

data class SearchUiState(
    val query: String = "",
    val results: List<SearchResultDto> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null,
)
