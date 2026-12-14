package com.padyak.core.data.repository

import android.content.Context
import android.os.SystemClock
import com.padyak.core.data.crash.AccelerometerSensor
import com.padyak.core.data.crash.CrashDetectionLogic
import com.padyak.core.data.location.LocationTracker
import com.padyak.core.data.location.RideStatsCalculator
import com.padyak.core.data.service.RideTrackingService
import com.padyak.core.domain.model.FinishedRide
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.RideStats
import com.padyak.core.domain.model.TrackingStatus
import com.padyak.core.domain.repository.RideTrackingRepository
import com.padyak.core.domain.repository.SafetyRepository
import com.padyak.core.domain.route.RouteProjection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Records a real ride with GPS.
 *
 * - Location updates come from [LocationTracker].
 * - Numbers are calculated by [RideStatsCalculator].
 * - [RideTrackingService] keeps the app alive while the screen is off.
 * - [CrashDetectionLogic] watches the accelerometer + speed and reports crashes
 *   to [CrashAlertRepositoryImpl] (only if crash detection is on).
 *
 * Everything runs on the main thread, so there is no shared-state problem.
 */
@Singleton
class RideTrackingRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationTracker: LocationTracker,
    private val accelerometer: AccelerometerSensor,
    private val safetyRepository: SafetyRepository,
    private val crashAlert: CrashAlertRepositoryImpl,
) : RideTrackingRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val calculator = RideStatsCalculator()
    private val crashLogic = CrashDetectionLogic()

    private val session = MutableStateFlow(RideSession())
    private val lastFinishedRide = MutableStateFlow<FinishedRide?>(null)

    private var locationJob: Job? = null
    private var timerJob: Job? = null
    private var crashSensorJob: Job? = null

    // Moving time = time spent RECORDING (pauses are not counted)
    private var recordedMillisBeforeResume = 0L
    private var resumedAtMillis = 0L

    private var longestRideKm = 0.0 // in memory for now; load from storage later

    override fun observeSession(): Flow<RideSession> = session.asStateFlow()

    override fun observeLastFinishedRide(): Flow<FinishedRide?> = lastFinishedRide.asStateFlow()

    override fun start() {
        if (session.value.status != TrackingStatus.IDLE) return

        calculator.reset()
        recordedMillisBeforeResume = 0L
        session.value = RideSession(status = TrackingStatus.RECORDING)
        startRecording()
        RideTrackingService.start(context)
    }

    override fun pause() {
        if (session.value.status != TrackingStatus.RECORDING) return

        stopRecording()
        session.update { it.copy(status = TrackingStatus.PAUSED, currentSpeedKmh = 0.0) }
    }

    override fun resume() {
        if (session.value.status != TrackingStatus.PAUSED) return

        calculator.startNewSegment()
        session.update { it.copy(status = TrackingStatus.RECORDING) }
        startRecording()
    }

    override fun finish() {
        if (session.value.status == TrackingStatus.IDLE) return
        if (session.value.status == TrackingStatus.RECORDING) stopRecording()

        val distanceKm = calculator.distanceMeters / 1000
        val movingSeconds = recordedMillisBeforeResume / 1000
        val hours = movingSeconds / 3600.0

        lastFinishedRide.value = FinishedRide(
            stats = RideStats(
                distanceKm = distanceKm,
                movingTimeSeconds = movingSeconds,
                averageSpeedKmh = if (hours > 0) distanceKm / hours else 0.0,
                maxSpeedKmh = calculator.maxSpeedKmh,
                elevationGainMeters = calculator.elevationGainMeters.toInt(),
            ),
            route = RouteProjection.toRoutePoints(calculator.path),
            path = calculator.path.toList(),
            isPersonalRecord = distanceKm >= 1 && distanceKm > longestRideKm,
        )
        longestRideKm = maxOf(longestRideKm, distanceKm)

        // Going back to IDLE also tells RideTrackingService to stop.
        session.value = RideSession()
    }

    private fun startRecording() {
        resumedAtMillis = SystemClock.elapsedRealtime()

        locationJob = scope.launch {
            locationTracker.locationUpdates()
                .catch { /* permission removed during the ride: keep the timer, stop GPS */ }
                .collect { location ->
                    calculator.add(location)
                    crashLogic.onSpeed(calculator.currentSpeedKmh)
                    publishStats()
                }
        }

        // Updates the moving time once per second, even if GPS is quiet.
        timerJob = scope.launch {
            while (isActive) {
                session.update { it.copy(elapsedSeconds = movingMillis() / 1000) }
                checkForCrash()
                delay(1_000)
            }
        }

        crashSensorJob = scope.launch {
            val isCrashDetectionOn = safetyRepository.observeSettings().firstOrNull()?.isCrashDetectionOn ?: true
            if (!isCrashDetectionOn) return@launch
            accelerometer.gForceUpdates().collect { gForce ->
                crashLogic.onAcceleration(gForce, SystemClock.elapsedRealtime())
            }
        }
    }

    private fun stopRecording() {
        recordedMillisBeforeResume = movingMillis()
        locationJob?.cancel()
        timerJob?.cancel()
        crashSensorJob?.cancel()
        crashLogic.reset()
    }

    private fun checkForCrash() {
        if (crashLogic.isCrashConfirmed(SystemClock.elapsedRealtime())) {
            crashLogic.reset()
            crashAlert.onCrashDetected(location = calculator.path.lastOrNull())
        }
    }

    private fun movingMillis(): Long =
        recordedMillisBeforeResume + (SystemClock.elapsedRealtime() - resumedAtMillis)

    private fun publishStats() {
        session.update {
            it.copy(
                distanceKm = calculator.distanceMeters / 1000,
                currentSpeedKmh = calculator.currentSpeedKmh,
                maxSpeedKmh = calculator.maxSpeedKmh,
                elevationGainMeters = calculator.elevationGainMeters.toInt(),
                gpsSignal = calculator.gpsSignal,
                route = RouteProjection.toRoutePoints(calculator.path),
                path = calculator.path.toList(),
            )
        }
    }
}
