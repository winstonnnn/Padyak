package com.padyak.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.padyak.core.data.seed.FirestoreSeeder
import com.padyak.core.domain.model.CrashAlert
import com.padyak.core.domain.model.RideSession
import com.padyak.core.domain.model.TrackingStatus
import com.padyak.core.domain.usecase.ObserveCrashAlertUseCase
import com.padyak.core.domain.usecase.ObserveIsSignedInUseCase
import com.padyak.core.domain.usecase.ObserveRideSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** App-wide state: sign-in screens or main tabs, and whether to show the crash alert. */
@HiltViewModel
class MainViewModel @Inject constructor(
    observeIsSignedIn: ObserveIsSignedInUseCase,
    observeCrashAlert: ObserveCrashAlertUseCase,
    observeRideSession: ObserveRideSessionUseCase,
    private val seeder: FirestoreSeeder,
) : ViewModel() {

    /** null = still checking, true = signed in, false = signed out */
    val isSignedIn: StateFlow<Boolean?> = observeIsSignedIn()
        .onEach { signedIn ->
            // Debug builds only: add sample group rides if Firestore is empty.
            if (signedIn && BuildConfig.DEBUG) runCatching { seeder.seedGroupRidesIfEmpty() }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    /** The ride being recorded, or null when no ride is running. Shown as a bar above the tabs. */
    val activeRide: StateFlow<RideSession?> = observeRideSession()
        .map { session -> session.takeIf { it.status != TrackingStatus.IDLE } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    /** true while a crash alert is counting down or was just sent: the app shows the SOS screen. */
    val showSos: StateFlow<Boolean> = observeCrashAlert()
        .map { alert -> alert is CrashAlert.Countdown || alert is CrashAlert.Sent }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = false)
}
