package com.padyak.feature.safety.sos

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.CrashAlert
import com.padyak.core.domain.usecase.CancelCrashAlertUseCase
import com.padyak.core.domain.usecase.DismissCrashAlertUseCase
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.ObserveCrashAlertUseCase
import com.padyak.core.domain.usecase.SendCrashAlertNowUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Shows the crash alert. The countdown itself runs in the data layer
 * (so it continues when the screen is off); this ViewModel only displays it.
 */
@HiltViewModel
class SosViewModel @Inject constructor(
    observeCrashAlert: ObserveCrashAlertUseCase,
    getSafetySettings: GetSafetySettingsUseCase,
    private val cancelCrashAlert: CancelCrashAlertUseCase,
    private val sendCrashAlertNow: SendCrashAlertNowUseCase,
    private val dismissCrashAlert: DismissCrashAlertUseCase,
) : MviViewModel<SosState, SosIntent, SosEffect>(SosState()) {

    init {
        viewModelScope.launch {
            observeCrashAlert().collect { alert -> showAlert(alert) }
        }
        viewModelScope.launch {
            getSafetySettings().collect { settings ->
                setState { copy(contactNames = settings.contacts.map { it.name }) }
            }
        }
    }

    override fun onIntent(intent: SosIntent) {
        when (intent) {
            SosIntent.ImOkClicked -> cancelCrashAlert()
            SosIntent.SendNowClicked -> sendCrashAlertNow()
            SosIntent.CallEmergencyClicked -> sendEffect(SosEffect.DialNumber(EMERGENCY_NUMBER))
            SosIntent.DoneClicked -> dismissCrashAlert() // alert becomes None -> we go back
        }
    }

    private fun showAlert(alert: CrashAlert) {
        when (alert) {
            CrashAlert.None -> sendEffect(SosEffect.GoBack)
            is CrashAlert.Countdown -> setState {
                copy(mode = SosMode.COUNTING, secondsLeft = alert.secondsLeft, isTest = alert.isTest)
            }
            is CrashAlert.Sent -> setState {
                copy(mode = SosMode.SENT, sentTo = alert.sentTo, failed = alert.failed, isTest = alert.isTest)
            }
            CrashAlert.Cancelled -> setState { copy(mode = SosMode.SAFE) }
        }
    }

    private companion object {
        const val EMERGENCY_NUMBER = "911" // Philippines national emergency hotline
    }
}
