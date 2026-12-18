package com.netflix.clone.presentation.home.components

import androidx.annotation.FloatRange
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.focusable
import androidx.compose.ui.input.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.netflix.clone.core.Constants
import com.netflix.clone.presentation.theme.NetflixCloneTheme
import kotlinx.coroutines.delay

@Composable
fun MovieListItem(
    onClick: () -> Unit,
    posterPath: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    previewKey: String? = null,
    previewVideoId: String? = null,
    previewActive: Boolean = false,
    autoplayPreviewsEnabled: Boolean = false,
    onPreviewActiveChange: ((Boolean) -> Unit)? = null,
    @FloatRange(from = 0.0, fromInclusive = false) ratio: Float = 2f / 3f,
) {
    val rootView = LocalView.current.rootView
    val currentOnPreviewActiveChange by rememberUpdatedState(onPreviewActiveChange)
    var isFocused by remember(previewKey) { mutableStateOf(false) }
    var isCentered by remember(previewKey) { mutableStateOf(false) }
    var showPreview by remember(previewVideoId) { mutableStateOf(false) }
    var previewUnavailable by remember(previewVideoId) { mutableStateOf(false) }

    LaunchedEffect(isFocused, isCentered, previewKey) {
        if (previewKey != null) {
            currentOnPreviewActiveChange?.invoke(isFocused || isCentered)
        }
    }

    DisposableEffect(previewKey) {
        onDispose {
            if (previewKey != null) currentOnPreviewActiveChange?.invoke(false)
        }
    }

    LaunchedEffect(previewActive, previewVideoId, autoplayPreviewsEnabled) {
        showPreview = false
        if (previewActive && autoplayPreviewsEnabled && !previewVideoId.isNullOrBlank()) {
            delay(1_800)
            showPreview = true
        }
    }

    Card(
        onClick = onClick,
        modifier =
            modifier
                .aspectRatio(ratio)
                .onGloballyPositioned { coordinates ->
                    if (previewKey != null) {
                        val width = rootView.width
                        val height = rootView.height
                        if (width > 0 && height > 0) {
                            val center = Offset(width / 2f, height / 2f)
                            isCentered = coordinates.boundsInWindow().contains(center)
                        }
                    }
                }
                .onFocusChanged { isFocused = it.isFocused }
                .focusable(),
    ) {
        androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalContext.current)
                        .data(posterPath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                        .crossfade(true)
                        .build(),
                contentDescription = contentDescription,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio),
                contentScale = ContentScale.Crop,
            )
            if (showPreview && !previewUnavailable && previewVideoId != null) {
                YouTubePreview(
                    videoId = previewVideoId,
                    onPosterClick = onClick,
                    onUnavailable = { previewUnavailable = true },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Preview
@Composable
private fun MovieListItemPreview() {
    NetflixCloneTheme {
        MovieListItem(onClick = {}, posterPath = null)
    }
}
