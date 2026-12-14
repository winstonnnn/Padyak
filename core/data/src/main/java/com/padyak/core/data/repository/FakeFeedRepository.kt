package com.padyak.core.data.repository

import com.padyak.core.data.sample.SampleData
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeFeedRepository @Inject constructor() : FeedRepository {

    private val posts = MutableStateFlow(SampleData.posts)

    override fun observePosts(): Flow<List<RidePost>> = posts.asStateFlow()

    override suspend fun toggleRideOn(postId: String) {
        posts.update { list ->
            list.map { post ->
                if (post.id != postId) {
                    post
                } else {
                    val liked = !post.isRideOnByMe
                    post.copy(
                        isRideOnByMe = liked,
                        rideOnCount = post.rideOnCount + if (liked) 1 else -1,
                    )
                }
            }
        }
    }

    override suspend fun addPost(post: RidePost) {
        posts.update { list -> listOf(post) + list }
    }
}
