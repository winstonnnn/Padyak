package com.padyak.feature.grouprides.detail

import com.padyak.core.domain.model.GroupRide

data class GroupRideDetailState(
    val isLoading: Boolean = true,
    val ride: GroupRide? = null,
)

sealed interface GroupRideDetailIntent {
    data object JoinClicked : GroupRideDetailIntent
    data object ShareClicked : GroupRideDetailIntent
    data object BackClicked : GroupRideDetailIntent
}

sealed interface GroupRideDetailEffect {
    data object GoBack : GroupRideDetailEffect
    data class ShareText(val text: String) : GroupRideDetailEffect
}
