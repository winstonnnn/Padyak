package com.padyak.feature.auth

import androidx.lifecycle.viewModelScope
import com.padyak.core.common.mvi.MviViewModel
import com.padyak.core.domain.model.NewProfile
import com.padyak.core.domain.usecase.SignInUseCase
import com.padyak.core.domain.usecase.SignUpUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signIn: SignInUseCase,
    private val signUp: SignUpUseCase,
) : MviViewModel<AuthState, AuthIntent, AuthEffect>(AuthState()) {

    override fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.EmailChanged -> setState { copy(email = intent.value, errorMessage = null) }
            is AuthIntent.PasswordChanged -> setState { copy(password = intent.value, errorMessage = null) }
            is AuthIntent.NameChanged -> setState { copy(name = intent.value, errorMessage = null) }
            is AuthIntent.LocationChanged -> setState { copy(location = intent.value, errorMessage = null) }
            is AuthIntent.ClubChanged -> setState { copy(clubName = intent.value, errorMessage = null) }
            AuthIntent.SwitchModeClicked -> setState {
                copy(
                    mode = if (mode == AuthMode.SIGN_IN) AuthMode.SIGN_UP else AuthMode.SIGN_IN,
                    errorMessage = null,
                )
            }
            AuthIntent.SubmitClicked -> submit()
        }
    }

    private fun submit() {
        val state = currentState
        val error = validate(state)
        if (error != null) {
            setState { copy(errorMessage = error) }
            return
        }

        setState { copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = when (state.mode) {
                AuthMode.SIGN_IN -> signIn(state.email, state.password)
                AuthMode.SIGN_UP -> signUp(
                    email = state.email,
                    password = state.password,
                    profile = NewProfile(state.name, state.location, state.clubName),
                )
            }
            // On success the app switches screens by itself; we only handle errors here.
            result.onFailure { failure ->
                setState { copy(isLoading = false, errorMessage = failure.message ?: "Something went wrong") }
            }
        }
    }

    private fun validate(state: AuthState): String? = when {
        state.email.isBlank() -> "Enter your email"
        state.password.length < 6 -> "Password needs at least 6 characters"
        state.mode == AuthMode.SIGN_UP && state.name.isBlank() -> "Enter your name"
        state.mode == AuthMode.SIGN_UP && state.location.isBlank() -> "Enter your town"
        else -> null
    }
}
