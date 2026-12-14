package com.padyak.feature.feed

import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.RidePost

// MVI contract for the Feed screen: State + Intent + Effect in one place.

data class FeedState(
    val isLoading: Boolean = true,
    val upcomingRide: GroupRide? = null,
    val posts: List<RidePost> = emptyList(),
)

sealed interface FeedIntent {
    data class RideOnClicked(val postId: String) : FeedIntent
    data class UpcomingRideClicked(val rideId: String) : FeedIntent
}

sealed interface FeedEffect {
    data class OpenGroupRide(val rideId: String) : FeedEffect
}
