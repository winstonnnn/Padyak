package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFeedPostsUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
) {
    operator fun invoke(): Flow<List<RidePost>> = feedRepository.observePosts()
}

class ToggleRideOnUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
) {
    suspend operator fun invoke(postId: String) = feedRepository.toggleRideOn(postId)
}
