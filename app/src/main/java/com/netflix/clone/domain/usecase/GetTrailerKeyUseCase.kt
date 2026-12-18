package com.netflix.clone.domain.usecase

import com.netflix.clone.domain.repository.MovieRepository

class GetTrailerKeyUseCase(
    private val movieRepository: MovieRepository,
) {
    suspend operator fun invoke(
        mediaId: Int,
        mediaType: String,
    ): String? = movieRepository.getTrailerKey(mediaId, mediaType)
}
