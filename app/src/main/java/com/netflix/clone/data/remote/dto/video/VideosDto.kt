package com.netflix.clone.data.remote.dto.video

import com.google.gson.annotations.SerializedName

data class VideosDto(
    val results: List<VideoResultDto> = emptyList(),
)

data class VideoResultDto(
    val key: String? = null,
    val site: String? = null,
    val type: String? = null,
    val official: Boolean? = null,
    @SerializedName("published_at")
    val publishedAt: String? = null,
)
