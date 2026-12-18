package com.netflix.clone.domain.usecase

import androidx.paging.PagingData
import androidx.paging.map
import com.netflix.clone.data.remote.mapper.toUserList
import com.netflix.clone.domain.model.list.UserList
import com.netflix.clone.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetSavedListUseCase(
    private val movieRepository: MovieRepository,
) {
    suspend operator fun invoke(): Flow<PagingData<UserList>> =
        movieRepository.getSavedList().map { pagingData ->
            pagingData.map { it.toUserList() }
        }
}
