package com.padyak.core.data.crash

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashDetectionLogicTest {

    private val logic = CrashDetectionLogic(impactThresholdG = 4.0, stillWindowMillis = 60_000, movingSpeedKmh = 5.0)

    @Test
    fun `hard hit then no movement for 60 seconds is a crash`() {
        logic.onAcceleration(gForce = 6.0, nowMillis = 0)
        logic.onSpeed(0.0)
        assertFalse(logic.isCrashConfirmed(nowMillis = 30_000))
        assertTrue(logic.isCrashConfirmed(nowMillis = 60_000))
    }

    @Test
    fun `pothole is not a crash`() {
        logic.onAcceleration(gForce = 2.5, nowMillis = 0)
        assertFalse(logic.isCrashConfirmed(nowMillis = 120_000))
    }

    @Test
    fun `riding again after a hit cancels it`() {
        logic.onAcceleration(gForce = 6.0, nowMillis = 0)
        logic.onSpeed(18.0)
        assertFalse(logic.isCrashConfirmed(nowMillis = 120_000))
    }

    @Test
    fun `reset clears a pending hit`() {
        logic.onAcceleration(gForce = 6.0, nowMillis = 0)
        logic.reset()
        assertFalse(logic.isCrashConfirmed(nowMillis = 120_000))
    }
}
