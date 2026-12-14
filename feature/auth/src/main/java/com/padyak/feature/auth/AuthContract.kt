package com.padyak.feature.auth

enum class AuthMode { SIGN_IN, SIGN_UP }

data class AuthState(
    val mode: AuthMode = AuthMode.SIGN_IN,
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val location: String = "",
    val clubName: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

sealed interface AuthIntent {
    data class EmailChanged(val value: String) : AuthIntent
    data class PasswordChanged(val value: String) : AuthIntent
    data class NameChanged(val value: String) : AuthIntent
    data class LocationChanged(val value: String) : AuthIntent
    data class ClubChanged(val value: String) : AuthIntent
    data object SwitchModeClicked : AuthIntent
    data object SubmitClicked : AuthIntent
}

// No one-time events: when sign-in works, the app sees it and opens the main screens.
sealed interface AuthEffect
