package com.padyak.core.domain.model

enum class TrackingStatus { IDLE, RECORDING, PAUSED }

/** A rider in your group who is falling behind. */
data class LaggingRider(
    val name: String,
    val distanceBehindKm: Double,
)

/** The live state of the ride being recorded. */
data class RideSession(
    val status: TrackingStatus = TrackingStatus.IDLE,
    val elapsedSeconds: Long = 0,
    val distanceKm: Double = 0.0,
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val elevationGainMeters: Int = 0,
    val route: List<RoutePoint> = emptyList(),
    val path: List<GeoPoint> = emptyList(), // real GPS points, for the live map
    val gpsSignal: GpsSignal = GpsSignal.SEARCHING,
    val groupSize: Int = 0,
    val laggingRider: LaggingRider? = null,
)

/** A ride that was just finished and is waiting to be saved. */
data class FinishedRide(
    val stats: RideStats,
    val route: List<RoutePoint>,
    val path: List<GeoPoint> = emptyList(), // raw GPS points, for uploading later
    val isPersonalRecord: Boolean,
)

enum class PostVisibility(val label: String) {
    EVERYONE("Everyone"),
    FOLLOWERS("Followers"),
    ONLY_ME("Only me"),
}
