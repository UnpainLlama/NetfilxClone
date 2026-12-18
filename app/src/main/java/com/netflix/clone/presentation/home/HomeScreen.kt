package com.netflix.clone.presentation.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.netflix.clone.R
import com.netflix.clone.core.utils.Resource
import com.netflix.clone.domain.model.movie.Movie
import com.netflix.clone.domain.model.series.Series
import com.netflix.clone.domain.model.trending.Trending
import com.netflix.clone.presentation.home.components.MovieListItem
import com.netflix.clone.presentation.theme.ExtendedTheme
import com.netflix.clone.presentation.theme.NetflixCloneDynamicTheme
import com.netflix.clone.presentation.theme.NetflixCloneTheme

private data class PreviewCandidate(val key: String, val mediaId: Int, val mediaType: String)

private enum class HomeMediaFilter {
    ALL,
    MOVIES,
    TV,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
    onRetryTrending: () -> Unit,
    onLoadTrailer: (Int, String) -> Unit,
    autoplayPreviewsEnabled: Boolean,
    onToggleAutoplayPreviews: (Boolean) -> Unit,
    navigateToMovieScreen: (id: Int) -> Unit,
    navigateToTvScreen: (id: Int) -> Unit,
    navigateToSearchScreen: () -> Unit,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(HomeMediaFilter.ALL) }
    var settingsExpanded by remember { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val appBarColors =
        TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = Color.Black.copy(alpha = 0.7f),
            navigationIconContentColor = ExtendedTheme.colors.neutralWhite,
            actionIconContentColor = ExtendedTheme.colors.neutralWhite,
        )
    val colorTransitionFraction by
        remember(scrollBehavior) {
            derivedStateOf {
                if (scrollBehavior.state.overlappedFraction > 0.01f) 1f else 0f
            }
        }
    val appBarContainerColor by
        animateColorAsState(
            targetValue =
                lerp(
                    appBarColors.containerColor,
                    appBarColors.scrolledContainerColor,
                    FastOutLinearInEasing.transform(colorTransitionFraction),
                ),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "AppBarColorAnimation",
        )
    val scrollState = rememberScrollState()
    val filterVisible by remember { derivedStateOf { scrollState.lastScrolledBackward || scrollState.value < 200 } }
    val featuredTitle =
        uiState.trendingResource.data.orEmpty().firstOrNull { item ->
            item.id != null &&
                when (selectedFilter) {
                    HomeMediaFilter.ALL -> item.mediaType == "movie" || item.mediaType == "tv"
                    HomeMediaFilter.MOVIES -> item.mediaType == "movie"
                    HomeMediaFilter.TV -> item.mediaType == "tv"
                }
        }
    val featuredImageUrl = featuredTitle?.backdropPath?.let { "https://image.tmdb.org/t/p/w780$it" }

    NetflixCloneDynamicTheme(
        featuredImageUrl
            ?: "https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEjZ8ohCXR_9pNW208fEDguPU1-K3Uc5fAliCB_cX3CTo9CfYBhu2uCPQ1pTTQQpEYfrlYoGoj15j3LIhblnKhta4huY3QcDmZad4E3q-51rCjRTUNbpO_4WiVBilN97cnLSFQA7KZCzjtLJ3l6-XCfmPd5rKg_GnOGSGeAu6h7tb6v91QANtnijmbuQnCX3/s4096/MV5BMjEzN2ZjYjUtZTI3NC00MzMyLWJiNDAtMDBiZGEzNTBiY2RkXkEyXkFqcGc@._V1_.jpg",
    ) {
        val colorStops =
            arrayOf(
                0.0f to MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                0.2f to MaterialTheme.colorScheme.primary.copy(alpha = 0.80f),
                1f to MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
            )

        Box(
            modifier =
                modifier
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .background(Brush.verticalGradient(colorStops = colorStops)),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(ExtendedTheme.colors.neutralBlack.copy(alpha = 0.5f)),
            )
            HomeScreenContent(
                uiState = uiState,
                featuredTitle = featuredTitle,
                selectedFilter = selectedFilter,
                onRetryTrending = onRetryTrending,
                onLoadTrailer = onLoadTrailer,
                autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                onFeaturedClick = {
                    when (featuredTitle?.mediaType) {
                        "movie" -> featuredTitle.id?.let(navigateToMovieScreen)
                        "tv" -> featuredTitle.id?.let(navigateToTvScreen)
                    }
                },
                modifier =
                    Modifier
                        .verticalScroll(scrollState)
                        .statusBarsPadding()
                        .padding(top = 96.dp),
                navigateToMovieScreen = navigateToMovieScreen,
                navigateToTvScreen = navigateToTvScreen,
            )
            Column {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        Image(
                            painter = painterResource(R.drawable.ic_netflix),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier.size(40.dp),
                        )
                    },
                    actions = {
                        IconButton(onClick = navigateToSearchScreen) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.search),
                            )
                        }
                        IconButton(onClick = { settingsExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = stringResource(R.string.home_settings),
                            )
                        }
                        DropdownMenu(
                            expanded = settingsExpanded,
                            onDismissRequest = { settingsExpanded = false },
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(stringResource(R.string.autoplay_previews))
                                        Text(
                                            stringResource(R.string.autoplay_previews_description),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                },
                                trailingIcon = {
                                    Switch(
                                        checked = autoplayPreviewsEnabled,
                                        onCheckedChange = onToggleAutoplayPreviews,
                                    )
                                },
                                onClick = { onToggleAutoplayPreviews(!autoplayPreviewsEnabled) },
                            )
                        }
                    },
                    colors = appBarColors,
                    scrollBehavior = scrollBehavior,
                )
                AnimatedVisibility(filterVisible) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .background(appBarContainerColor)
                                .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HomeMediaFilter.entries.forEach { filter ->
                            val label =
                                when (filter) {
                                    HomeMediaFilter.ALL -> stringResource(R.string.home_filter_all)
                                    HomeMediaFilter.MOVIES -> stringResource(R.string.movies)
                                    HomeMediaFilter.TV -> stringResource(R.string.tv_shows)
                                }
                            FilterChip(
                                onClick = { selectedFilter = filter },
                                label = { Text(text = label) },
                                selected = selectedFilter == filter,
                                shape = MaterialTheme.shapes.large,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedHero(
    featuredTitle: Trending?,
    onClick: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().height(430.dp)) {
        AsyncImage(
            model = (featuredTitle?.backdropPath ?: featuredTitle?.posterPath)?.let { "https://image.tmdb.org/t/p/w780$it" },
            contentDescription = featuredTitle?.title ?: featuredTitle?.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                        ),
                    ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.trending_now),
                color = ExtendedTheme.colors.neutralWhite,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = featuredTitle?.title ?: featuredTitle?.name ?: stringResource(R.string.discover_next_favourite),
                color = ExtendedTheme.colors.neutralWhite,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineLarge,
            )
            if (featuredTitle?.id != null) {
                Button(onClick = onClick, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Text(stringResource(R.string.more_info), modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeScreenContent(
    uiState: HomeUiState,
    featuredTitle: Trending?,
    selectedFilter: HomeMediaFilter,
    onRetryTrending: () -> Unit,
    onLoadTrailer: (Int, String) -> Unit,
    autoplayPreviewsEnabled: Boolean,
    onFeaturedClick: () -> Unit,
    modifier: Modifier = Modifier,
    navigateToMovieScreen: (id: Int) -> Unit,
    navigateToTvScreen: (id: Int) -> Unit,
) {
    var activePreview by remember { mutableStateOf<PreviewCandidate?>(null) }
    val onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit = { candidate, active ->
        if (active) {
            activePreview = candidate
        } else if (activePreview?.key == candidate.key) {
            activePreview = null
        }
    }
    LaunchedEffect(activePreview?.key, autoplayPreviewsEnabled) {
        activePreview?.takeIf { autoplayPreviewsEnabled }?.let { candidate ->
            onLoadTrailer(candidate.mediaId, candidate.mediaType)
        }
    }
    Column(modifier = modifier.padding(vertical = 12.dp)) {
        FeaturedHero(featuredTitle = featuredTitle, onClick = onFeaturedClick)
        if (selectedFilter != HomeMediaFilter.TV) {
            PopularMovies(
                items = uiState.popularMovies.collectAsLazyPagingItems(),
                onItemClick = navigateToMovieScreen,
                activePreview = activePreview,
                uiState = uiState,
                autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                onPreviewCandidateChange = onPreviewCandidateChange,
            )
        }
        if (selectedFilter != HomeMediaFilter.MOVIES) {
            TopRatedSeries(
                items = uiState.topRatedSeries.collectAsLazyPagingItems(),
                onItemClick = navigateToTvScreen,
                activePreview = activePreview,
                uiState = uiState,
                autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                onPreviewCandidateChange = onPreviewCandidateChange,
            )
            PopularSeries(
                items = uiState.popularSeries.collectAsLazyPagingItems(),
                onItemClick = navigateToTvScreen,
                activePreview = activePreview,
                uiState = uiState,
                autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                onPreviewCandidateChange = onPreviewCandidateChange,
            )
        }
        Trending(
            uiState = uiState,
            selectedFilter = selectedFilter,
            onItemClick = { item ->
                when (item.mediaType) {
                    "movie" -> item.id?.let(navigateToMovieScreen)
                    "tv" -> item.id?.let(navigateToTvScreen)
                }
            },
            onRetry = onRetryTrending,
            activePreview = activePreview,
            autoplayPreviewsEnabled = autoplayPreviewsEnabled,
            onPreviewCandidateChange = onPreviewCandidateChange,
        )
    }
}


@Composable
private fun HomePoster(
    mediaId: Int?,
    mediaType: String,
    posterPath: String?,
    contentDescription: String?,
    modifier: Modifier,
    uiState: HomeUiState,
    activePreview: PreviewCandidate?,
    autoplayPreviewsEnabled: Boolean,
    onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit,
    onClick: () -> Unit,
    ratio: Float = 2f / 3f,
) {
    val candidate = mediaId?.let { PreviewCandidate("$mediaType:$it", it, mediaType) }
    MovieListItem(
        onClick = {
            candidate?.let { onPreviewCandidateChange(it, false) }
            onClick()
        },
        posterPath = posterPath,
        contentDescription = contentDescription,
        modifier = modifier,
        previewKey = candidate?.key,
        previewVideoId = candidate?.let { uiState.trailerKeys[it.key] },
        previewActive = candidate?.key == activePreview?.key,
        autoplayPreviewsEnabled = autoplayPreviewsEnabled,
        onPreviewActiveChange =
            candidate?.let { target ->
                { isActive -> onPreviewCandidateChange(target, isActive) }
            },
        ratio = ratio,
    )
}

@Composable
private fun PagingFeedback(
    loadState: LoadState,
    itemCount: Int,
    onRetry: () -> Unit,
) {
    if (itemCount > 0) return
    when (loadState) {
        is LoadState.Loading -> {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Text(stringResource(R.string.home_loading_titles), color = ExtendedTheme.colors.neutralGrayLight3)
            }
        }
        is LoadState.Error -> {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(stringResource(R.string.home_load_error), color = ExtendedTheme.colors.neutralGrayLight3)
                Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
                    Text(stringResource(R.string.retry))
                }
            }
        }
        is LoadState.NotLoading -> {
            Text(
                text = stringResource(R.string.home_empty_titles),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = ExtendedTheme.colors.neutralGrayLight3,
            )
        }
    }
}

@Composable
private fun PopularMovies(
    items: LazyPagingItems<Movie>,
    onItemClick: (id: Int) -> Unit,
    activePreview: PreviewCandidate?,
    uiState: HomeUiState,
    autoplayPreviewsEnabled: Boolean,
    onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit,
) {
    PagingFeedback(items.loadState.refresh, items.itemCount, items::retry)
    if (items.itemCount > 0) {
        Column {
            SectionTitle(stringResource(R.string.popular_movies))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    count = items.itemCount,
                    key = items.itemKey(),
                    contentType = items.itemContentType(),
                ) { index ->
                    items[index]?.let { item ->
                        HomePoster(
                            mediaId = item.id,
                            mediaType = "movie",
                            posterPath = item.posterPath,
                            contentDescription = item.title,
                            modifier = Modifier.width(100.dp),
                            uiState = uiState,
                            activePreview = activePreview,
                            autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                            onPreviewCandidateChange = onPreviewCandidateChange,
                            onClick = { item.id?.let(onItemClick) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopRatedSeries(
    items: LazyPagingItems<Series>,
    onItemClick: (id: Int) -> Unit,
    activePreview: PreviewCandidate?,
    uiState: HomeUiState,
    autoplayPreviewsEnabled: Boolean,
    onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit,
) {
    PagingFeedback(items.loadState.refresh, items.itemCount, items::retry)
    if (items.itemCount > 0) {
        Column {
            SectionTitle(stringResource(R.string.top_rated_tv_shows))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    count = items.itemCount,
                    key = items.itemKey(),
                    contentType = items.itemContentType(),
                ) { index ->
                    items[index]?.let { item ->
                        HomePoster(
                            mediaId = item.id,
                            mediaType = "tv",
                            posterPath = item.posterPath,
                            contentDescription = item.name,
                            modifier = Modifier.width(100.dp),
                            uiState = uiState,
                            activePreview = activePreview,
                            autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                            onPreviewCandidateChange = onPreviewCandidateChange,
                            onClick = { item.id?.let(onItemClick) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopularSeries(
    items: LazyPagingItems<Series>,
    onItemClick: (id: Int) -> Unit,
    activePreview: PreviewCandidate?,
    uiState: HomeUiState,
    autoplayPreviewsEnabled: Boolean,
    onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit,
) {
    PagingFeedback(items.loadState.refresh, items.itemCount, items::retry)
    if (items.itemCount > 0) {
        Column {
            SectionTitle(stringResource(R.string.popular_tv_shows))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    count = items.itemCount,
                    key = items.itemKey(),
                    contentType = items.itemContentType(),
                ) { index ->
                    items[index]?.let { item ->
                        HomePoster(
                            mediaId = item.id,
                            mediaType = "tv",
                            posterPath = item.posterPath,
                            contentDescription = item.name,
                            modifier = Modifier.width(160.dp),
                            uiState = uiState,
                            activePreview = activePreview,
                            autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                            onPreviewCandidateChange = onPreviewCandidateChange,
                            onClick = { item.id?.let(onItemClick) },
                            ratio = 9f / 16f,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Trending(
    uiState: HomeUiState,
    selectedFilter: HomeMediaFilter,
    onItemClick: (Trending) -> Unit,
    onRetry: () -> Unit,
    activePreview: PreviewCandidate?,
    autoplayPreviewsEnabled: Boolean,
    onPreviewCandidateChange: (PreviewCandidate, Boolean) -> Unit,
) {
    when (val resource = uiState.trendingResource) {
        is Resource.Success -> {
            val popularList =
                resource.data.orEmpty().filter { result ->
                    result.id != null &&
                        when (selectedFilter) {
                            HomeMediaFilter.ALL -> result.mediaType == "movie" || result.mediaType == "tv"
                            HomeMediaFilter.MOVIES -> result.mediaType == "movie"
                            HomeMediaFilter.TV -> result.mediaType == "tv"
                        }
                }
            if (popularList.isNotEmpty()) {
                Column {
                    SectionTitle(stringResource(R.string.today_s_top_picks_for_you))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = popularList,
                            key = { "${it.mediaType}:${it.id}" },
                        ) { result ->
                            HomePoster(
                                mediaId = result.id,
                                mediaType = result.mediaType.orEmpty(),
                                posterPath = result.posterPath,
                                contentDescription = result.title ?: result.name,
                                modifier = Modifier.width(100.dp),
                                uiState = uiState,
                                activePreview = activePreview,
                                autoplayPreviewsEnabled = autoplayPreviewsEnabled,
                                onPreviewCandidateChange = onPreviewCandidateChange,
                                onClick = { onItemClick(result) },
                            )
                        }
                    }
                }
            } else {
                Text(
                    stringResource(R.string.home_empty_titles),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    color = ExtendedTheme.colors.neutralGrayLight3,
                )
            }
        }
        is Resource.Loading -> HomeStatusMessage(stringResource(R.string.home_loading_titles), loading = true)
        is Resource.Error -> HomeStatusMessage(stringResource(R.string.home_load_error), onRetry = onRetry)
        is Resource.Empty -> HomeStatusMessage(stringResource(R.string.home_empty_titles))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(horizontal = 16.dp).padding(top = 16.dp, bottom = 8.dp),
        color = ExtendedTheme.colors.neutralWhite,
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
private fun HomeStatusMessage(
    message: String,
    loading: Boolean = false,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        if (loading) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            Spacer(Modifier.height(8.dp))
        }
        Text(message, color = ExtendedTheme.colors.neutralGrayLight3)
        if (onRetry != null) {
            Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Preview
@Composable
private fun HomeScreenPreview() {
    NetflixCloneTheme {
        HomeScreen(
            uiState = HomeUiState(),
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(ExtendedTheme.colors.neutralBlack),
            onRetryTrending = {},
            onLoadTrailer = { _, _ -> },
            autoplayPreviewsEnabled = true,
            onToggleAutoplayPreviews = {},
            navigateToMovieScreen = {},
            navigateToTvScreen = {},
            navigateToSearchScreen = {},
        )
    }
}
