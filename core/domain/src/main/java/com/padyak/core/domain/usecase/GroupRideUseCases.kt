package com.padyak.core.domain.usecase

import com.padyak.core.domain.model.GroupRide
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
