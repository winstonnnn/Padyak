package com.padyak.feature.profile

import com.padyak.core.domain.model.UserProfile

data class ProfileState(
    val profile: UserProfile? = null,
    val isCrashDetectionOn: Boolean = false,
    val emergencyContactCount: Int = 0,
)

sealed interface ProfileIntent {
    data object SafetyCardClicked : ProfileIntent
    data object SettingsClicked : ProfileIntent
    data object StartTrialClicked : ProfileIntent
    data object SignOutClicked : ProfileIntent
}

sealed interface ProfileEffect {
    data object OpenSafety : ProfileEffect
    data class ShowMessage(val message: String) : ProfileEffect
}
