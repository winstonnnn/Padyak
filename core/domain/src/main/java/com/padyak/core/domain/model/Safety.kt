package com.padyak.core.domain.model

data class EmergencyContact(
    val name: String,
    val phone: String,
)

data class SafetySettings(
    val isCrashDetectionOn: Boolean,
    val contacts: List<EmergencyContact>,
)

/** Where the crash alert is right now. Shared by the background service and the SOS screen. */
sealed interface CrashAlert {
    /** Nothing happening. */
    data object None : CrashAlert

    /** A crash was detected (or a test started). Alert goes out when this reaches 0. */
    data class Countdown(val secondsLeft: Int, val isTest: Boolean) : CrashAlert

    /** The alert was sent. [failed] = contacts we could not text. */
    data class Sent(val sentTo: List<String>, val failed: List<String>, val isTest: Boolean) : CrashAlert

    /** The rider tapped "I'm okay". */
    data object Cancelled : CrashAlert
}
