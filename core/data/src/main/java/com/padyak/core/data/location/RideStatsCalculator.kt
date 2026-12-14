package com.padyak.core.data.location

import android.location.Location
import com.padyak.core.domain.model.GeoPoint
import com.padyak.core.domain.model.GpsSignal

/**
 * Turns raw GPS locations into ride numbers: distance, speed and climb.
 *
 * GPS is noisy, so we:
 * - ignore points with poor accuracy,
 * - ignore tiny moves (standing still makes the dot "jump around"),
 * - only count a climb after the altitude rose a few meters.
 */
class RideStatsCalculator {

    val path = mutableListOf<GeoPoint>()

    var distanceMeters = 0.0
        private set
    var currentSpeedKmh = 0.0
        private set
    var maxSpeedKmh = 0.0
        private set
    var elevationGainMeters = 0.0
        private set
    var gpsSignal = GpsSignal.SEARCHING
        private set

    private var lastLocation: Location? = null
    private var altitudeBaseline: Double? = null

    fun reset() {
        path.clear()
        distanceMeters = 0.0
        currentSpeedKmh = 0.0
        maxSpeedKmh = 0.0
        elevationGainMeters = 0.0
        gpsSignal = GpsSignal.SEARCHING
        lastLocation = null
        altitudeBaseline = null
    }

    /** Call after a pause so the gap between pause and resume is not counted as distance. */
    fun startNewSegment() {
        lastLocation = null
        currentSpeedKmh = 0.0
    }

    /** Adds a GPS update. Returns true if the point was used. */
    fun add(location: Location): Boolean {
        gpsSignal = if (location.accuracy <= STRONG_ACCURACY_M) GpsSignal.STRONG else GpsSignal.WEAK
        if (location.accuracy > MAX_ACCURACY_M) return false

        val previous = lastLocation
        if (previous == null) {
            acceptPoint(location)
            return true
        }

        val movedMeters = previous.distanceTo(location).toDouble()
        if (movedMeters < MIN_MOVE_M) {
            currentSpeedKmh = 0.0
            return false
        }

        distanceMeters += movedMeters
        currentSpeedKmh = speedKmh(previous, location, movedMeters)
        maxSpeedKmh = maxOf(maxSpeedKmh, currentSpeedKmh)
        updateClimb(location)
        acceptPoint(location)
        return true
    }

    private fun acceptPoint(location: Location) {
        lastLocation = location
        path += GeoPoint(location.latitude, location.longitude)
        if (altitudeBaseline == null && location.hasAltitude()) altitudeBaseline = location.altitude
    }

    private fun speedKmh(previous: Location, current: Location, movedMeters: Double): Double {
        if (current.hasSpeed()) return current.speed * 3.6
        val seconds = (current.time - previous.time) / 1000.0
        return if (seconds > 0) movedMeters / seconds * 3.6 else 0.0
    }

    private fun updateClimb(location: Location) {
        if (!location.hasAltitude()) return
        val baseline = altitudeBaseline ?: return
        val altitude = location.altitude
        when {
            altitude - baseline >= CLIMB_STEP_M -> {
                elevationGainMeters += altitude - baseline
                altitudeBaseline = altitude
            }
            altitude < baseline -> altitudeBaseline = altitude // going down resets the baseline
        }
    }

    private companion object {
        const val MAX_ACCURACY_M = 25f
        const val STRONG_ACCURACY_M = 10f
        const val MIN_MOVE_M = 3.0
        const val CLIMB_STEP_M = 3.0
    }
}
