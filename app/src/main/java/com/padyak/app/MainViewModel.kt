package com.padyak.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.padyak.core.data.seed.FirestoreSeeder
import com.padyak.core.domain.usecase.ObserveIsSignedInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Decides which part of the app to show: sign-in screens or the main tabs. */
@HiltViewModel
class MainViewModel @Inject constructor(
    observeIsSignedIn: ObserveIsSignedInUseCase,
    private val seeder: FirestoreSeeder,
) : ViewModel() {

    /** null = still checking, true = signed in, false = signed out */
    val isSignedIn: StateFlow<Boolean?> = observeIsSignedIn()
        .onEach { signedIn ->
            // Debug builds only: add sample group rides if Firestore is empty.
            if (signedIn && BuildConfig.DEBUG) runCatching { seeder.seedGroupRidesIfEmpty() }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
