package com.netflix.clone.presentation.tv

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.netflix.clone.core.Constants
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.series.SeriesDetails
import com.netflix.clone.domain.model.series.SeriesEpisode
import com.netflix.clone.domain.model.series.SeriesSeason
import com.netflix.clone.presentation.theme.ExtendedTheme
import com.netflix.clone.presentation.tv.components.EpisodesListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TvScreen(
    uiState: TvUiState,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit,
    onToggleMyList: () -> Unit,
    onRetry: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onRetrySeason: () -> Unit,
    onTrailerClick: (String) -> Unit,
) {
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
            is Resource.Empty -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No TV show selected.")
            }
            is Resource.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ExtendedTheme.colors.systemRed)
            }
            is Resource.Error -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Couldn't load this TV show. Check your connection and try again.")
                Button(onClick = onRetry) { Text("Retry") }
            }
            is Resource.Success -> resource.data?.let { details ->
                TvDetailsContent(
                    details = details,
                    uiState = uiState,
                    onToggleMyList = onToggleMyList,
                    onSelectSeason = onSelectSeason,
                    onSelectEpisode = onSelectEpisode,
                    onRetrySeason = onRetrySeason,
                    onTrailerClick = onTrailerClick,
                    modifier = Modifier.fillMaxSize().padding(padding),
                )
            }
        }
    }
}

@Composable
private fun TvDetailsContent(
    details: SeriesDetails,
    uiState: TvUiState,
    onToggleMyList: () -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onRetrySeason: () -> Unit,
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
                contentDescription = details.name,
                modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f),
                contentScale = ContentScale.Crop,
            )
        }
        item {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(details.name.orEmpty(), fontWeight = FontWeight.Bold, style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
                val metadata = buildList {
                    details.firstAirDate?.take(4)?.takeIf(String::isNotBlank)?.let(::add)
                    details.numberOfSeasons?.let { add("$it seasons") }
                    details.voteAverage?.takeIf { it > 0 }?.let { add("★ %.1f / 10".format(it)) }
                }
                if (metadata.isNotEmpty()) Text(metadata.joinToString("  •  "), color = ExtendedTheme.colors.neutralGrayLight2)
                if (!details.genres.isNullOrBlank()) Text(details.genres, color = ExtendedTheme.colors.neutralGrayLight2)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { uiState.trailerVideoId?.let(onTrailerClick) },
                        enabled = uiState.trailerVideoId != null,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Text(if (uiState.trailerVideoId == null) "Trailer unavailable" else "Watch trailer")
                    }
                    OutlinedButton(onClick = onToggleMyList, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Text(if (uiState.isInMyList) "In My List" else "My List")
                    }
                }
                if (!details.overview.isNullOrBlank()) {
                    Text("Synopsis", fontWeight = FontWeight.SemiBold)
                    Text(details.overview, color = ExtendedTheme.colors.neutralGrayLight2)
                }
                if (!details.casts.isNullOrBlank()) Text("Starring: ${details.casts}", color = ExtendedTheme.colors.neutralGrayLight2)
                if (!details.createdBy.isNullOrBlank()) Text("Created by: ${details.createdBy}", color = ExtendedTheme.colors.neutralGrayLight2)
                Text("Episodes", fontWeight = FontWeight.SemiBold, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                SeasonSelector(
                    seasons = details.seasons.orEmpty(),
                    selectedSeasonNumber = uiState.selectedSeasonNumber,
                    onSelectSeason = onSelectSeason,
                )
            }
        }
        when (val episodes = uiState.episodesResource) {
            is Resource.Empty -> item { Text("Select a season to view episodes.", Modifier.padding(20.dp)) }
            is Resource.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ExtendedTheme.colors.systemRed)
                }
            }
            is Resource.Error -> item {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("Couldn't load episodes.")
                    Button(onClick = onRetrySeason) { Text("Retry") }
                }
            }
            is Resource.Success -> {
                val episodeList = episodes.data.orEmpty()
                if (episodeList.isEmpty()) {
                    item { Text("No episodes are listed for this season.", Modifier.padding(20.dp)) }
                } else {
                    items(episodeList, key = { it.id }) { episode ->
                        EpisodesListItem(
                            name = "${episode.episodeNumber}. ${episode.name}",
                            duration = episode.runtime?.let { "$it min" } ?: episode.airDate.orEmpty(),
                            backdropPath = episode.stillPath,
                            overview = episode.overview,
                            onClick = { onSelectEpisode(episode.id) },
                        )
                        if (uiState.selectedEpisodeId == episode.id) {
                            Text(
                                "Selected episode",
                                Modifier.fillMaxWidth().padding(start = 152.dp, bottom = 8.dp),
                                color = ExtendedTheme.colors.systemRed,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeasonSelector(
    seasons: List<SeriesSeason>,
    selectedSeasonNumber: Int?,
    onSelectSeason: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSeason = seasons.firstOrNull { it.seasonNumber == selectedSeasonNumber }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = seasons.isNotEmpty()) {
            Text(selectedSeason?.name ?: "Choose season")
            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            seasons.forEach { season ->
                val number = season.seasonNumber ?: return@forEach
                DropdownMenuItem(
                    text = { Text(season.name ?: "Season $number") },
                    onClick = {
                        expanded = false
                        onSelectSeason(number)
                    },
                )
            }
        }
    }
}
