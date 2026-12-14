package com.padyak.core.data.crash

/**
 * Decides when a crash happened. Plain Kotlin (no Android), so it is easy to unit test.
 *
 * A crash = a hard hit (strong spike on the accelerometer)
 *           followed by NO riding for [stillWindowMillis].
 *
 * If the rider starts moving again before that, it was just a pothole or a hard stop.
 */
class CrashDetectionLogic(
    private val impactThresholdG: Double = 4.0,      // 1 g = normal gravity; potholes are ~2-3 g
    private val stillWindowMillis: Long = 60_000,    // matches "no movement for 60 seconds" on the SOS screen
    private val movingSpeedKmh: Double = 5.0,        // faster than this = riding again
) {
    private var impactAtMillis: Long? = null

    /** [gForce] = total acceleration divided by 9.81. */
    fun onAcceleration(gForce: Double, nowMillis: Long) {
        if (gForce >= impactThresholdG && impactAtMillis == null) {
            impactAtMillis = nowMillis
        }
    }

    fun onSpeed(speedKmh: Double) {
        if (impactAtMillis != null && speedKmh > movingSpeedKmh) {
            impactAtMillis = null // rider is moving again: false alarm
        }
    }

    fun isCrashConfirmed(nowMillis: Long): Boolean {
        val impactAt = impactAtMillis ?: return false
        return nowMillis - impactAt >= stillWindowMillis
    }

    fun reset() {
        impactAtMillis = null
    }
}
