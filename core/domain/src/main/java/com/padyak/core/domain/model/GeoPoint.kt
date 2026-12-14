package com.padyak.core.domain.model

/** A real position from GPS. */
data class GeoPoint(
    val latitude: Double,
    val longitude: Double,
)

/** How good the GPS fix is right now. Shown on the Record screen. */
enum class GpsSignal(val label: String) {
    SEARCHING("Searching for GPS"),
    WEAK("GPS weak"),
    STRONG("GPS strong"),
}
