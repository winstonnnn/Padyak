package com.padyak.feature.record.record

import com.padyak.core.domain.model.RideSession

enum class LocationPermission { CHECKING, GRANTED, DENIED }

data class RecordState(
    val session: RideSession = RideSession(),
    val locationPermission: LocationPermission = LocationPermission.CHECKING,
    val isCrashDetectionOn: Boolean = false,
    val liveShareContactCount: Int = 0,
)

sealed interface RecordIntent {
    data class PermissionResult(val granted: Boolean) : RecordIntent
    data object AllowLocationClicked : RecordIntent
    data object OpenSettingsClicked : RecordIntent
    data object PauseClicked : RecordIntent
    data object ResumeClicked : RecordIntent
    data object FinishClicked : RecordIntent
    data object MinimizeClicked : RecordIntent
}

sealed interface RecordEffect {
    data object RequestLocationPermission : RecordEffect
    data object OpenAppSettings : RecordEffect
    data object OpenSummary : RecordEffect
    data object GoBack : RecordEffect
}
