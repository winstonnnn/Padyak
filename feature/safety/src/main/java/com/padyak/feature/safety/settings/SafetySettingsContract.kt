package com.padyak.feature.safety.settings

import com.padyak.core.domain.model.EmergencyContact

data class SafetySettingsState(
    val isLoading: Boolean = true,
    val isCrashDetectionOn: Boolean = true,
    val contacts: List<EmergencyContact> = emptyList(),
    val isSmsAllowed: Boolean = true,
    val newName: String = "",
    val newPhone: String = "",
    val addContactError: String? = null,
)

sealed interface SafetySettingsIntent {
    data class CrashDetectionToggled(val isOn: Boolean) : SafetySettingsIntent
    data class NewNameChanged(val value: String) : SafetySettingsIntent
    data class NewPhoneChanged(val value: String) : SafetySettingsIntent
    data object AddContactClicked : SafetySettingsIntent
    data class RemoveContactClicked(val contact: EmergencyContact) : SafetySettingsIntent
    data object AllowSmsClicked : SafetySettingsIntent
    data class SmsPermissionChecked(val isGranted: Boolean) : SafetySettingsIntent
    data object TestAlertClicked : SafetySettingsIntent
}

sealed interface SafetySettingsEffect {
    data object RequestSmsPermission : SafetySettingsEffect
}
