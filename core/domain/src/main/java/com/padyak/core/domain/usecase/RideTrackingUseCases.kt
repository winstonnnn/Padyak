package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.PostVisibility
import com.padyak.core.domain.model.RidePost
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.repository.FeedRepository
import com.padyak.core.domain.repository.ProfileRepository
import com.padyak.core.domain.repository.RideTrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ObserveRideSessionUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke(): Flow<RideSession> = repository.observeSession()
}

class StartRideUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke() = repository.start()
}

class PauseRideUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke() = repository.pause()
}

class ResumeRideUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke() = repository.resume()
}

class FinishRideUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke() = repository.finish()
}

class GetLastFinishedRideUseCase @Inject constructor(
    private val repository: RideTrackingRepository,
) {
    operator fun invoke(): Flow<FinishedRide?> = repository.observeLastFinishedRide()
}

/**
 * Turns the finished ride into a feed post.
 * Private rides (ONLY_ME) are kept out of the feed in v1.
 */
class SaveRideUseCase @Inject constructor(
    private val trackingRepository: RideTrackingRepository,
    private val feedRepository: FeedRepository,
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(title: String, visibility: PostVisibility) {
        val ride = trackingRepository.observeLastFinishedRide().first() ?: return
        if (visibility == PostVisibility.ONLY_ME) return

        val profile = profileRepository.observeProfile().first()
        val post = RidePost(
            id = "post-${System.currentTimeMillis()}",
            authorName = profile.name,
            authorInitials = profile.initials,
            subtitle = "${profile.clubName} · Just now · ${profile.location}",
            title = title.ifBlank { "Morning ride" },
            stats = ride.stats,
            route = ride.route,
            rideOnCount = 0,
            commentCount = 0,
            isRideOnByMe = false,
        )
        feedRepository.addPost(post)
    }
}
