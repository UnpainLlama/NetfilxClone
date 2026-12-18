package com.netflix.clone.presentation.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.netflix.clone.core.Constants
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.series.Episode
import com.netflix.clone.domain.model.series.SeriesDetails
import com.netflix.clone.presentation.tv.components.EpisodesListItem
import com.netflix.clone.presentation.theme.ExtendedTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvScreen(
    uiState: TvUiState,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit,
    onToggleMyList: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Episode) -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("TV show details") },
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
        when (val resource = uiState.tvDetailsResource) {
            is Resource.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ExtendedTheme.colors.systemRed)
            }
            is Resource.Empty -> Unit
            is Resource.Error -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Unable to load this show. Check your connection and try again.", color = MaterialTheme.colorScheme.error)
            }
            is Resource.Success -> resource.data?.let { details ->
                TvContent(
                    details = details,
                    uiState = uiState,
                    onToggleMyList = onToggleMyList,
                    onSelectSeason = onSelectSeason,
                    onSelectEpisode = onSelectEpisode,
                    onWatchTrailer = {
                        uiState.trailerKey?.let { uriHandler.openUri("https://www.youtube.com/watch?v=$it") }
                    },
                    modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
                )
            }
        }
    }
}

@Composable
private fun TvContent(
    details: SeriesDetails,
    uiState: TvUiState,
    onToggleMyList: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Episode) -> Unit,
    onWatchTrailer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var seasonMenuExpanded by remember { mutableStateOf(false) }
    Column(modifier.padding(bottom = 28.dp)) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(details.backdropPath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                .crossfade(true).build(),
            contentDescription = details.name,
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
            contentScale = ContentScale.Crop,
        )
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(details.seasons.orEmpty().firstOrNull { it.seasonNumber == uiState.selectedSeasonNumber }?.posterPath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" }
                        ?: details.backdropPath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                    .crossfade(true).build(),
                contentDescription = "${details.name} poster",
                modifier = Modifier.width(104.dp).aspectRatio(2f / 3f),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(details.name.orEmpty(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    listOfNotNull(
                        details.firstAirDate?.take(4),
                        details.numberOfSeasons?.let { "${it} seasons" },
                        details.episodeRuntime?.takeIf { it > 0 }?.let { "${it} min/episode" },
                        details.voteAverage?.takeIf { it > 0 }?.let { "★ %.1f/10".format(it) },
                    ).joinToString(" • "),
                    color = ExtendedTheme.colors.neutralGrayLight2,
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (!details.genres.isNullOrBlank()) Text(details.genres, color = ExtendedTheme.colors.neutralGrayLight2, style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onWatchTrailer, enabled = uiState.trailerKey != null) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(when { uiState.trailerKey != null -> "Watch trailer on YouTube"; uiState.isLoadingTrailer -> "Finding trailer…"; else -> "Trailer unavailable" })
            }
            Button(onClick = onToggleMyList) {
                Icon(if (uiState.isInMyList) Icons.Default.Check else Icons.Default.Add, contentDescription = null)
                Text(if (uiState.isInMyList) "In My List" else "My List")
            }
            Text(details.overview?.takeIf { it.isNotBlank() } ?: "No synopsis is available.", style = MaterialTheme.typography.bodyLarge)
        }
        Column(Modifier.fillMaxWidth().padding(top = 20.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box {
                    Button(onClick = { seasonMenuExpanded = true }) {
                        val selected = details.seasons.orEmpty().firstOrNull { it.seasonNumber == uiState.selectedSeasonNumber }
                        Text(selected?.name ?: "Select season")
                    }
                    DropdownMenu(expanded = seasonMenuExpanded, onDismissRequest = { seasonMenuExpanded = false }) {
                        details.seasons.orEmpty().filter { it.seasonNumber != null }.forEach { season ->
                            DropdownMenuItem(
                                text = { Text(season.name ?: "Season ${season.seasonNumber}") },
                                onClick = {
                                    seasonMenuExpanded = false
                                    season.seasonNumber?.let(onSelectSeason)
                                },
                            )
                        }
                    }
                }
                Text("${uiState.episodes.size} episodes", color = ExtendedTheme.colors.neutralGrayLight2)
            }
            when {
                uiState.isLoadingEpisodes -> Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ExtendedTheme.colors.systemRed)
                }
                uiState.episodesError != null -> Text(uiState.episodesError, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
                uiState.episodes.isEmpty() -> Text("No episodes listed for this season.", Modifier.padding(16.dp), color = ExtendedTheme.colors.neutralGrayLight2)
                else -> uiState.episodes.forEach { episode ->
                    EpisodesListItem(
                        name = "${episode.episodeNumber ?: ""}. ${episode.name ?: "Episode"}",
                        duration = episode.runtime?.let { "${it} min" } ?: episode.airDate.orEmpty(),
                        backdropPath = episode.stillPath,
                        overview = episode.overview.orEmpty(),
                        isSelected = episode.id == uiState.selectedEpisodeId,
                        onClick = { onSelectEpisode(episode) },
                    )
                }
            }
        }
    }
}
