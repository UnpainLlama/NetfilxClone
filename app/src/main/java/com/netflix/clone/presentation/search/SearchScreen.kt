package com.netflix.clone.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.netflix.clone.core.Constants
import com.netflix.clone.data.remote.dto.search.SearchResultDto
import com.netflix.clone.presentation.theme.ExtendedTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onResultClick: (SearchResultDto) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Search") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateUp) {
                            Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = ExtendedTheme.colors.neutralBlack,
                        titleContentColor = ExtendedTheme.colors.neutralWhite,
                        navigationIconContentColor = ExtendedTheme.colors.neutralWhite,
                    ),
                )
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true,
                    placeholder = { Text("Search movies and TV shows") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = onClearQuery) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                )
            }
        },
        containerColor = ExtendedTheme.colors.neutralBlack,
        contentColor = ExtendedTheme.colors.neutralWhite,
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when {
                uiState.isLoading -> CircularProgressIndicator(
                    Modifier.align(Alignment.CenterHorizontally).padding(24.dp),
                )
                uiState.errorMessage != null -> Text(
                    uiState.errorMessage,
                    Modifier.padding(20.dp),
                    color = MaterialTheme.colorScheme.error,
                )
                uiState.hasSearched && uiState.results.isEmpty() -> Text(
                    "No matching movies or TV shows found.",
                    Modifier.padding(20.dp),
                    color = ExtendedTheme.colors.neutralGrayLight2,
                )
                uiState.query.isBlank() -> Text(
                    "Search the TMDb catalogue for movies and TV shows.",
                    Modifier.padding(20.dp),
                    color = ExtendedTheme.colors.neutralGrayLight2,
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(uiState.results, key = { "${it.mediaType}-${it.id}" }) { result ->
                        SearchResultRow(result) { onResultClick(result) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(result: SearchResultDto, onClick: () -> Unit) {
    val title = result.title ?: result.name ?: "Untitled"
    val year = (result.releaseDate ?: result.firstAirDate)?.take(4)
    val image = result.posterPath ?: result.backdropPath
    Card(
        onClick = onClick,
        enabled = result.mediaType == "movie" || result.mediaType == "tv",
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = ExtendedTheme.colors.neutralGrayDark2),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(image?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                    .crossfade(true).build(),
                contentDescription = title,
                modifier = Modifier.size(width = 64.dp, height = 92.dp),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold, color = ExtendedTheme.colors.neutralWhite)
                Text(
                    listOfNotNull(result.mediaType?.replaceFirstChar(Char::uppercase), year).joinToString(" • "),
                    color = ExtendedTheme.colors.neutralGrayLight2,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (!result.overview.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        result.overview,
                        color = ExtendedTheme.colors.neutralGrayLight2,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                    )
                }
            }
        }
    }
}
