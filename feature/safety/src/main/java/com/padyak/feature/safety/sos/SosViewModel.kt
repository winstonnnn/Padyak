package com.padyak.feature.safety.sos

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.SendSosAlertUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Crash detected flow:
 * 30-second countdown -> if the rider does not tap "I'm okay", we send the alert.
 */
@HiltViewModel
class SosViewModel @Inject constructor(
    getSafetySettings: GetSafetySettingsUseCase,
    private val sendSosAlert: SendSosAlertUseCase,
) : MviViewModel<SosState, SosIntent, SosEffect>(SosState()) {

    private var countdownJob: Job? = null

    init {
        viewModelScope.launch {
            getSafetySettings().collect { settings ->
                setState {
                    copy(
                        contactNames = settings.contacts.map { it.name },
                        groupName = settings.notifyRideGroupName,
                    )
                }
            }
        }
        startCountdown()
    }

    override fun onIntent(intent: SosIntent) {
        when (intent) {
            SosIntent.ImOkClicked -> {
                countdownJob?.cancel()
                setState { copy(mode = SosMode.SAFE) }
            }
            SosIntent.SendNowClicked -> {
                countdownJob?.cancel()
                sendAlert()
            }
            SosIntent.CallEmergencyClicked -> sendEffect(SosEffect.DialNumber(EMERGENCY_NUMBER))
            SosIntent.BackToRideClicked -> sendEffect(SosEffect.GoBack)
            SosIntent.ReplayClicked -> startCountdown()
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        setState { copy(mode = SosMode.COUNTING, secondsLeft = SosState.COUNTDOWN_SECONDS) }

        countdownJob = viewModelScope.launch {
            while (currentState.secondsLeft > 0) {
                delay(1_000)
                setState { copy(secondsLeft = secondsLeft - 1) }
            }
            sendAlert()
        }
    }

    private fun sendAlert() {
        setState { copy(mode = SosMode.SENT, secondsLeft = 0) }
        viewModelScope.launch { sendSosAlert(currentState.locationLabel) }
    }

    private companion object {
        const val EMERGENCY_NUMBER = "911" // Philippines national emergency hotline
    }
}
