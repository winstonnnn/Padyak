package com.padyak.feature.safety.sos

enum class SosMode { COUNTING, SENT, SAFE }

data class SosState(
    val mode: SosMode = SosMode.COUNTING,
    val secondsLeft: Int = COUNTDOWN_SECONDS,
    val contactNames: List<String> = emptyList(),
    val groupName: String? = null,
    val locationLabel: String = "Near Lingayen Capitol · km 15",
) {
    companion object {
        const val COUNTDOWN_SECONDS = 30
    }
}

sealed interface SosIntent {
    data object ImOkClicked : SosIntent
    data object SendNowClicked : SosIntent
    data object CallEmergencyClicked : SosIntent
    data object BackToRideClicked : SosIntent
    data object ReplayClicked : SosIntent
}

sealed interface SosEffect {
    data object GoBack : SosEffect
    data class DialNumber(val number: String) : SosEffect
}
