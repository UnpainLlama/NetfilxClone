package com.netflix.clone.presentation.movie

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.movie.MovieDetails
import com.netflix.clone.presentation.theme.ExtendedTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieScreen(
    uiState: MovieUiState,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit,
    onToggleMyList: () -> Unit,
    onRetry: () -> Unit,
    onTrailerClick: (String) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Title details") },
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
        },
        containerColor = ExtendedTheme.colors.neutralBlack,
        contentColor = ExtendedTheme.colors.neutralWhite,
    ) { padding ->
        when (val resource = uiState.movieDetailsResource) {
            is Resource.Empty -> DetailMessage("No movie selected.", Modifier.padding(padding))
            is Resource.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ExtendedTheme.colors.systemRed)
            }
            is Resource.Error -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Couldn't load this title. Check your connection and try again.")
                Button(onClick = onRetry) { Text("Retry") }
            }
            is Resource.Success -> resource.data?.let { details ->
                MovieDetailsContent(
                    details = details,
                    isInMyList = uiState.isInMyList,
                    trailerVideoId = uiState.trailerVideoId,
                    onToggleMyList = onToggleMyList,
                    onTrailerClick = onTrailerClick,
                    modifier = Modifier.fillMaxSize().padding(padding),
                )
            }
        }
    }
}

@Composable
private fun DetailMessage(message: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message) }
}

@Composable
private fun MovieDetailsContent(
    details: MovieDetails,
    isInMyList: Boolean,
    trailerVideoId: String?,
    onToggleMyList: () -> Unit,
    onTrailerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier) {
        item {
            val imagePath = details.backdropPath ?: details.posterPath
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imagePath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                    .crossfade(true)
                    .build(),
                contentDescription = details.title,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                contentScale = ContentScale.Crop,
            )
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(details.title.orEmpty(), fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
                val metadata = buildList {
                    details.releaseDate?.take(4)?.takeIf(String::isNotBlank)?.let(::add)
                    details.runtime?.takeIf { it > 0 }?.let { add("${it / 60}h ${it % 60}m") }
                    details.voteAverage?.takeIf { it > 0 }?.let { add("★ %.1f / 10".format(it)) }
                }
                if (metadata.isNotEmpty()) Text(metadata.joinToString("  •  "), color = ExtendedTheme.colors.neutralGrayLight2)
                if (!details.genres.isNullOrBlank()) Text(details.genres, color = ExtendedTheme.colors.neutralGrayLight2)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { trailerVideoId?.let(onTrailerClick) },
                        enabled = trailerVideoId != null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text(if (trailerVideoId == null) "Trailer unavailable" else "Watch trailer")
                    }
                    OutlinedButton(onClick = onToggleMyList, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(if (isInMyList) "In My List" else "My List")
                    }
                }
                if (!details.overview.isNullOrBlank()) {
                    Text("Synopsis", fontWeight = FontWeight.SemiBold)
                    Text(details.overview, color = ExtendedTheme.colors.neutralGrayLight2)
                }
                if (!details.cast.isNullOrBlank()) Text("Starring: ${details.cast}", color = ExtendedTheme.colors.neutralGrayLight2)
                if (!details.directors.isNullOrBlank()) Text("Director: ${details.directors}", color = ExtendedTheme.colors.neutralGrayLight2)
            }
        }
    }
}
