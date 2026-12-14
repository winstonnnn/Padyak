package com.padyak.core.data.repository

import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.GpsSignal
import com.padyak.core.domain.model.LaggingRider
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.RoutePoint
import com.padyak.core.domain.model.TrackingStatus
import com.padyak.core.domain.repository.RideTrackingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Simulates GPS so the Record screen can be demoed without moving.
 * Not used by default: [com.padyak.core.data.di.DataModule] binds [RideTrackingRepositoryImpl].
 * Bind this class instead when you want a quick demo.
 *
 * Every real second we pretend [SIMULATED_SECONDS_PER_TICK] seconds of riding passed,
 * so numbers move fast enough for a demo.
 */
@Singleton
class FakeRideTrackingRepository @Inject constructor() : RideTrackingRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    private val session = MutableStateFlow(RideSession())
    private val lastFinishedRide = MutableStateFlow<FinishedRide?>(null)

    override fun observeSession(): Flow<RideSession> = session.asStateFlow()

    override fun observeLastFinishedRide(): Flow<FinishedRide?> = lastFinishedRide.asStateFlow()

    override fun start() {
        session.value = RideSession(
            status = TrackingStatus.RECORDING,
            groupSize = GROUP_SIZE,
            gpsSignal = GpsSignal.STRONG,
            route = listOf(START_POINT),
        )
        startTicking()
    }

    override fun pause() {
        tickJob?.cancel()
        session.update { it.copy(status = TrackingStatus.PAUSED, currentSpeedKmh = 0.0) }
    }

    override fun resume() {
        session.update { it.copy(status = TrackingStatus.RECORDING) }
        startTicking()
    }

    override fun finish() {
        tickJob?.cancel()
        val ride = session.value
        val hours = ride.elapsedSeconds / 3600.0
        lastFinishedRide.value = FinishedRide(
            stats = RideStats(
                distanceKm = ride.distanceKm,
                movingTimeSeconds = ride.elapsedSeconds,
                averageSpeedKmh = if (hours > 0) ride.distanceKm / hours else 0.0,
                maxSpeedKmh = ride.maxSpeedKmh,
                elevationGainMeters = ride.elevationGainMeters,
            ),
            route = ride.route,
            isPersonalRecord = ride.distanceKm > LONGEST_RIDE_KM,
        )
        session.value = RideSession()
    }

    private fun startTicking() {
        tickJob?.cancel()
        tickJob = scope.launch {
            while (isActive) {
                delay(1_000)
                session.update { it.nextTick() }
            }
        }
    }

    /** One fake GPS update. */
    private fun RideSession.nextTick(): RideSession {
        val speed = Random.nextDouble(20.0, 30.0)
        val newElapsed = elapsedSeconds + SIMULATED_SECONDS_PER_TICK
        val lastPoint = route.lastOrNull() ?: START_POINT
        val nextPoint = RoutePoint(
            x = (lastPoint.x + Random.nextFloat() * 0.02f).coerceAtMost(0.95f),
            y = (lastPoint.y - Random.nextFloat() * 0.02f).coerceAtLeast(0.05f),
        )
        return copy(
            elapsedSeconds = newElapsed,
            distanceKm = distanceKm + speed * SIMULATED_SECONDS_PER_TICK / 3600.0,
            currentSpeedKmh = speed,
            maxSpeedKmh = maxOf(maxSpeedKmh, speed),
            elevationGainMeters = elevationGainMeters + Random.nextInt(0, 3),
            route = route + nextPoint,
            // After a few minutes, pretend one rider falls behind.
            laggingRider = if (newElapsed > 300) LaggingRider("Carlo", 1.2) else null,
        )
    }

    private companion object {
        const val SIMULATED_SECONDS_PER_TICK = 10L
        const val GROUP_SIZE = 6
        const val LONGEST_RIDE_KM = 42.6
        val START_POINT = RoutePoint(0.15f, 0.88f)
    }
}
