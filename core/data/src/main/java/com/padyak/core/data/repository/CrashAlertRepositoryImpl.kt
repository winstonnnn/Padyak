package com.padyak.core.data.repository

import com.padyak.core.data.crash.CrashNotifier
import com.padyak.core.data.crash.EmergencySmsSender
import com.padyak.core.domain.model.CrashAlert
import com.padyak.core.domain.model.GeoPoint
import com.padyak.core.domain.repository.CrashAlertRepository
import com.padyak.core.domain.repository.ProfileRepository
import com.padyak.core.domain.repository.SafetyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runs the crash alert: 30-second countdown, then texts the emergency contacts.
 *
 * It lives in the app (not in a screen), so the countdown keeps going
 * even when the phone is locked in the rider's pocket.
 */
@Singleton
class CrashAlertRepositoryImpl @Inject constructor(
    private val safetyRepository: SafetyRepository,
    private val profileRepository: ProfileRepository,
    private val smsSender: EmergencySmsSender,
    private val notifier: CrashNotifier,
) : CrashAlertRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val alert = MutableStateFlow<CrashAlert>(CrashAlert.None)
    private var countdownJob: Job? = null
    private var lastKnownLocation: GeoPoint? = null

    override fun observeAlert(): Flow<CrashAlert> = alert.asStateFlow()

    /** Called by the ride tracker when it detects a crash. */
    fun onCrashDetected(location: GeoPoint?) {
        lastKnownLocation = location
        startCountdown(isTest = false)
    }

    override fun startTest() = startCountdown(isTest = true)

    override fun imOkay() {
        countdownJob?.cancel()
        notifier.cancel()
        alert.value = CrashAlert.Cancelled
    }

    override fun sendNow() {
        val current = alert.value as? CrashAlert.Countdown ?: return
        countdownJob?.cancel()
        send(current.isTest)
    }

    override fun dismiss() {
        countdownJob?.cancel()
        notifier.cancel()
        alert.value = CrashAlert.None
    }

    private fun startCountdown(isTest: Boolean) {
        if (alert.value is CrashAlert.Countdown) return // already counting

        countdownJob = scope.launch {
            for (secondsLeft in COUNTDOWN_SECONDS downTo 1) {
                alert.value = CrashAlert.Countdown(secondsLeft, isTest)
                if (!isTest) notifier.showCountdown(secondsLeft)
                delay(1_000)
            }
            send(isTest)
        }
    }

    private fun send(isTest: Boolean) {
        scope.launch {
            val contacts = safetyRepository.observeSettings().firstOrNull()?.contacts.orEmpty()
            val names = contacts.map { it.name }

            if (isTest) {
                // A test never texts anyone.
                alert.value = CrashAlert.Sent(sentTo = names, failed = emptyList(), isTest = true)
                return@launch
            }

            val riderName = profileRepository.observeProfile().firstOrNull()?.name ?: "A Padyak rider"
            val failed = smsSender.send(contacts, buildMessage(riderName))
            notifier.showSent(contacts.size - failed.size)
            alert.value = CrashAlert.Sent(sentTo = names - failed.toSet(), failed = failed, isTest = false)
        }
    }

    private fun buildMessage(riderName: String): String {
        val location = lastKnownLocation
        val mapLink = if (location != null) {
            String.format(Locale.US, "https://maps.google.com/?q=%.6f,%.6f", location.latitude, location.longitude)
        } else {
            "location not available"
        }
        return "PADYAK SOS: $riderName may have crashed while cycling and is not moving. " +
            "Last location: $mapLink . Please call them or get help now."
    }

    private companion object {
        const val COUNTDOWN_SECONDS = 30
    }
}
