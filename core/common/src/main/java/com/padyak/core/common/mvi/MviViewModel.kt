package com.padyak.core.common.mvi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * A small base class for the MVI pattern used by every screen.
 *
 * - [State]  : everything the screen needs to draw itself (one data class).
 * - [Intent] : what the user did (button click, text change...).
 * - [Effect] : one-time events like "navigate" or "show a message".
 *
 * Flow:  UI --Intent--> ViewModel.onIntent() --> setState { } --> UI redraws
 *                                           \--> sendEffect()  --> UI reacts once
 */
abstract class MviViewModel<State, Intent, Effect>(initialState: State) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<State> = _state.asStateFlow()

    private val _effect = Channel<Effect>(Channel.BUFFERED)
    val effect: Flow<Effect> = _effect.receiveAsFlow()

    /** Current state value, handy inside [onIntent]. */
    protected val currentState: State
        get() = _state.value

    /** The only entry point the UI uses to talk to the ViewModel. */
    abstract fun onIntent(intent: Intent)

    /** Create the next state from the current one. */
    protected fun setState(reducer: State.() -> State) {
        _state.update { it.reducer() }
    }

    /** Send a one-time event to the UI. */
    protected fun sendEffect(effect: Effect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
