package com.padyak.feature.grouprides.list

import com.padyak.core.domain.model.GroupRide
import com.padyak.core.domain.model.Pace

data class GroupRidesState(
    val selectedPace: Pace? = null, // null = "All"
    val rides: List<GroupRide> = emptyList(),
)

sealed interface GroupRidesIntent {
    data class PaceSelected(val pace: Pace?) : GroupRidesIntent
    data class RideClicked(val rideId: String) : GroupRidesIntent
    data object CreateClicked : GroupRidesIntent
}

sealed interface GroupRidesEffect {
    data class OpenRide(val rideId: String) : GroupRidesEffect
    data class ShowMessage(val message: String) : GroupRidesEffect
}
