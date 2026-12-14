package com.padyak.core.data.repository

import com.padyak.core.data.sample.SampleData
import com.padyak.core.domain.model.GroupRide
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
}
