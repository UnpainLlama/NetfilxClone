package com.netflix.clone.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.net.Uri
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navDeepLink
import com.netflix.clone.presentation.home.HomeScreen
import com.netflix.clone.presentation.home.HomeViewModel
import com.netflix.clone.presentation.movie.MovieScreen
import com.netflix.clone.presentation.movie.MovieViewModel
import com.netflix.clone.presentation.profile.MyNetflixScreen
import com.netflix.clone.presentation.profile.MyNetflixViewModel
import com.netflix.clone.presentation.search.SearchScreen
import com.netflix.clone.presentation.search.SearchViewModel
import com.netflix.clone.presentation.tv.TvScreen
import com.netflix.clone.presentation.tv.TvViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun NetflixCloneNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: Screen = Screen.Home,
) {
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable<Screen.Home> {
            val viewModel = koinViewModel<HomeViewModel>()
            HomeScreen(
                uiState = viewModel.uiState,
                onRetryTrending = viewModel::retryTrending,
                onLoadTrailer = viewModel::loadTrailer,
                autoplayPreviewsEnabled = viewModel.uiState.autoplayPreviewsEnabled,
                onToggleAutoplayPreviews = viewModel::setAutoplayPreviewsEnabled,
                navigateToMovieScreen = { id ->
                    navController.navigate(Screen.MovieScreen(id))
                },
                navigateToTvScreen = { id ->
                    navController.navigate(Screen.TvScreen(id))
                },
                navigateToSearchScreen = {
                    navController.navigate(Screen.Search)
                },
            )
        }
        composable<Screen.MyNetflix> {
            val viewModel = koinViewModel<MyNetflixViewModel>()
            MyNetflixScreen(
                uiState = viewModel.uiState,
                onMovieClick = { id -> navController.navigate(Screen.MovieScreen(id)) },
                onTvClick = { id -> navController.navigate(Screen.TvScreen(id)) },
                onSearchClick = { navController.navigate(Screen.Search) },
            )
        }
        composable<Screen.MovieScreen>(
            deepLinks =
                listOf(navDeepLink<Screen.MovieScreen>(basePath = "https://www.themoviedb.org/movie")),
        ) {
            val viewModel = koinViewModel<MovieViewModel>()
            MovieScreen(
                uiState = viewModel.uiState,
                onNavigateUp = { navController.navigateUp() },
                onToggleMyList = viewModel::toggleMyList,
                onRetry = viewModel::retry,
                onTrailerClick = { videoId ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")))
                },
            )
        }
        composable<Screen.TvScreen>(
            deepLinks =
                listOf(navDeepLink<Screen.TvScreen>(basePath = "https://www.themoviedb.org/tv")),
        ) {
            val viewModel = koinViewModel<TvViewModel>()
            TvScreen(
                uiState = viewModel.uiState,
                onNavigateUp = { navController.navigateUp() },
                onToggleMyList = viewModel::toggleMyList,
                onRetry = viewModel::retry,
                onSelectSeason = viewModel::selectSeason,
                onSelectEpisode = viewModel::selectEpisode,
                onRetrySeason = { viewModel.uiState.selectedSeasonNumber?.let(viewModel::selectSeason) },
                onTrailerClick = { videoId ->
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")))
                },
            )
        }
        composable<Screen.Search> {
            val viewModel = koinViewModel<SearchViewModel>()
            SearchScreen(
                uiState = viewModel.uiState,
                onNavigateUp = { navController.navigateUp() },
                onQueryChange = viewModel::onQueryChanged,
                onClearQuery = viewModel::clearQuery,
                onResultClick = { result ->
                    when (result.mediaType) {
                        "movie" -> result.id?.let { navController.navigate(Screen.MovieScreen(it)) }
                        "tv" -> result.id?.let { navController.navigate(Screen.TvScreen(it)) }
                    }
                },
            )
        }
    }
}
