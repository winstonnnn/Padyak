package com.padyak.core.data.repository

import com.padyak.core.data.sample.SampleData
import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.NewGroupRide
import com.padyak.core.domain.model.RideStop
import com.padyak.core.domain.model.StopType
import com.padyak.core.domain.repository.GroupRideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeGroupRideRepository @Inject constructor() : GroupRideRepository {

    private val rides = MutableStateFlow(SampleData.groupRides)

    override fun observeGroupRides(): Flow<List<GroupRide>> = rides

    override fun observeGroupRide(id: String): Flow<GroupRide?> =
        rides.map { list -> list.find { it.id == id } }

    override suspend fun toggleJoin(id: String) {
        rides.update { list ->
            list.map { ride ->
                if (ride.id != id) {
                    ride
                } else {
                    val joined = !ride.isJoinedByMe
                    ride.copy(
                        isJoinedByMe = joined,
                        joinedCount = ride.joinedCount + if (joined) 1 else -1,
                    )
                }
            }
        }
    }

    override suspend fun createGroupRide(ride: NewGroupRide): String {
        val id = "ride-${System.currentTimeMillis()}"
        val created = GroupRide(
            id = id,
            title = ride.title,
            hostName = "You",
            dayLabel = "NEW",
            timeLabel = "",
            dateLabel = "New ride",
            distanceKm = ride.distanceKm,
            pace = ride.pace,
            paceRange = "",
            climbMeters = 0,
            joinedCount = 1,
            isJoinedByMe = true,
            isNoDrop = ride.isNoDrop,
            stops = listOf(RideStop(StopType.MEET_UP, ride.meetUpPlace)),
            route = emptyList(),
        )
        rides.update { it + created }
        return id
    }
}
