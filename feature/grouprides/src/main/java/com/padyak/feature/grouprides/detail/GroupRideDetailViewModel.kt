package com.padyak.feature.grouprides.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.GetGroupRideUseCase
import com.padyak.core.domain.usecase.ToggleJoinGroupRideUseCase
import com.padyak.feature.grouprides.navigation.RIDE_ID_ARG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupRideDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getGroupRide: GetGroupRideUseCase,
    private val toggleJoin: ToggleJoinGroupRideUseCase,
) : MviViewModel<GroupRideDetailState, GroupRideDetailIntent, GroupRideDetailEffect>(GroupRideDetailState()) {

    // The ride id comes from the navigation route: "group_ride/{rideId}"
    private val rideId: String = checkNotNull(savedStateHandle[RIDE_ID_ARG])

    init {
        viewModelScope.launch {
            getGroupRide(rideId).collect { ride ->
                setState { copy(isLoading = false, ride = ride) }
            }
        }
    }

    override fun onIntent(intent: GroupRideDetailIntent) {
        when (intent) {
            GroupRideDetailIntent.JoinClicked -> viewModelScope.launch { toggleJoin(rideId) }
            GroupRideDetailIntent.BackClicked -> sendEffect(GroupRideDetailEffect.GoBack)
            GroupRideDetailIntent.ShareClicked -> {
                val ride = currentState.ride ?: return
                sendEffect(
                    GroupRideDetailEffect.ShareText(
                        "Join me on Padyak: ${ride.title} · ${ride.dateLabel} · ${ride.distanceKm} km",
                    ),
                )
            }
        }
    }
}
