package com.netflix.clone.presentation.tv.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.netflix.clone.core.Constants
import com.netflix.clone.presentation.theme.ExtendedTheme

@Composable
fun EpisodesListItem(
    name: String,
    duration: String,
    backdropPath: String?,
    overview: String,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .background(if (isSelected) ExtendedTheme.colors.neutralGrayDark1 else Color.Transparent)
            .clickable(onClick = onClick),
    ) {
        ListItem(
            headlineContent = { Text(name) },
            supportingContent = { Text(duration) },
            leadingContent = {
                Box {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(backdropPath?.let { "${Constants.TMDB_POSTER_PREFIX}$it" })
                            .crossfade(true).build(),
                        contentDescription = "$name thumbnail",
                        modifier = Modifier.width(120.dp).aspectRatio(16f / 9f).clip(MaterialTheme.shapes.extraSmall),
                        contentScale = ContentScale.Crop,
                    )
                    if (isSelected) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Selected episode", modifier = Modifier.size(32.dp).align(Alignment.Center))
                    }
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
        if (overview.isNotBlank()) {
            Text(
                text = overview,
                modifier = Modifier.padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 12.dp),
                color = ExtendedTheme.colors.neutralGrayLight2,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
