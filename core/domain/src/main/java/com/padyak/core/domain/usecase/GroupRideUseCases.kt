package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.NewGroupRide
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.repository.GroupRideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Group rides near the user. Pass a [pace] to filter, or null for all. */
class GetGroupRidesUseCase @Inject constructor(
    private val repository: GroupRideRepository,
) {
    operator fun invoke(pace: Pace?): Flow<List<GroupRide>> =
        repository.observeGroupRides().map { rides ->
            if (pace == null) rides else rides.filter { it.pace == pace }
        }
}

class GetGroupRideUseCase @Inject constructor(
    private val repository: GroupRideRepository,
) {
    operator fun invoke(id: String): Flow<GroupRide?> = repository.observeGroupRide(id)
}

/** The next group ride to highlight at the top of the feed. */
class GetUpcomingGroupRideUseCase @Inject constructor(
    private val repository: GroupRideRepository,
) {
    operator fun invoke(): Flow<GroupRide?> =
        repository.observeGroupRides().map { rides -> rides.firstOrNull() }
}

class ToggleJoinGroupRideUseCase @Inject constructor(
    private val repository: GroupRideRepository,
) {
    suspend operator fun invoke(id: String) = repository.toggleJoin(id)
}

/** Checks the form, then creates the ride. */
class CreateGroupRideUseCase @Inject constructor(
    private val repository: GroupRideRepository,
) {
    sealed interface Result {
        data class Created(val rideId: String) : Result
        data class Invalid(val message: String) : Result
    }

    suspend operator fun invoke(ride: NewGroupRide, nowMillis: Long = System.currentTimeMillis()): Result {
        val error = when {
            ride.title.isBlank() -> "Give your ride a name"
            ride.meetUpPlace.isBlank() -> "Where do riders meet?"
            ride.distanceKm <= 0 -> "Enter the distance in km"
            ride.distanceKm > 500 -> "That's a long ride! Enter up to 500 km"
            ride.startsAtMillis <= nowMillis -> "Pick a date and time in the future"
            else -> null
        }
        if (error != null) return Result.Invalid(error)

        val clean = ride.copy(
            title = ride.title.trim(),
            meetUpPlace = ride.meetUpPlace.trim(),
            finishPlace = ride.finishPlace.trim(),
        )
        return Result.Created(repository.createGroupRide(clean))
    }
}
