package com.padyak.feature.grouprides.create

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.NewGroupRide
import com.padyak.core.domain.usecase.CreateGroupRideUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class CreateGroupRideViewModel @Inject constructor(
    private val createGroupRide: CreateGroupRideUseCase,
) : MviViewModel<CreateGroupRideState, CreateGroupRideIntent, CreateGroupRideEffect>(CreateGroupRideState()) {

    override fun onIntent(intent: CreateGroupRideIntent) {
        when (intent) {
            is CreateGroupRideIntent.TitleChanged -> setState { copy(title = intent.value, errorMessage = null) }
            is CreateGroupRideIntent.MeetUpChanged -> setState { copy(meetUpPlace = intent.value, errorMessage = null) }
            is CreateGroupRideIntent.FinishChanged -> setState { copy(finishPlace = intent.value, errorMessage = null) }
            is CreateGroupRideIntent.DistanceChanged -> setState {
                copy(distanceKm = intent.value.filter { it.isDigit() }.take(3), errorMessage = null)
            }
            is CreateGroupRideIntent.PaceSelected -> setState { copy(pace = intent.pace) }
            is CreateGroupRideIntent.NoDropToggled -> setState { copy(isNoDrop = intent.isOn) }
            CreateGroupRideIntent.DateClicked -> setState { copy(showDatePicker = true) }
            is CreateGroupRideIntent.DatePicked -> setState {
                copy(date = intent.date ?: date, showDatePicker = false, errorMessage = null)
            }
            CreateGroupRideIntent.TimeClicked -> setState { copy(showTimePicker = true) }
            is CreateGroupRideIntent.TimePicked -> setState {
                copy(time = intent.time ?: time, showTimePicker = false, errorMessage = null)
            }
            CreateGroupRideIntent.CreateClicked -> create()
            CreateGroupRideIntent.BackClicked -> sendEffect(CreateGroupRideEffect.GoBack)
        }
    }

    private fun create() {
        val state = currentState
        if (state.isSaving) return
        setState { copy(isSaving = true, errorMessage = null) }

        val startsAtMillis = LocalDateTime.of(state.date, state.time)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val newRide = NewGroupRide(
            title = state.title,
            startsAtMillis = startsAtMillis,
            meetUpPlace = state.meetUpPlace,
            finishPlace = state.finishPlace,
            distanceKm = state.distanceKm.toIntOrNull() ?: 0,
            pace = state.pace,
            isNoDrop = state.isNoDrop,
        )

        viewModelScope.launch {
            val result = runCatching { createGroupRide(newRide) }.getOrElse { error ->
                CreateGroupRideUseCase.Result.Invalid(error.message ?: "Couldn't create the ride. Try again.")
            }
            when (result) {
                is CreateGroupRideUseCase.Result.Created -> sendEffect(CreateGroupRideEffect.Created(result.rideId))
                is CreateGroupRideUseCase.Result.Invalid -> setState { copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }
}
