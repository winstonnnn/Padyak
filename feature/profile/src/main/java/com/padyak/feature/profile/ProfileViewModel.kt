package com.padyak.feature.profile

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.usecase.GetProfileUseCase
import com.padyak.core.domain.usecase.GetSafetySettingsUseCase
import com.padyak.core.domain.usecase.SignOutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    getProfile: GetProfileUseCase,
    getSafetySettings: GetSafetySettingsUseCase,
    private val signOut: SignOutUseCase,
) : MviViewModel<ProfileState, ProfileIntent, ProfileEffect>(ProfileState()) {

    init {
        viewModelScope.launch {
            combine(getProfile(), getSafetySettings()) { profile, safety ->
                ProfileState(
                    profile = profile,
                    isCrashDetectionOn = safety.isCrashDetectionOn,
                    emergencyContactCount = safety.contacts.size,
                )
            }.collect { newState -> setState { newState } }
        }
    }

    override fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.SafetyCardClicked -> sendEffect(ProfileEffect.OpenSafety)
            ProfileIntent.SettingsClicked -> sendEffect(ProfileEffect.ShowMessage("Settings come after v1"))
            ProfileIntent.StartTrialClicked -> sendEffect(ProfileEffect.ShowMessage("Padyak Plus is coming soon"))
            ProfileIntent.SignOutClicked -> signOut() // the app goes back to the sign-in screen by itself
        }
    }
}
