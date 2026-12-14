package com.padyak.core.domain.model

data class EmergencyContact(
    val name: String,
    val phone: String,
)

data class SafetySettings(
    val isCrashDetectionOn: Boolean,
    val contacts: List<EmergencyContact>,
    val notifyRideGroupName: String?, // the club we also alert, if any
)
