package com.padyak.feature.feed

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.GetFeedPostsUseCase
import com.padyak.core.domain.usecase.GetUpcomingGroupRideUseCase
import com.padyak.core.domain.usecase.ToggleRideOnUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    getFeedPosts: GetFeedPostsUseCase,
    getUpcomingGroupRide: GetUpcomingGroupRideUseCase,
    private val toggleRideOn: ToggleRideOnUseCase,
) : MviViewModel<FeedState, FeedIntent, FeedEffect>(FeedState()) {

    init {
        viewModelScope.launch {
            combine(getFeedPosts(), getUpcomingGroupRide()) { posts, upcoming ->
                posts to upcoming
            }.collect { (posts, upcoming) ->
                setState { copy(isLoading = false, posts = posts, upcomingRide = upcoming) }
            }
        }
    }

    override fun onIntent(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.RideOnClicked -> viewModelScope.launch { toggleRideOn(intent.postId) }
            is FeedIntent.UpcomingRideClicked -> sendEffect(FeedEffect.OpenGroupRide(intent.rideId))
        }
    }
}
