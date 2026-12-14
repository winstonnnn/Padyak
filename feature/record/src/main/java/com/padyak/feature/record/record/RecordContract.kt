package com.padyak.feature.record.record

import com.padyak.core.domain.model.RideSession

data class RecordState(
    val session: RideSession = RideSession(),
    val isCrashDetectionOn: Boolean = false,
    val liveShareContactCount: Int = 0,
)

sealed interface RecordIntent {
    data object PauseClicked : RecordIntent
    data object ResumeClicked : RecordIntent
    data object FinishClicked : RecordIntent
    data object MinimizeClicked : RecordIntent
}

sealed interface RecordEffect {
    data object OpenSummary : RecordEffect
    data object GoBack : RecordEffect
}
