package com.padyak.feature.grouprides.create

import com.padyak.core.domain.model.Pace
import java.time.LocalDate
import java.time.LocalTime

data class CreateGroupRideState(
    val title: String = "",
    val date: LocalDate = LocalDate.now().plusDays(1),
    val time: LocalTime = LocalTime.of(5, 30), // early start, before the heat
    val meetUpPlace: String = "",
    val finishPlace: String = "",
    val distanceKm: String = "", // text field, so keep it as text
    val pace: Pace = Pace.MODERATE,
    val isNoDrop: Boolean = true,
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface CreateGroupRideIntent {
    data class TitleChanged(val value: String) : CreateGroupRideIntent
    data class MeetUpChanged(val value: String) : CreateGroupRideIntent
    data class FinishChanged(val value: String) : CreateGroupRideIntent
    data class DistanceChanged(val value: String) : CreateGroupRideIntent
    data class PaceSelected(val pace: Pace) : CreateGroupRideIntent
    data class NoDropToggled(val isOn: Boolean) : CreateGroupRideIntent
    data object DateClicked : CreateGroupRideIntent
    data class DatePicked(val date: LocalDate?) : CreateGroupRideIntent // null = dialog closed
    data object TimeClicked : CreateGroupRideIntent
    data class TimePicked(val time: LocalTime?) : CreateGroupRideIntent // null = dialog closed
    data object CreateClicked : CreateGroupRideIntent
    data object BackClicked : CreateGroupRideIntent
}

sealed interface CreateGroupRideEffect {
    data class Created(val rideId: String) : CreateGroupRideEffect
    data object GoBack : CreateGroupRideEffect
}
