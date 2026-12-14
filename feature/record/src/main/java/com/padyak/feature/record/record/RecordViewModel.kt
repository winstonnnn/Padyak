package com.padyak.feature.record.record

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.TrackingStatus
import com.padyak.core.domain.usecase.FinishRideUseCase
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.ObserveRideSessionUseCase
import com.padyak.core.domain.usecase.PauseRideUseCase
import com.padyak.core.domain.usecase.ResumeRideUseCase
import com.padyak.core.domain.usecase.StartRideUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordViewModel @Inject constructor(
    observeRideSession: ObserveRideSessionUseCase,
    getSafetySettings: GetSafetySettingsUseCase,
    startRide: StartRideUseCase,
    private val pauseRide: PauseRideUseCase,
    private val resumeRide: ResumeRideUseCase,
    private val finishRide: FinishRideUseCase,
) : MviViewModel<RecordState, RecordIntent, RecordEffect>(RecordState()) {

    init {
        viewModelScope.launch {
            // Opening the Record screen starts a ride if one is not running yet.
            if (observeRideSession().first().status == TrackingStatus.IDLE) startRide()

            observeRideSession().collect { session ->
                setState { copy(session = session) }
            }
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
            RecordIntent.PauseClicked -> pauseRide()
            RecordIntent.ResumeClicked -> resumeRide()
            RecordIntent.FinishClicked -> {
                finishRide()
                sendEffect(RecordEffect.OpenSummary)
            }
            RecordIntent.MinimizeClicked -> sendEffect(RecordEffect.GoBack)
        }
    }
}
