package com.padyak.feature.safety.sos

enum class SosMode { LOADING, COUNTING, SENT, SAFE }

data class SosState(
    val mode: SosMode = SosMode.LOADING,
    val isTest: Boolean = false,
    val secondsLeft: Int = 0,
    val contactNames: List<String> = emptyList(), // who will get the text
    val sentTo: List<String> = emptyList(),
    val failed: List<String> = emptyList(),
)

sealed interface SosIntent {
    data object ImOkClicked : SosIntent
    data object SendNowClicked : SosIntent
    data object CallEmergencyClicked : SosIntent
    data object DoneClicked : SosIntent
}

sealed interface SosEffect {
    data object GoBack : SosEffect
    data class DialNumber(val number: String) : SosEffect
}
