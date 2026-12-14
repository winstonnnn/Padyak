package com.padyak.feature.record.record

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.FinishRideUseCase
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.ObserveRideSessionUseCase
import com.padyak.core.domain.usecase.PauseRideUseCase
import com.padyak.core.domain.usecase.ResumeRideUseCase
import com.padyak.core.domain.usecase.StartRideUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    observeRideSession: ObserveRideSessionUseCase,
    getSafetySettings: GetSafetySettingsUseCase,
    private val startRide: StartRideUseCase,
    private val pauseRide: PauseRideUseCase,
    private val resumeRide: ResumeRideUseCase,
    private val finishRide: FinishRideUseCase,
) : MviViewModel<RecordState, RecordIntent, RecordEffect>(RecordState()) {

    init {
        viewModelScope.launch {
            observeRideSession().collect { session -> setState { copy(session = session) } }
        }
        viewModelScope.launch {
            getSafetySettings().collect { settings ->
                setState {
                    copy(
                        isCrashDetectionOn = settings.isCrashDetectionOn,
                        liveShareContactCount = settings.contacts.size,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: RecordIntent) {
        when (intent) {
            is RecordIntent.PermissionResult -> onPermissionResult(intent.granted)
            RecordIntent.AllowLocationClicked -> sendEffect(RecordEffect.RequestLocationPermission)
            RecordIntent.OpenSettingsClicked -> sendEffect(RecordEffect.OpenAppSettings)
            RecordIntent.PauseClicked -> pauseRide()
            RecordIntent.ResumeClicked -> resumeRide()
            RecordIntent.FinishClicked -> {
                finishRide()
                sendEffect(RecordEffect.OpenSummary)
            }
            RecordIntent.MinimizeClicked -> sendEffect(RecordEffect.GoBack)
        }
    }

    private fun onPermissionResult(granted: Boolean) {
        if (granted) {
            setState { copy(locationPermission = LocationPermission.GRANTED) }
            // Starts a new ride. Does nothing if a ride is already running.
            startRide()
        } else {
            setState { copy(locationPermission = LocationPermission.DENIED) }
        }
    }
}
