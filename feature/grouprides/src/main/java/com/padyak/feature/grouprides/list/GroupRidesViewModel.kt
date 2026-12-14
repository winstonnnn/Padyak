package com.padyak.feature.grouprides.list

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.Pace
import com.padyak.core.domain.usecase.GetGroupRidesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupRidesViewModel @Inject constructor(
    private val getGroupRides: GetGroupRidesUseCase,
) : MviViewModel<GroupRidesState, GroupRidesIntent, GroupRidesEffect>(GroupRidesState()) {

    private var loadJob: Job? = null

    init {
        loadRides(pace = null)
    }

    override fun onIntent(intent: GroupRidesIntent) {
        when (intent) {
            is GroupRidesIntent.PaceSelected -> {
                setState { copy(selectedPace = intent.pace) }
                loadRides(intent.pace)
            }
            is GroupRidesIntent.RideClicked -> sendEffect(GroupRidesEffect.OpenRide(intent.rideId))
            GroupRidesIntent.CreateClicked ->
                sendEffect(GroupRidesEffect.ShowMessage("Creating rides comes after v1"))
        }
    }

    private fun loadRides(pace: Pace?) {
        loadJob?.cancel() // stop listening to the old filter
        loadJob = viewModelScope.launch {
            getGroupRides(pace).collect { rides -> setState { copy(rides = rides) } }
        }
    }
}
