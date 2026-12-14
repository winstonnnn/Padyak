package com.padyak.feature.safety.settings

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.AddEmergencyContactUseCase
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.RemoveEmergencyContactUseCase
import com.padyak.core.domain.usecase.SetCrashDetectionUseCase
import com.padyak.core.domain.usecase.StartCrashTestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SafetySettingsViewModel @Inject constructor(
    getSafetySettings: GetSafetySettingsUseCase,
    private val setCrashDetection: SetCrashDetectionUseCase,
    private val addContact: AddEmergencyContactUseCase,
    private val removeContact: RemoveEmergencyContactUseCase,
    private val startCrashTest: StartCrashTestUseCase,
) : MviViewModel<SafetySettingsState, SafetySettingsIntent, SafetySettingsEffect>(SafetySettingsState()) {

    init {
        viewModelScope.launch {
            getSafetySettings().collect { settings ->
                setState {
                    copy(
                        isLoading = false,
                        isCrashDetectionOn = settings.isCrashDetectionOn,
                        contacts = settings.contacts,
                    )
                }
            }
        }
    }

    override fun onIntent(intent: SafetySettingsIntent) {
        when (intent) {
            is SafetySettingsIntent.CrashDetectionToggled -> viewModelScope.launch { setCrashDetection(intent.isOn) }
            is SafetySettingsIntent.NewNameChanged -> setState { copy(newName = intent.value, addContactError = null) }
            is SafetySettingsIntent.NewPhoneChanged -> setState { copy(newPhone = intent.value, addContactError = null) }
            SafetySettingsIntent.AddContactClicked -> addNewContact()
            is SafetySettingsIntent.RemoveContactClicked -> viewModelScope.launch { removeContact(intent.contact) }
            SafetySettingsIntent.AllowSmsClicked -> sendEffect(SafetySettingsEffect.RequestSmsPermission)
            is SafetySettingsIntent.SmsPermissionChecked -> setState { copy(isSmsAllowed = intent.isGranted) }
            // The app opens the SOS screen by itself when an alert starts.
            SafetySettingsIntent.TestAlertClicked -> startCrashTest()
        }
    }

    private fun addNewContact() {
        viewModelScope.launch {
            val error = addContact(currentState.newName, currentState.newPhone)
            if (error == null) {
                setState { copy(newName = "", newPhone = "", addContactError = null) }
            } else {
                setState { copy(addContactError = error) }
            }
        }
    }
}
